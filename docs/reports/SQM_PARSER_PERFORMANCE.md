# SQM parser performance

## Average time per query

Times cover the whole parse from SQL text to a statement model, including
tokenization.

| Query size | Benchmark queries | Original average | Current average | Change |
| --- | --- | ---: | ---: | ---: |
| Small | Simple SELECT | 13.36 µs | 9.34 µs | −30.1% |
| Medium | Join with aggregation, CTE with a window function | 44.31 µs | 34.51 µs | −22.1% |
| Large | Multi-CTE report, correlated subqueries, UNION ALL report | 228.76 µs | 155.20 µs | −32.2% |

These arithmetic averages give each query and dialect equal weight and
use the full matrix measurements. The ANSI case in the small-query
average varied across runs. The separate UPDATE workload averaged
**29.33 → 28.42 µs** (−3.1%). [ANSI Simple SELECT follow-up](#ansi-simple-select-follow-up)

## Original baseline and current parser

The original parser is the pre-optimization build from `9a01a1c0`.
Both builds ran the same 35 cases across ANSI, PostgreSQL, MySQL, SQL
Server, and Oracle using identical benchmark code and settings. All
35 cases produced identical statement types and rendered SQL.

Mean latency fell in **30 of 35 cases**, including **14 of 15 large-query
cases**. Geometric mean latency fell **26.2%** across the full matrix.
Allocation fell **24.7–33.8%** across the 35 cases.

### Timing improvements with non-overlapping intervals

The five cases below had lower means and non-overlapping JMH 99.9%
intervals. ANSI Simple SELECT also had non-overlapping intervals in the
full matrix, with different results in the follow-up.

| Dialect | Query | Original µs | Current µs | Change |
| --- | --- | ---: | ---: | ---: |
| SQL Server | Correlated subqueries | 294.44 | 147.16 | −50.0% |
| MySQL | UNION ALL report | 281.97 | 188.79 | −33.0% |
| SQL Server | UPDATE | 36.79 | 27.31 | −25.8% |
| SQL Server | Join and aggregate | 67.06 | 50.11 | −25.3% |
| PostgreSQL | Multi-CTE report | 231.18 | 188.49 | −18.5% |

### ANSI Simple SELECT follow-up

**The ANSI Simple SELECT timing difference depended on the run.** The full
matrix measured 6.99 → 10.42 µs. In four follow-up JVMs that alternated
both builds on the same thread, the current parser was faster in all 32
paired batches. Per-JVM medians ranged from 6.23–7.03 µs for the original
parser and 4.36–4.69 µs for the current parser. Across four independent JMH
forks per build, fork means ranged from 7.41–42.00 µs for the original and
4.66–11.07 µs for the current parser. The intervals in the full matrix
reflect only the variation observed in that run.

A separate instrumented parse counted 69 → 8 match attempts in the atomic
and postfix expression parsers. The timing, probe, and allocation results
are in `sqm-benchmarks/target/original-vs-current/simple-select`.

## Timing results by change

Each row is a separate before-and-after comparison. The cumulative result
above comes from rerunning the original and current parsers together.

| Change | Cases with lower means | Timing result |
| --- | ---: | --- |
| Shared no-match result | 6 of 20 | ANSI Simple SELECT rose from 8.64 to 15.99 µs in the full run. The same-JVM checks put the difference within 0.81 µs. The consistent gain was lower allocation. |
| Lazy postfix token filter | 13 of 20 | MySQL UPDATE fell from 55.52 to 22.22 µs. Two same-JVM checks found smaller reductions of 1.37–5.17 µs per parse. The other 19 interval pairs overlapped. |
| Atomic expression token filter | 14 of 20 | PostgreSQL UPDATE fell from 28.82 to 14.67 µs. Two same-JVM checks found smaller reductions of 3.47–5.98 µs per parse. The other 19 interval pairs overlapped. |
| Single lookup for optional table transforms | 19 of 35 | All timing intervals overlapped. The isolated whole-query timing effect remains inconclusive. |
| Resolve the item parser once per list | 18 of 35 | All timing intervals overlapped. The isolated whole-query timing effect remains inconclusive. |

## Full baseline comparison

<details>
<summary>35-case timing and allocation table</summary>

Timing is the mean ± JMH's 99.9% error margin. Allocation is
`gc.alloc.rate.norm`, in bytes per parse.

| Dialect | Workload | Before µs/op | After µs/op | Latency Δ | Before B/op | After B/op | Allocation Δ |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| ANSI | Simple SELECT | 6.99 ± 0.56 | 10.42 ± 0.32 | [Run-dependent](#ansi-simple-select-follow-up) | 5,468 | 3,620 | -33.8% |
| ANSI | Join and aggregate | 47.50 ± 32.15 | 33.14 ± 26.14 | -30.2% | 24,201 | 17,588 | -27.3% |
| ANSI | CTE and window | 26.16 ± 19.52 | 21.02 ± 18.97 | -19.6% | 15,484 | 11,608 | -25.0% |
| ANSI | UPDATE | 25.77 ± 19.62 | 22.98 ± 1.23 | -10.8% | 13,848 | 9,408 | -32.1% |
| ANSI | Multi-CTE report | 257.70 ± 61.64 | 130.53 ± 130.54 | -49.4% | 87,620 | 63,006 | -28.1% |
| ANSI | Correlated subqueries | 136.40 ± 105.49 | 102.51 ± 76.59 | -24.8% | 65,026 | 46,957 | -27.8% |
| ANSI | UNION ALL report | 189.64 ± 154.45 | 198.09 ± 52.72 | +4.5% | 98,387 | 70,691 | -28.2% |
| PostgreSQL | Simple SELECT | 15.72 ± 8.18 | 9.73 ± 10.63 | -38.1% | 5,616 | 3,752 | -33.2% |
| PostgreSQL | Join and aggregate | 47.13 ± 36.02 | 53.07 ± 14.21 | +12.6% | 24,285 | 17,497 | -28.0% |
| PostgreSQL | CTE and window | 39.67 ± 2.35 | 22.98 ± 22.62 | -42.1% | 15,417 | 11,580 | -24.9% |
| PostgreSQL | UPDATE | 27.69 ± 26.02 | 48.91 ± 64.33 | +76.6% | 13,848 | 9,217 | -33.4% |
| PostgreSQL | Multi-CTE report | 231.18 ± 8.69 | 188.49 ± 32.77 | -18.5% | 87,859 | 63,579 | -27.6% |
| PostgreSQL | Correlated subqueries | 134.67 ± 97.37 | 113.00 ± 75.90 | -16.1% | 64,866 | 47,198 | -27.2% |
| PostgreSQL | UNION ALL report | 249.96 ± 101.03 | 188.61 ± 6.01 | -24.5% | 98,419 | 71,519 | -27.3% |
| MySQL | Simple SELECT | 13.48 ± 7.58 | 8.07 ± 5.63 | -40.1% | 5,600 | 3,752 | -33.0% |
| MySQL | Join and aggregate | 46.13 ± 38.09 | 38.44 ± 29.37 | -16.7% | 24,361 | 17,433 | -28.4% |
| MySQL | CTE and window | 42.60 ± 8.80 | 26.93 ± 13.05 | -36.8% | 15,481 | 11,584 | -25.2% |
| MySQL | UPDATE | 26.37 ± 18.17 | 18.89 ± 17.75 | -28.4% | 13,136 | 9,092 | -30.8% |
| MySQL | Multi-CTE report | 243.82 ± 77.56 | 185.22 ± 96.67 | -24.0% | 87,895 | 63,687 | -27.5% |
| MySQL | Correlated subqueries | 207.73 ± 139.13 | 103.57 ± 76.80 | -50.1% | 66,119 | 47,605 | -28.0% |
| MySQL | UNION ALL report | 281.97 ± 61.12 | 188.79 ± 3.05 | -33.0% | 98,536 | 71,587 | -27.3% |
| SQL Server | Simple SELECT | 12.66 ± 13.62 | 9.41 ± 5.07 | -25.7% | 5,792 | 3,832 | -33.8% |
| SQL Server | Join and aggregate | 67.06 ± 3.93 | 50.11 ± 6.82 | -25.3% | 24,905 | 17,897 | -28.1% |
| SQL Server | CTE and window | 29.15 ± 23.32 | 23.09 ± 22.56 | -20.8% | 15,664 | 11,792 | -24.7% |
| SQL Server | UPDATE | 36.79 ± 1.59 | 27.31 ± 7.43 | -25.8% | 14,112 | 9,408 | -33.3% |
| SQL Server | Multi-CTE report | 228.93 ± 258.28 | 123.61 ± 99.36 | -46.0% | 90,343 | 63,866 | -29.3% |
| SQL Server | Correlated subqueries | 294.44 ± 18.31 | 147.16 ± 26.78 | -50.0% | 66,752 | 47,210 | -29.3% |
| SQL Server | UNION ALL report | 218.71 ± 180.74 | 158.40 ± 93.39 | -27.6% | 100,853 | 72,238 | -28.4% |
| Oracle | Simple SELECT | 17.94 ± 3.24 | 9.06 ± 8.02 | -49.5% | 5,616 | 3,752 | -33.2% |
| Oracle | Join and aggregate | 52.63 ± 39.99 | 53.30 ± 3.71 | +1.3% | 24,321 | 17,653 | -27.4% |
| Oracle | CTE and window | 45.07 ± 9.80 | 23.00 ± 18.53 | -49.0% | 15,449 | 11,536 | -25.3% |
| Oracle | UPDATE | 30.06 ± 20.64 | 24.01 ± 12.90 | -20.1% | 13,832 | 9,312 | -32.7% |
| Oracle | Multi-CTE report | 285.30 ± 70.98 | 160.43 ± 91.59 | -43.8% | 87,864 | 63,834 | -27.3% |
| Oracle | Correlated subqueries | 176.09 ± 84.57 | 122.51 ± 82.98 | -30.4% | 65,546 | 47,194 | -28.0% |
| Oracle | UNION ALL report | 294.87 ± 28.67 | 217.06 ± 93.57 | -26.4% | 98,276 | 71,187 | -27.6% |

</details>

JMH 1.37 ran on Temurin 21.0.10 with one worker, a 512 MiB G1 heap, and
two forks per case. Each fork used four one-second warmups and four
half-second measurements with the GC profiler. The builds ran sequentially,
alternating the starting build by dialect.

The rerun's raw JSON, JARs, and scripts are in
`sqm-benchmarks/target/original-vs-current`. Earlier run data is in
`no-match-matrix`, `postfix-lazy`, `current-dispatch`,
`optional-table-transforms`, and `list-item-parser` under the benchmark
target directory. [Benchmark setup](../../sqm-benchmarks/README.md)
