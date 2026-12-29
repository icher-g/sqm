# SQM parser performance

## Parser dispatch improvements

In the original ANSI join profile, registry lookups through the two
[`ParseContext.parseIfMatch`](../../sqm-parser/src/main/java/io/sqm/parser/spi/ParseContext.java)
overloads accounted for 29% of execution samples. Each probe looks up a parser and
pushes and pops a frame, including when the matcher declines. The shared
no-match result removes the return-value allocation on that path. Filtering
candidates before the call also skips the lookup and frame operations.

A further experiment would defer the frame push until parsing for matchers
explicitly known to depend only on tokens. The generic matcher contract
allows reading the parse context, so the existing path must preserve the
frame during matching and keep errors from matched parsers distinct from
ordinary misses.

### Postfix token filter

The dialect hook runs first, including Oracle MODEL. The parser then probes
the eligible registered postfix types in order. The built-in order is cast,
array subscript, array slice, collation, and time zone. The built-in hints
cover `CAST`, PostgreSQL `::`, `[`, `COLLATE`, and `IDENT`. The time-zone
matcher still checks the full `AT TIME ZONE` keyword sequence.

Register the handler with `register(parser)`, then call
`registerPostfixHints(type, leadingTokens...)` to add its target to postfix
dispatch. New targets append to the order. Updating hints keeps the target
in its position. Omit the hints to allow every token. Replacing a handler
keeps its existing postfix position and clears its previous hints, including
for PostgreSQL's cast override. The repository builds and caches the ordered
candidate lists on the first postfix lookup. Changing the candidates
invalidates the cache until the next lookup. `Parsers.ansiCopy()` provides
an isolated repository for custom registrations.
The context defaults to the repository's `postfixTypes(token)` list. A
custom repository can return the same ordered targets for every token to
allow all probes. The interface default supplies an empty list. Custom
contexts that extend matching can adjust the list for the additional tokens.
[Implementation](../../sqm-parser/src/main/java/io/sqm/parser/PostfixExprParser.java#L71) ·
[Registration](../../sqm-parser/src/main/java/io/sqm/parser/DefaultParsersRepository.java#L110) ·
[Regression tests](../../sqm-parser-ansi/src/test/java/io/sqm/parser/ansi/PostfixTokenFilterTest.java) ·
[Prototype results](#postfix-experiment) ·
[PostgreSQL cast matching](../../sqm-parser-postgresql/src/main/java/io/sqm/parser/postgresql/CastExprParser.java#L76) ·
[Oracle postfix hook](../../sqm-parser-oracle/src/main/java/io/sqm/parser/oracle/PostfixExprParser.java#L29)

### Final lazy postfix dispatch

The final build had lower mean latency in 13 of 20 cases. The JMH 99.9%
intervals overlapped in 19 cases. The exception was MySQL UPDATE, at
55.52 ± 3.57 µs before and 22.22 ± 14.92 µs after. The same-JVM check below
found a smaller improvement. ANSI join averaged 54.58 µs before and
43.35 µs after, with wide, overlapping intervals.

Allocation changed by −3.4% to +5.1%, with 16 cases within 2%. The largest
increase was PostgreSQL UPDATE at about 456 B/op, from 8,953 to 9,408 B/op.
The before forks averaged 8,497 and 9,409 B/op. Both after forks averaged
9,408 B/op. ANSI join fell by about 40 B/op. Allocation is JMH's
`gc.alloc.rate.norm`. Percent changes use unrounded means.

| Dialect | Workload | Before µs/op | After µs/op | Latency Δ | Before B/op | After B/op | Allocation Δ |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| ANSI | Simple SELECT | 12.98 ± 16.09 | 6.79 ± 3.31 | -47.7% | 3,752 | 3,768 | +0.4% |
| ANSI | Join and aggregate | 54.58 ± 57.47 | 43.35 ± 29.96 | -20.6% | 17,377 | 17,337 | -0.2% |
| ANSI | CTE and window | 39.82 ± 6.06 | 24.67 ± 18.21 | -38.0% | 11,429 | 11,460 | +0.3% |
| ANSI | UPDATE | 28.59 ± 27.40 | 18.07 ± 11.30 | -36.8% | 9,408 | 9,408 | 0.0% |
| PostgreSQL | Simple SELECT | 12.25 ± 8.96 | 13.17 ± 6.61 | +7.5% | 3,752 | 3,752 | 0.0% |
| PostgreSQL | Join and aggregate | 44.49 ± 33.72 | 50.85 ± 33.12 | +14.3% | 17,589 | 17,621 | +0.2% |
| PostgreSQL | CTE and window | 38.15 ± 37.45 | 25.98 ± 27.81 | -31.9% | 11,409 | 11,416 | +0.1% |
| PostgreSQL | UPDATE | 46.75 ± 30.68 | 30.79 ± 0.91 | -34.2% | 8,953 | 9,408 | +5.1% |
| MySQL | Simple SELECT | 13.39 ± 13.55 | 14.79 ± 5.90 | +10.4% | 3,608 | 3,752 | +4.0% |
| MySQL | Join and aggregate | 83.84 ± 25.65 | 47.89 ± 38.67 | -42.9% | 17,369 | 17,469 | +0.6% |
| MySQL | CTE and window | 43.46 ± 28.35 | 33.34 ± 18.35 | -23.3% | 11,481 | 11,568 | +0.8% |
| MySQL | UPDATE | 55.52 ± 3.57 | 22.22 ± 14.92 | -60.0% | 9,285 | 9,288 | 0.0% |
| SQL Server | Simple SELECT | 11.47 ± 7.95 | 13.81 ± 10.37 | +20.4% | 3,832 | 3,700 | -3.4% |
| SQL Server | Join and aggregate | 54.70 ± 33.10 | 50.02 ± 32.04 | -8.5% | 17,701 | 17,553 | -0.8% |
| SQL Server | CTE and window | 27.91 ± 23.40 | 26.31 ± 22.44 | -5.7% | 11,512 | 11,760 | +2.2% |
| SQL Server | UPDATE | 30.00 ± 9.75 | 35.12 ± 10.89 | +17.1% | 9,244 | 9,328 | +0.9% |
| Oracle | Simple SELECT | 16.91 ± 3.57 | 11.91 ± 11.72 | -29.5% | 3,752 | 3,752 | 0.0% |
| Oracle | Join and aggregate | 52.88 ± 48.99 | 63.16 ± 2.88 | +19.4% | 17,189 | 17,393 | +1.2% |
| Oracle | CTE and window | 41.05 ± 2.18 | 26.72 ± 20.90 | -34.9% | 11,393 | 11,548 | +1.4% |
| Oracle | UPDATE | 27.95 ± 22.52 | 28.52 ± 13.18 | +2.1% | 9,328 | 9,392 | +0.7% |

The before build has the shared no-match result and the original unfiltered
postfix loop. The after build uses the final lazy dispatch. Both were rerun
with JMH 1.37 and Temurin 21.0.10 on Windows 11 on an Intel Core i7-8565U.
The 20 cases use five dialects and four workloads with one worker, two
forks, four one-second warmup iterations, four half-second measurement
iterations, and a 512 MiB G1 heap. The runs were sequential. The before
build ran first for ANSI, MySQL, and Oracle. The after build ran first for
PostgreSQL and SQL Server.

The timed parser includes tokenization. Benchmark setup parses once, so the
latency and allocation results describe cached dispatch in steady state.
The fixtures exercise ordinary expressions and their failed postfix probes.

```powershell
$dir = 'sqm-benchmarks/target/postfix-lazy'
$dialects = 'ANSI','POSTGRESQL','MYSQL','SQLSERVER','ORACLE'
for ($index = 0; $index -lt $dialects.Count; $index++) {
    $dialect = $dialects[$index]
    $variants = if ($index % 2 -eq 0) { 'before','after' } else { 'after','before' }
    foreach ($variant in $variants) {
        $name = "$variant-$($dialect.ToLowerInvariant())"
        java -jar "$dir/benchmarks-$variant.jar" 'SqlBenchmark\.parse$' -p "dialect=$dialect" -f 2 -wi 4 -w 1s -i 4 -r 500ms -jvmArgsAppend '-Xms512m -Xmx512m -XX:+UseG1GC' -foe true -prof gc -rf json -rff "$dir/$name.json"
    }
}
```

The benchmark classes and `MatchResult.class` were byte-identical between
the two JARs. Ten class entries differed, all in the parser dispatch,
its interfaces, or dialect registrations. All 20 fixtures returned the
same statement type and rendered SQL in both builds.

The local `sqm-benchmarks/target/postfix-lazy` directory contains both
benchmark JARs, the per-dialect JMH JSON and logs, merged `before.json`
and `after.json`, both ANSI join JFR recordings, and the paired-run CSVs.

#### ANSI join `parseIfMatch` profile

Each build ran one JFR profile with six one-second warmup iterations and
one 20-second measurement. The table uses JMH worker execution samples
from the same 16-second window, starting three seconds after recording
started. A stack can contain several of these paths.

| Sampled path | Before, 285 samples | After, 375 samples |
| --- | ---: | ---: |
| Parser registry lookup | 131 (45.96%) | 151 (40.27%) |
| `parseIfMatch` on stack | 159 (55.79%) | 190 (50.67%) |
| Registry lookup through `parseIfMatch` | 87 (30.53%) | 82 (21.87%) |
| Shared postfix parser calling `parseIfMatch` | 26 (9.12%) | 0 (0.00%) |
| Registry lookup through a shared postfix probe | 19 (6.67%) | 0 (0.00%) |
| Atomic expression parser on stack | 116 (40.70%) | 179 (47.73%) |
| Atomic expression parser calling `parseIfMatch` | 89 (31.23%) | 128 (34.13%) |

A separate instrumented parse of the same SQL counted **312 → 227**
conditional probes. All 85 eliminated calls were shared postfix misses.
The atomic parser still made 191 probes, including 174 misses. The
instrumented context used the same repository token hints as the
standard context and ran separately from JFR and JMH. Sample shares
describe stack composition. The matrix measures latency per parse.

#### MySQL UPDATE same-JVM check

Two diagnostic JVMs loaded both builds in separate class loaders. Each
alternated eight paired batches of 6,000 parses on one thread after six
seconds of warmup. A separate arithmetic loop tracked execution speed.
The paired delta is the median of the eight after-minus-before differences.

| Run | Before median µs/op | After median µs/op | Paired latency Δ | Control loop ns/iteration |
| --- | ---: | ---: | ---: | ---: |
| 1 | 37.24 | 29.50 | −5.17 µs | 2.22 |
| 2 | 15.21 | 14.37 | −1.37 µs | 0.99 |

Both paired runs favored the final dispatch. The parser and control loop
also ran at different speeds across the two JVMs. The paired results
support a smaller gain than the 33.30 µs difference in the full matrix.

### Initial postfix filter results

These measurements capture the initial filter, before the ordered
registrations and lazy dispatch were added.

#### ANSI join profile

Both JFR recordings used the ANSI join fixture with the shared no-match result
enabled. Each recording covered one 20-second measurement after six warmup
iterations. The comparison uses the same 16-second window of each recording,
starting three seconds after recording start to avoid the end of warmup.
The table gives the share of JMH worker stack samples containing each path.
Paths can overlap.

| Sampled path | Before, 368 samples | After, 526 samples |
| --- | ---: | ---: |
| `parseIfMatch` | 214 (58.15%) | 263 (50.00%) |
| Registry lookup through `parseIfMatch` | 110 (29.89%) | 114 (21.67%) |
| Postfix calling `parseIfMatch` | 45 (12.23%) | 0 (0.00%) |
| Registry lookup through a postfix `parseIfMatch` call | 30 (8.15%) | 0 (0.00%) |
| Atomic expression parser | 154 (41.85%) | 231 (43.92%) |

The filter removed the sampled postfix probe path for this workload.
`parseIfMatch` still appeared in about half of the sampled stacks.
The atomic parser remains a candidate for reducing those calls. Sample shares
describe stack composition, and the benchmark measures latency per parse.

#### Full benchmark matrix

The baseline already used the shared no-match result. Across all five
dialects and four parser workloads, ten after means were lower and ten
were higher. JMH's 99.9% latency intervals overlapped for 19 cases. The
exception was PostgreSQL Simple SELECT, at 6.83 ± 0.80 µs before and
14.20 ± 0.71 µs after. Allocation changes ranged from −1.8% to +5.5%,
with 15 of 20 cases within 2%. The filter primarily avoids dispatch
work because failed probes already share one result.

| Dialect | Workload | Before µs/op | After µs/op | Latency Δ | Before B/op | After B/op | Allocation Δ |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| ANSI | Simple SELECT | 10.35 ± 8.24 | 38.08 ± 141.05 | +267.8% | 3,752 | 3,753 | 0.0% |
| ANSI | Join and aggregate | 43.60 ± 33.87 | 75.21 ± 19.05 | +72.5% | 17,253 | 17,381 | +0.7% |
| ANSI | CTE and window | 36.17 ± 1.22 | 41.87 ± 14.18 | +15.7% | 11,456 | 11,457 | 0.0% |
| ANSI | UPDATE | 30.69 ± 33.62 | 22.10 ± 18.11 | -28.0% | 8,952 | 9,408 | +5.1% |
| PostgreSQL | Simple SELECT | 6.83 ± 0.80 | 14.20 ± 0.71 | +108.0% | 3,620 | 3,752 | +3.6% |
| PostgreSQL | Join and aggregate | 62.12 ± 2.63 | 41.88 ± 34.02 | -32.6% | 17,225 | 17,509 | +1.6% |
| PostgreSQL | CTE and window | 27.63 ± 23.21 | 58.85 ± 74.93 | +113.0% | 11,416 | 11,473 | +0.5% |
| PostgreSQL | UPDATE | 36.55 ± 7.22 | 31.03 ± 11.52 | -15.1% | 8,920 | 9,408 | +5.5% |
| MySQL | Simple SELECT | 10.58 ± 8.72 | 9.96 ± 8.17 | -5.9% | 3,608 | 3,752 | +4.0% |
| MySQL | Join and aggregate | 66.86 ± 10.09 | 65.38 ± 23.52 | -2.2% | 17,501 | 17,233 | -1.5% |
| MySQL | CTE and window | 28.51 ± 22.55 | 39.79 ± 8.86 | +39.6% | 11,480 | 11,521 | +0.3% |
| MySQL | UPDATE | 37.55 ± 12.82 | 21.18 ± 17.01 | -43.6% | 8,805 | 9,244 | +5.0% |
| SQL Server | Simple SELECT | 14.95 ± 7.09 | 14.86 ± 1.97 | -0.6% | 3,848 | 3,832 | -0.4% |
| SQL Server | Join and aggregate | 57.33 ± 49.25 | 43.51 ± 29.23 | -24.1% | 17,553 | 17,701 | +0.8% |
| SQL Server | CTE and window | 52.06 ± 24.90 | 38.42 ± 28.92 | -26.2% | 11,657 | 11,657 | 0.0% |
| SQL Server | UPDATE | 32.35 ± 27.50 | 22.64 ± 18.14 | -30.0% | 9,408 | 9,408 | 0.0% |
| Oracle | Simple SELECT | 22.72 ± 23.81 | 23.72 ± 44.95 | +4.4% | 3,752 | 3,768 | +0.4% |
| Oracle | Join and aggregate | 52.52 ± 40.03 | 125.95 ± 191.57 | +139.8% | 17,685 | 17,366 | -1.8% |
| Oracle | CTE and window | 40.69 ± 2.60 | 51.73 ± 28.75 | +27.1% | 11,409 | 11,529 | +1.1% |
| Oracle | UPDATE | 30.01 ± 21.29 | 31.20 ± 37.30 | +3.9% | 9,392 | 9,392 | 0.0% |

JMH 1.37 used Temurin 21.0.10, a 512 MiB G1 heap, one worker, two forks
per case, four one-second warmup iterations, and four half-second
measurements with `-prof gc`. The before and after JARs ran sequentially
in dialect blocks. The ANSI and PostgreSQL baselines ran before the
implementation build. The remaining dialects used both run orders.
Reported changes use unrounded means. Latency error margins are JMH's
99.9% intervals, and allocation is `gc.alloc.rate.norm`. Comparing the
shaded JARs identified five changed class files, all for the initial postfix
filter and its registrations. The matrix predates the follow-up that exposed
the lookahead on the repository and context interfaces.

```powershell
$dir = 'sqm-benchmarks/target/postfix-filter'
foreach ($dialect in 'ANSI','POSTGRESQL','MYSQL','SQLSERVER','ORACLE') {
    foreach ($variant in 'before','after') {
        $name = "$variant-$($dialect.ToLowerInvariant())"
        java -jar "$dir/benchmarks-$variant.jar" 'SqlBenchmark\.parse$' -p "dialect=$dialect" -f 2 -wi 4 -w 1s -i 4 -r 500ms -jvmArgsAppend '-Xms512m -Xmx512m' -foe true -prof gc -rf json -rff "$dir/$name.json"
    }
}
```

The local output directory contains both JARs, merged `before.json` and
`after.json` files, and the two `ansi-join-*.jfr` recordings. Maven `verify`
passed all 3,904 tests, including the three postfix filter tests and all
20 benchmark fixtures.

#### Same-JVM latency cross-check

A diagnostic runner loaded both JARs with separate class loaders and
alternated eight paired batches per run on the same thread after warmup.
It timed a separate arithmetic loop between pairs to track changes in
execution speed. The paired latency column is the median of the eight
after-minus-before differences.

| Workload | Before median µs/op | After median µs/op | Paired latency Δ | Control loop ns/iteration |
| --- | ---: | ---: | ---: | ---: |
| ANSI Simple SELECT, run 1 | 16.72 | 14.33 | −1.65 µs | 2.24 |
| ANSI Simple SELECT, run 2 | 10.37 | 6.70 | −1.94 µs | 1.01 |
| ANSI join and aggregate, run 1 | 61.63 | 55.92 | −5.18 µs | 2.22 |
| ANSI join and aggregate, run 2 | 66.42 | 55.87 | −6.46 µs | 2.23 |
| PostgreSQL Simple SELECT, run 1 | 14.66 | 13.61 | −0.98 µs | 2.23 |
| PostgreSQL Simple SELECT, run 2 | 13.46 | 9.76 | −0.93 µs | 1.61 |

The targeted comparison favored the filter on all three workloads,
including PostgreSQL Simple SELECT. That case's slowdown in the separate
JMH forks did not reproduce with interleaved calls. The diagnostic supports
a latency improvement on these workloads. The full matrix remains mixed.
The raw paired batches are saved as `paired-*.csv` in the same output
directory.

## Atomic expression token filter

On the ANSI join, the lazy postfix build still made 191 atomic probes,
including 174 misses. The atomic filter selects shared candidates by their
first token and visits them in grammar order. `IDENT` still lets the
PostgreSQL and Oracle sequence matchers run before function or column
parsing. Grouped expressions, subqueries, and rows preserve their order
at `(`. A candidate whose matcher accepts the input still owns any parse
error it returns.

The dialect hook runs first. The atomic parser asks the context for candidates.
The context passes the token and pattern scope to the repository by default.
The repository filters candidates in both scopes and includes pattern forms
in their grammar positions inside pattern scopes. It builds both candidate
lists on the first lookup. `registerAtomicHints(type, leadingTokens...)` configures a
registered parser in the fixed atomic grammar order. Column-like expressions
and literals use the dialect's existing lookups. Replacing a parser clears
its old token hints and invalidates the cached candidates. Custom contexts
can choose candidates inside pattern scopes as well.
[Atomic dispatch](../../sqm-parser/src/main/java/io/sqm/parser/AtomicExprParser.java) ·
[Repository hints](../../sqm-parser/src/main/java/io/sqm/parser/DefaultParsersRepository.java) ·
[Regression tests](../../sqm-parser-ansi/src/test/java/io/sqm/parser/ansi/AtomicTokenFilterTest.java)

### Current dispatch rerun

Mean latency fell in **14 of 20 cases**. The JMH 99.9% latency intervals
overlapped in 19. PostgreSQL UPDATE was the exception, moving from
28.82 ± 1.16 to 14.67 ± 11.46 µs/op. Both same-JVM checks also favored the
current dispatch, with smaller gains. The profiled ANSI join moved from
52.45 to 32.59 µs/op, with wide, overlapping intervals.

Allocation stayed within 2% in **16 of 20 cases**, using unrounded means.
ANSI UPDATE had the largest percentage increase, from 8,952 to 9,312 B/op
(+4.0%). Its baseline forks averaged 8,496 and 9,408 B/op. PostgreSQL UPDATE
saved about 192 B/op in each fork. ANSI join allocated 17,437 → 17,776 B/op
(+1.9%). Allocation is JMH's `gc.alloc.rate.norm`.

| Dialect | Workload | Before µs/op | After µs/op | Latency Δ | Before B/op | After B/op | Allocation Δ |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| ANSI | Simple SELECT | 10.47 ± 9.50 | 10.50 ± 1.07 | +0.3% | 3,752 | 3,768 | +0.4% |
| ANSI | Join and aggregate | 52.45 ± 14.34 | 32.59 ± 26.27 | -37.9% | 17,437 | 17,776 | +1.9% |
| ANSI | CTE and window | 23.14 ± 18.76 | 19.47 ± 16.06 | -15.8% | 11,504 | 11,488 | -0.1% |
| ANSI | UPDATE | 20.61 ± 15.98 | 21.93 ± 0.87 | +6.4% | 8,952 | 9,312 | +4.0% |
| PostgreSQL | Simple SELECT | 14.59 ± 4.21 | 7.35 ± 4.91 | -49.6% | 3,768 | 3,752 | -0.4% |
| PostgreSQL | Join and aggregate | 38.96 ± 31.35 | 35.83 ± 23.08 | -8.0% | 17,337 | 17,396 | +0.3% |
| PostgreSQL | CTE and window | 24.02 ± 18.83 | 24.27 ± 12.46 | +1.0% | 11,436 | 11,576 | +1.2% |
| PostgreSQL | UPDATE | 28.82 ± 1.16 | 14.67 ± 11.46 | -49.1% | 9,408 | 9,216 | -2.0% |
| MySQL | Simple SELECT | 11.66 ± 4.69 | 7.66 ± 5.72 | -34.3% | 3,752 | 3,764 | +0.3% |
| MySQL | Join and aggregate | 39.08 ± 31.15 | 43.34 ± 0.61 | +10.9% | 17,181 | 17,629 | +2.6% |
| MySQL | CTE and window | 33.87 ± 0.85 | 19.91 ± 16.16 | -41.2% | 11,664 | 11,640 | -0.2% |
| MySQL | UPDATE | 20.99 ± 16.64 | 22.65 ± 2.58 | +7.9% | 9,196 | 9,084 | -1.2% |
| SQL Server | Simple SELECT | 12.62 ± 2.39 | 8.03 ± 5.14 | -36.3% | 3,832 | 3,792 | -1.0% |
| SQL Server | Join and aggregate | 39.20 ± 31.83 | 34.53 ± 26.26 | -11.9% | 17,641 | 17,896 | +1.5% |
| SQL Server | CTE and window | 30.28 ± 13.47 | 26.87 ± 0.60 | -11.3% | 11,680 | 11,632 | -0.4% |
| SQL Server | UPDATE | 22.14 ± 17.70 | 16.58 ± 12.87 | -25.1% | 9,408 | 9,420 | +0.1% |
| Oracle | Simple SELECT | 11.13 ± 10.92 | 10.84 ± 4.12 | -2.6% | 3,752 | 3,752 | 0.0% |
| Oracle | Join and aggregate | 61.01 ± 7.00 | 35.56 ± 27.27 | -41.7% | 17,325 | 17,816 | +2.8% |
| Oracle | CTE and window | 25.05 ± 19.90 | 31.65 ± 1.97 | +26.4% | 11,632 | 11,464 | -1.4% |
| Oracle | UPDATE | 27.78 ± 15.83 | 19.25 ± 15.11 | -30.7% | 9,408 | 9,408 | 0.0% |

The before build is the same saved pre-atomic-filter baseline used for the
initial atomic comparison. The after build includes token filtering in both
atomic scopes and the current context and repository dispatch APIs. Both use
the shared no-match result and lazy postfix dispatch. The matrix measures
full statement parsing, including lexing, in steady state after setup has
initialized the candidate caches. The shared fixtures exercise ordinary
expression scopes.

JMH 1.37 used Temurin 21.0.10, one worker, and a 512 MiB G1 heap. Each case
used two JVM forks, four one-second warmup iterations, and four half-second
measurement iterations with `-prof gc`. Each dialect's before and after
blocks ran sequentially, alternating which build went first by dialect.

The local `sqm-benchmarks/target/current-dispatch` directory contains the
two JARs, `Run.ps1`, per-dialect logs and results, merged `before.json` and
`after.json`, both ANSI join JFR recordings, and the paired-run CSVs. Run
the script from the repository root to reproduce the matrix and profiles.

The benchmark harness, `MatchResult`, and `PostfixExprParser` class files
were byte-identical. The class differences were in the atomic parser,
repository dispatch, context APIs, and dialect registrations. Both builds
returned the same statement type and rendered SQL for all 20 cases.
Maven verification passed 3,919 tests for the current build.

#### ANSI join `parseIfMatch` profile

Each recording covered one 20-second measurement after six one-second
warmup iterations. The table uses execution samples from the JMH worker
over the same 16-second window, starting three seconds after recording
began. Paths can overlap within a stack.

| Sampled path | Before, 339 samples | After, 210 samples |
| --- | ---: | ---: |
| Registry lookup | 127 (37.46%) | 67 (31.90%) |
| `parseIfMatch` on stack | 162 (47.79%) | 85 (40.48%) |
| Registry lookup through `parseIfMatch` | 70 (20.65%) | 23 (10.95%) |
| Atomic expression parser on stack | 147 (43.36%) | 64 (30.48%) |
| Atomic expression parser calling `parseIfMatch` | 109 (32.15%) | 38 (18.10%) |
| Registry lookup through an atomic probe | 56 (16.52%) | 4 (1.90%) |

The instrumented parse counted **227 → 67** `parseIfMatch` calls. Atomic
probes fell from **191 to 31**, including **174 → 14** misses. All 17 successful
atomic probes remained. Both builds made zero shared postfix probes on
this fixture. The counter used each build's active repository hints and
ran separately from JFR and JMH. The percentages show stack composition.
The benchmark measures time per parse.

#### PostgreSQL UPDATE same-JVM check

Each diagnostic JVM loaded both builds with separate class loaders. After
six seconds of warmup, it alternated eight paired batches of 6,000 parses
on one thread. A separate arithmetic loop tracked execution speed. The
paired delta is the median of the eight after-minus-before differences.

| Run | Before median µs/op | After median µs/op | Paired latency Δ | Control loop ns/iteration |
| --- | ---: | ---: | ---: | ---: |
| 1 | 13.68 | 10.20 | −3.47 µs | 0.99 |
| 2 | 28.66 | 22.92 | −5.98 µs | 2.21 |

The paired runs support lower latency for this workload. Their median
gains were smaller than the 14.15 µs difference in the full matrix.

### Initial atomic filter measurements

#### Full benchmark matrix

The filter lowered mean latency in 12 of 20 cases. All 20 pairs of JMH
99.9% intervals overlapped. The profiled ANSI join averaged **58.27 →
49.92 µs/op**. SQL Server join had the largest mean increase, from
54.56 to 85.46 µs/op, with wide intervals in both runs. Both SQL Server
paired runs below favored the filter.

Allocation stayed within 2% in 19 cases. ANSI UPDATE was the exception,
at **9,408 → 8,840 B/op** (−6.0%). Both after forks allocated less
than either before fork. ANSI join was 17,525 → 17,569 B/op. Allocation
is JMH's `gc.alloc.rate.norm`. Deltas use unrounded means.

| Dialect | Workload | Before µs/op | After µs/op | Latency Δ | Before B/op | After B/op | Allocation Δ |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| ANSI | Simple SELECT | 13.72 ± 10.52 | 11.44 ± 12.76 | -16.6% | 3,768 | 3,752 | -0.4% |
| ANSI | Join and aggregate | 58.27 ± 6.87 | 49.92 ± 7.21 | -14.3% | 17,525 | 17,569 | +0.3% |
| ANSI | CTE and window | 31.34 ± 14.14 | 41.38 ± 5.25 | +32.0% | 11,520 | 11,593 | +0.6% |
| ANSI | UPDATE | 33.29 ± 4.84 | 22.66 ± 20.70 | -31.9% | 9,408 | 8,840 | -6.0% |
| PostgreSQL | Simple SELECT | 11.86 ± 7.89 | 15.40 ± 3.62 | +29.9% | 3,752 | 3,752 | 0.0% |
| PostgreSQL | Join and aggregate | 69.47 ± 29.65 | 51.75 ± 10.04 | -25.5% | 17,621 | 17,361 | -1.5% |
| PostgreSQL | CTE and window | 31.92 ± 22.70 | 23.11 ± 16.20 | -27.6% | 11,432 | 11,576 | +1.3% |
| PostgreSQL | UPDATE | 31.43 ± 20.21 | 25.37 ± 2.53 | -19.3% | 9,328 | 9,216 | -1.2% |
| MySQL | Simple SELECT | 21.23 ± 16.37 | 13.79 ± 4.71 | -35.0% | 3,752 | 3,764 | +0.3% |
| MySQL | Join and aggregate | 42.46 ± 30.71 | 44.35 ± 9.62 | +4.5% | 17,489 | 17,653 | +0.9% |
| MySQL | CTE and window | 39.54 ± 8.85 | 32.49 ± 6.45 | -17.8% | 11,597 | 11,588 | -0.1% |
| MySQL | UPDATE | 21.63 ± 15.39 | 19.79 ± 11.35 | -8.5% | 9,288 | 9,192 | -1.0% |
| SQL Server | Simple SELECT | 15.00 ± 4.40 | 19.57 ± 9.70 | +30.5% | 3,832 | 3,832 | 0.0% |
| SQL Server | Join and aggregate | 54.56 ± 44.11 | 85.46 ± 24.05 | +56.6% | 17,525 | 17,693 | +1.0% |
| SQL Server | CTE and window | 36.49 ± 1.56 | 31.70 ± 8.15 | -13.1% | 11,696 | 11,680 | -0.1% |
| SQL Server | UPDATE | 25.13 ± 18.31 | 18.04 ± 14.20 | -28.2% | 9,408 | 9,392 | -0.2% |
| Oracle | Simple SELECT | 12.81 ± 7.24 | 13.91 ± 5.49 | +8.6% | 3,768 | 3,752 | -0.4% |
| Oracle | Join and aggregate | 52.18 ± 31.71 | 65.71 ± 25.68 | +25.9% | 17,325 | 17,565 | +1.4% |
| Oracle | CTE and window | 43.08 ± 14.20 | 28.20 ± 14.24 | -34.5% | 11,529 | 11,544 | +0.1% |
| Oracle | UPDATE | 25.78 ± 18.53 | 28.61 ± 1.83 | +10.9% | 9,328 | 9,312 | -0.2% |

The before and after builds both use the shared no-match result and lazy
postfix dispatch. The before JAR is the final build from the postfix rerun.
Both variants were measured before the registration API and context selection
were consolidated. The matrix uses the
[same JMH settings and dialect order](#final-lazy-postfix-dispatch), with
two forks per case and `-prof gc`. The timed operation includes lexing and
full statement parsing after setup has initialized the candidate cache.

The local `sqm-benchmarks/target/atomic-filter` directory contains both
JARs, `Run.ps1`, the per-dialect logs, merged `before.json` and `after.json`,
the ANSI join JFR recordings, and the paired-run CSVs. Run the local script
from the repository root to reproduce the matrix and profiles with these JARs.

The benchmark harness, `MatchResult`, and `PostfixExprParser` were
byte-identical between the two JARs. The differing class entries cover the
atomic parser, dispatch cache, SPI, and parser registrations. All 20
fixtures agreed on the parsed statement type and rendered SQL. Maven
verification passed 3,915 tests.

#### ANSI join `parseIfMatch` profile

Each JFR run used six one-second warmup iterations and one 20-second
measurement. The analysis uses 16 seconds of JMH worker execution samples,
starting three seconds after recording began. A stack can contain several
of these paths.

| Sampled path | Before, 525 samples | After, 352 samples |
| --- | ---: | ---: |
| Registry lookup | 217 (41.33%) | 117 (33.24%) |
| `parseIfMatch` on stack | 244 (46.48%) | 122 (34.66%) |
| Registry lookup through `parseIfMatch` | 119 (22.67%) | 28 (7.95%) |
| Atomic expression parser on stack | 218 (41.52%) | 104 (29.55%) |
| Atomic expression parser calling `parseIfMatch` | 157 (29.90%) | 58 (16.48%) |
| Registry lookup through an atomic probe | 86 (16.38%) | 5 (1.42%) |

A separate instrumented parse counted **227 → 67** conditional probes.
Atomic probes fell **191 → 31**, with misses falling **174 → 14**.
All 17 successful atomic probes remained. The counter used the active
repository hints in each build and ran separately from JFR and JMH. The
samples show which paths remained hot. The matrix measures time per parse.

#### ANSI and SQL Server join same-JVM check

Each JVM loaded both builds with separate class loaders. After six seconds
of warmup, it alternated eight paired batches of 6,000 parses on one thread.
A separate arithmetic loop tracked execution speed. The paired delta is the
median of the eight after-minus-before differences.

| Workload | Before median µs/op | After median µs/op | Paired latency Δ | Control loop ns/iteration |
| --- | ---: | ---: | ---: | ---: |
| ANSI join, run 1 | 25.30 | 19.84 | −5.43 µs | 1.00 |
| ANSI join, run 2 | 54.53 | 45.35 | −10.24 µs | 2.22 |
| SQL Server join, run 1 | 57.01 | 47.38 | −8.29 µs | 2.22 |
| SQL Server join, run 2 | 57.37 | 45.16 | −12.12 µs | 2.22 |

The filter had lower median latency in both workloads in these paired runs.
The full matrix gives the results for independent JVM forks and all 20 cases.

## Shared no-match result

`MatchResult.notMatched()` now returns one immutable result across type
parameters. The result has `match == false` and a null payload.
[Implementation](../../sqm-parser/src/main/java/io/sqm/parser/spi/MatchResult.java#L78) ·
[Regression test](../../sqm-parser/src/test/java/io/sqm/parser/spi/MatchResultTest.java#L40)

**Allocation fell 25.3–36.1% in all 20 cases**, saving 1,700–7,452 bytes per
parse. In each case, both after forks allocated less than either before fork.

**Latency varied across the matrix.** Six after means were lower and 14 were
higher. The JMH 99.9% intervals overlapped in 19 cases.
ANSI Simple SELECT was the exception, at 8.64 ± 5.85 µs before and
15.99 ± 0.61 µs after in the full run. Its follow-up also had a higher
after mean, with substantial variation between before forks.

### Full parser matrix

Latency is the per-operation mean and JMH's 99.9% error margin.
Allocation is `gc.alloc.rate.norm`. Percentages use the unrounded means.

| Dialect | Workload | Before µs/op | After µs/op | Latency Δ | Before B/op | After B/op | Allocation Δ |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| ANSI | Simple SELECT | 8.64 ± 5.85 | 15.99 ± 0.61 | +85.0% | 5,468 | 3,768 | -31.1% |
| ANSI | Join and aggregate | 60.94 ± 2.32 | 85.49 ± 30.92 | +40.3% | 24,253 | 17,489 | -27.9% |
| ANSI | CTE and window | 26.17 ± 19.07 | 46.26 ± 11.58 | +76.8% | 15,432 | 11,457 | -25.8% |
| ANSI | UPDATE | 25.22 ± 20.43 | 40.92 ± 6.43 | +62.3% | 13,752 | 9,409 | -31.6% |
| PostgreSQL | Simple SELECT | 13.23 ± 7.62 | 11.16 ± 8.56 | -15.7% | 5,600 | 3,768 | -32.7% |
| PostgreSQL | Join and aggregate | 40.42 ± 35.47 | 63.30 ± 7.37 | +56.6% | 24,417 | 17,417 | -28.7% |
| PostgreSQL | CTE and window | 38.41 ± 5.76 | 40.13 ± 8.21 | +4.5% | 15,477 | 11,353 | -26.6% |
| PostgreSQL | UPDATE | 26.78 ± 24.35 | 42.00 ± 30.62 | +56.9% | 13,768 | 8,873 | -35.6% |
| MySQL | Simple SELECT | 11.66 ± 8.64 | 16.94 ± 3.56 | +45.3% | 5,600 | 3,752 | -33.0% |
| MySQL | Join and aggregate | 59.68 ± 28.85 | 68.22 ± 17.42 | +14.3% | 24,173 | 17,305 | -28.4% |
| MySQL | CTE and window | 27.46 ± 19.94 | 41.90 ± 6.40 | +52.6% | 15,624 | 11,489 | -26.5% |
| MySQL | UPDATE | 35.72 ± 9.03 | 32.19 ± 18.09 | -9.9% | 13,724 | 8,776 | -36.1% |
| SQL Server | Simple SELECT | 12.34 ± 7.84 | 16.83 ± 2.67 | +36.4% | 5,792 | 3,848 | -33.6% |
| SQL Server | Join and aggregate | 46.45 ± 39.42 | 70.76 ± 7.99 | +52.3% | 24,981 | 17,529 | -29.8% |
| SQL Server | CTE and window | 38.96 ± 2.01 | 42.80 ± 2.27 | +9.9% | 15,697 | 11,721 | -25.3% |
| SQL Server | UPDATE | 31.93 ± 15.60 | 39.72 ± 10.06 | +24.4% | 14,096 | 9,409 | -33.3% |
| Oracle | Simple SELECT | 22.38 ± 10.34 | 11.95 ± 9.35 | -46.6% | 5,468 | 3,636 | -33.5% |
| Oracle | Join and aggregate | 110.93 ± 90.17 | 77.73 ± 27.17 | -29.9% | 24,245 | 17,261 | -28.8% |
| Oracle | CTE and window | 46.35 ± 15.95 | 40.62 ± 2.89 | -12.4% | 15,429 | 11,417 | -26.0% |
| Oracle | UPDATE | 45.07 ± 6.68 | 33.01 ± 19.52 | -26.8% | 13,849 | 9,328 | -32.6% |

### ANSI Simple SELECT follow-up

Four one-fork runs per variant were interleaved in balanced order
(`before, after, after, before, after, before, before, after`). Each fork
used five one-second warmup iterations and four half-second measurements.
The table lists each fork's mean and the equally weighted mean across forks.

| Variant | Fork means in µs/op | Mean µs/op | Mean B/op |
| --- | --- | ---: | ---: |
| Before | 7.06, 7.10, 16.23, 14.25 | 11.16 | 5,600 |
| After | 14.82, 15.38, 15.72, 14.73 | 15.16 | 3,752 |

The follow-up confirmed lower allocation and showed substantial variation
between baseline forks. Raw results are saved as `ansi-simple-*.json` in the
matrix output directory. The JIT investigation below checked whether the
latency difference persists under the same execution conditions.

### ANSI Simple SELECT JIT investigation

**The slowdown tracked CPU execution speed across JVM runs.** Both parser
builds ran near 6 µs in fast runs and near 14–15 µs in slow runs. An
independent arithmetic loop with identical C2 instructions changed speed
alongside both parsers. The measurements do not identify the underlying
host or VM mechanism.

**Inlining and x86-64 code.** On Temurin 21.0.10, HotSpot C2 inlined
`MatchResult.notMatched()` in both `ParseContext.parseIfMatch` overloads and
through the atomic and postfix dialect hooks. In the before build, the
compiled factory advances the thread-local allocation pointer by 24 bytes
and initializes the result. In the after build, `movabs` loads the constant
reference into the return register. The unchecked generic cast emits no
runtime type check.

| C2 main code in the representative captures | Before, bytes | After, bytes |
| --- | ---: | ---: |
| `MatchResult.notMatched` | 176 | 88 |
| `ParseContext.parseIfMatch` without a left-hand side | 4,368 | 4,272 |
| `ParseContext.parseIfMatch` with a left-hand side | 4,288 | 4,224 |
| `PostfixExprParser.parse` | 2,224 | 2,224 |

Some higher-level inlining choices varied by fork. For example,
`SelectQueryParser.parse` compiled to about 8.8 or 14.8 KB in either build,
depending on whether HotSpot inlined inner `ParseContext.parse` calls. Both
code shapes occurred in fast or slow forks, so that difference did not
predict latency.

**Same-JVM control.** A diagnostic runner loaded the two JARs separately
in one JVM and alternated batches of 25,000 parses on the same thread. It
timed a separate rotate-and-add loop after each pair. The hot loop was
byte-for-byte identical across all four JVM runs. The table reports medians
of eight paired batches per run.

| JVM run | Before parser µs/op | After parser µs/op | Control loop ns/iteration |
| --- | ---: | ---: | ---: |
| 1 | 6.05 | 5.87 | 0.99 |
| 2 | 14.29 | 13.92 | 2.22 |
| 3 | 15.06 | 14.25 | 2.23 |
| 4 | 6.13 | 6.09 | 0.98 |

Benchmarks restricted to one logical CPU still produced fast and slow
forks for both builds. In one changed-build JFR run, benchmark worker CPU
time went from 15.29 to 7.17 µs per parse between measurement iterations,
with the main parser compilations still installed. The calibrated,
same-JVM runs put the parser difference at 0.04–0.81 µs per parse in favor
of the shared result. They do not establish a small latency gain on their
own. The allocation reduction remains the reliable result.

The local `no-match-matrix/jit` output directory contains the compilation
logs, machine code decoded with LLDB, JFR recordings, and control-run CSVs.

### Run configuration

JMH 1.37 on Windows 11, Intel Core i7-8565U, Temurin 21.0.10, 512 MiB G1 heap,
and one worker. Each case used two JVM forks, four seconds of warmup per
fork, and four half-second measurements per fork. Both runs used the same
benchmark inputs and settings. A byte-for-byte comparison of all 2,996
class files in the shaded JARs identified `MatchResult.class` as the only
difference.

```powershell
$dir = 'sqm-benchmarks/target/no-match-matrix'
foreach ($variant in 'before', 'after') {
    java -jar "$dir/benchmarks-$variant.jar" 'SqlBenchmark\.parse$' -f 2 -wi 4 -w 1s -i 4 -r 500ms -jvmArgsAppend '-Xms512m -Xmx512m' -foe true -prof gc -rf json -rff "$dir/$variant.json"
}
```

The local output directory contains the two benchmark JARs and both JMH
JSON files. Maven `verify` passed 3,901 tests, including the reuse test and
all 20 benchmark fixtures.

## Where the time went in the original baseline

**Speculative parser dispatch is the first CPU target.** Registry lookup appeared in 49% of
sampled stacks for the ANSI join and aggregate query. Calls through
`parseIfMatch` accounted for 29 percentage points. An instrumented parse of
the same SQL recorded 312 conditional probes, of which 290 returned no match.
The shared postfix parser made 85 of those probes, all misses.

JFR recorded 418 execution samples from the timed benchmark worker. This is a
profile of one warmed-up, single-threaded ANSI query. The percentages count
samples containing the named path. A stack can include several paths.

| Path | Samples | Share |
| --- | ---: | ---: |
| Parser registry lookup | 205 | 49.0% |
| ↳ From conditional `parseIfMatch` | 121 | 28.9% |
| ↳ From `parse` | 84 | 20.1% |
| Postfix expression parser, including its child parsers and probes | 211 | 50.5% |
| Atomic expression parser, including its child parsers and probes | 162 | 38.8% |
| Lexer, including token and lexeme creation | 12 | 2.9% |

Each `parseIfMatch` call pushes a parser frame and resolves a handler in
`DefaultParsersRepository` before it checks whether the syntax matches.
The shared postfix loop tries five handlers after each expression. On ordinary
columns, literals, and function results followed by a clause, comma, or
closing parenthesis, those attempts can all miss. The atomic parser has a
longer chain, including `CASE`, casts, arrays, parameters, and functions.
[Conditional dispatch](../../sqm-parser/src/main/java/io/sqm/parser/spi/ParseContext.java#L283) ·
[Registry lookup](../../sqm-parser/src/main/java/io/sqm/parser/DefaultParsersRepository.java#L28) ·
[Postfix probes](../../sqm-parser/src/main/java/io/sqm/parser/PostfixExprParser.java#L73) ·
[Atomic probes](../../sqm-parser/src/main/java/io/sqm/parser/AtomicExprParser.java#L107)

| Workload | Atomic misses / probes | Postfix misses / probes |
| --- | ---: | ---: |
| Simple SELECT | 45 / 49 | 20 / 20 |
| Join and aggregate | 174 / 191 | 85 / 85 |
| CTE and window function | 94 / 103 | 45 / 45 |
| UPDATE | 128 / 139 | 55 / 55 |

These counts came from one parse per fixture in a diagnostic context that
delegated to the regular parser and recorded the result of each
`parseIfMatch` call by caller. ANSI and PostgreSQL gave the same counts
for this shared SQL. The diagnostic context was used for call counts only.
The JFR profile and JMH timings use the normal parser entry point.

The lexer is a separate allocation opportunity. Standalone lexing of the ANSI
join allocated **8,056 B/op**, and the lexer accounted for about 3% of
execution samples inside the full parse. Measure token and numeric-literal
allocation separately if allocation remains a concern. Consider registry map
replacement and lexer CPU tuning after measuring the dispatch changes. The
single-threaded lookup samples give no estimate of lock contention.

## Postfix experiment

An isolated variant checked the built-in suffix prefixes after the dialect
hook, then ran the normal suffix loop for eligible tokens. On the ANSI join,
this removed all 85 postfix probes and reduced total conditional probes from
312 to 227. The variant matched the control's parsed statement types and
rendered SQL on all 20 benchmark fixtures, plus rendered SQL or error messages
on 11 targeted cases for casts, arrays, collations, time-zone clauses, and
Oracle MODEL references.

| ANSI join | Mean µs/op | JMH error at 99.9% confidence | Bytes/op |
| --- | ---: | ---: | ---: |
| Control | 38.10 | ±19.90 µs | 24,430 |
| Skip impossible postfix suffixes | 42.97 | ±20.92 µs | 22,529 |

The comparison used three JVM forks per variant, five one-second warmup
iterations, and four half-second measurement iterations per fork.
The variant allocated **7.8% less**, with a reduction in each fork. Its
observed mean parse time increased and the intervals overlap. The CPU benefit
still needs evidence. The postfix and no-match changes remove some of the same
allocations, so compare each change and their combination before estimating
the combined benefit.

## Baseline context

The original ANSI join measured **53.17 µs per parse** and **24,253 B/op**.
The two JVM forks averaged roughly 71 and 36 µs per parse. Use repeated runs
with the same JDK, heap, inputs, and benchmark settings to evaluate latency
changes. Confirm the result on other workloads and dialects, especially those
whose SQL actually takes the postfix branches.
[Benchmark setup and full baseline](../../sqm-benchmarks/README.md)
