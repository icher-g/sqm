# Parser and renderer benchmarks

Run from the repository root with Java 21 and Maven. The benchmark module is
enabled through the `benchmarks` Maven profile. Its fixture test exercises
all 35 dialect/workload pairs.

[Detailed parser performance report](../docs/reports/SQM_PARSER_PERFORMANCE.md)

[Detailed renderer performance report](../docs/reports/SQM_RENDERER_PERFORMANCE.md)

```powershell
mvn -Pbenchmarks -pl sqm-benchmarks -am '-Dmaven.javadoc.skip=true' package
java -jar sqm-benchmarks/target/benchmarks.jar -l
```

The suite uses ANSI, PostgreSQL, MySQL, SQL Server, and Oracle. Each uses the
same seven statements. The original four cover a small SELECT, a join with
aggregation, a CTE with a window function, and an UPDATE with a compound
filter. Three larger SELECTs cover multi-CTE reporting, correlated and nested
subqueries, and a three-branch `UNION ALL` report. The three benchmarks measure
tokenization, the public parser from SQL to a statement (including tokenization),
and the public renderer from a prebuilt statement to SQL with inline literals.
Each worker reuses its own contexts. Setup and model creation for rendering
are outside the timed operations.

## Measure latency and allocation

```powershell
java -jar sqm-benchmarks/target/benchmarks.jar 'SqlBenchmark\.(lex|parse|render)$' -p dialect=ANSI,POSTGRESQL -p workload=SIMPLE,JOIN_AGGREGATE -prof gc -rf json -rff sqm-benchmarks/target/baseline.json
```

The command selects two dialects and two workloads. Remove the `-p` arguments
to run the full matrix. Compare mean microseconds per operation and
`gc.alloc.rate.norm` (bytes allocated per operation). Keep the JDK, heap,
workloads, and JMH settings fixed when comparing revisions. Run sequentially
on an idle machine and check the variation across forks before judging a small
change. The separate lexer result gives context for the parse time. Use
the parse profile to estimate where tokenization is sampled within parsing.

## Profile a workload

```powershell
$dir = 'sqm-benchmarks/target'
foreach ($operation in 'parse', 'render') {
    $recording = "$dir/ansi-join-$operation.jfr"
    $jvmArgs = "-Xms512m -Xmx512m -XX:FlightRecorderOptions=stackdepth=128 -XX:StartFlightRecording=delay=6s,settings=profile,filename=$recording,dumponexit=true"
    java -jar "$dir/benchmarks.jar" "SqlBenchmark\.$operation`$" -p dialect=ANSI -p workload=JOIN_AGGREGATE -f 1 -wi 6 -w 1s -i 1 -r 16s -jvmArgsAppend $jvmArgs
    jfr view hot-methods $recording
    jfr view allocation-by-site $recording
}
```

This starts the recorder in each benchmark JVM, with a delay near the end of
warmup. Inspect the timed worker's call stacks in JDK Mission Control or
use `jfr print --events jdk.ExecutionSample --stack-depth 128 <recording>`.
CPU samples show where the worker was executing.
Allocation samples identify allocation sites, while JMH's GC profiler measures
total bytes per operation. Collect profiles separately from your latency baseline.

These workloads cover warmed-up, single-threaded calls using repeated SQL.
The figures apply to the selected statements. Startup, invalid SQL,
dialect-specific syntax, bind-mode rendering, and database execution are
outside this suite.

## Original hotspots in the ANSI join and aggregate query

The JFR recordings have 418 parser execution samples and 816 renderer
execution samples from the timed workers. Percentages below are the share of
samples whose stack contains the named method. Nested methods can share samples.

| Operation | Method | Sample share |
| --- | --- | ---: |
| Parse | `DefaultParsersRepository.get` | 49% |
| Parse | `Lexer.lexAll` | 3% |
| Render | `AnsiIdentifierQuoter.needsQuoting` | 40% |
| Render | `Node.getTopLevelInterface` | 30% |

- **Parser dispatch.** Use the next token to rule out impossible alternatives
  before looking up their parsers. For example, the shared postfix parser probes
  five suffix parsers on each ordinary expression. Registry lookups from
  `parseIfMatch` accounted for 29% of all parser samples. Preserve registered
  dialect handlers and their precedence when narrowing the candidates.
  JFR also identified allocation of
  `MatchResult` instances for unsuccessful probes.
  [Parser registry](../sqm-parser/src/main/java/io/sqm/parser/DefaultParsersRepository.java) ·
  [Postfix dispatch](../sqm-parser/src/main/java/io/sqm/parser/PostfixExprParser.java)
- **Renderer dispatch.** Resolve the semantic interface once per implementation
  class. Currently each lookup reflects on the class and creates a stream to
  choose an interface. Keep the actual renderer lookup in the dialect registry.
  [Node interface lookup](../sqm-core/src/main/java/io/sqm/core/Node.java)
- **Identifier quoting.** Measure an ASCII character check in place of the
  regex for simple identifiers. Keep the current reserved-word, quoting,
  and escaping behavior. Profile again after the dispatch change to quantify
  the remaining cost.
  [ANSI identifier quoter](../sqm-render-ansi/src/main/java/io/sqm/render/ansi/spi/AnsiIdentifierQuoter.java)

## Original local baseline

Windows 11, Intel Core i7-8565U, Temurin 21.0.10 with a 512 MiB G1 heap,
one worker, and SQM revision `9a01a1c0`. JMH used two forks, four one-second
warmup iterations and four half-second measurements per fork, with `-prof gc`.
Each cell gives mean microseconds and bytes allocated per operation.

| Dialect | Workload | Lex µs / B | Parse µs / B | Render µs / B |
| --- | --- | ---: | ---: | ---: |
| ANSI | Simple SELECT | 2.25 / 1,416 | 11.54 / 5,600 | 3.28 / 3,656 |
| ANSI | Join and aggregate | 6.02 / 8,056 | 53.17 / 24,253 | 15.33 / 19,144 |
| ANSI | CTE and window | 4.64 / 4,784 | 48.06 / 15,473 | 11.63 / 12,104 |
| ANSI | Update | 5.51 / 4,216 | 35.96 / 13,848 | 9.12 / 9,096 |
| PostgreSQL | Join and aggregate | 7.83 / 8,056 | 96.68 / 24,417 | 12.74 / 18,104 |
| MySQL | Join and aggregate | 6.41 / 8,056 | 81.11 / 24,461 | 18.14 / 18,784 |
| SQL Server | Join and aggregate | 9.72 / 8,056 | 76.71 / 24,845 | 14.69 / 18,928 |
| Oracle | Join and aggregate | 4.43 / 8,056 | 58.75 / 24,353 | 18.20 / 19,896 |

For the ANSI join, mean parse latency in the individual forks was roughly
71 and 36 µs/op, and render latency was 8 and 22 µs/op. Allocation was steadier.
Use these timings for the order of magnitude and use repeat runs to evaluate
latency changes or compare dialects.

The runs used `-f 2 -wi 4 -w 1s -i 4 -r 500ms -jvmArgsAppend '-Xms512m -Xmx512m'`.
For ANSI, select `-p dialect=ANSI` with all workloads. For the other dialects,
select `-p dialect=POSTGRESQL,MYSQL,SQLSERVER,ORACLE -p workload=JOIN_AGGREGATE`.

## Optimization experiments

Two isolated classpath variants each changed one class. For each variant,
all 20 original fixtures produced the same statement types and rendered SQL as the
control. The timed comparison used the ANSI join with two forks, five
one-second warmup iterations, and five half-second measurement iterations
per fork. Each row uses its own control from this comparison.

| Change | Mean µs/op, control → variant | Bytes/op, control → variant | Allocation reduction |
| --- | ---: | ---: | ---: |
| Reuse one immutable `MatchResult` for non-matches | 56.35 → 51.51 | 24,201 → 17,405 | 28% |
| Cache `Node.getTopLevelInterface()` per class with `ClassValue` | 17.99 → 10.75 | 18,112 → 8,704 | 52% |

The allocation reductions held across both forks. Timing intervals overlap
for each comparison, so the observed latency differences need a repeat run.
The renderer cache is the first change to validate across the full workload
matrix. For parser CPU, measure a reduction in registry probes separately
from reusing the non-match result.
