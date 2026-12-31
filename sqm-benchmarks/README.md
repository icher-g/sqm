# Parser and renderer benchmarks

Run from the repository root with Java 21 and Maven. The benchmark module is
enabled through the `benchmarks` Maven profile. Its fixture test exercises
all 35 dialect/workload pairs.

[Current parser and renderer throughput](../docs/reports/SQM_THROUGHPUT.md)

[Detailed parser performance report](../docs/reports/SQM_PARSER_PERFORMANCE.md)

[Detailed renderer performance report](../docs/reports/SQM_RENDERER_PERFORMANCE.md)

```powershell
mvn -Pbenchmarks -pl sqm-benchmarks -am '-Dmaven.javadoc.skip=true' package
java -jar sqm-benchmarks/target/benchmarks.jar -l
```

The suite uses ANSI, PostgreSQL, MySQL, SQL Server, and Oracle. Each uses the
same seven statements. They cover a small SELECT, a join with aggregation,
a CTE with a window function, an `UPDATE` with a compound filter, multi-CTE
reporting, correlated and nested subqueries, and a three-branch `UNION ALL`
report. The three benchmarks measure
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

The full throughput matrix covers warmed-up calls using repeated SQL with one
worker. The worker-count comparison uses a Simple SELECT for each operation.
