# SQM renderer performance

## Average time and allocation per query

| Query size | Benchmark queries | Original µs/render | Current µs/render | Time change | Original B/render | Current B/render | Allocation change |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Small | Simple SELECT | 3.56 | 1.07 | −70.0% | 3,680 | 550 | −85.0% |
| Medium | Join with aggregation, CTE with a window function | 17.45 | 8.06 | −53.8% | 15,410 | 3,259 | −78.9% |
| Large | Multi-CTE report, correlated subqueries, UNION ALL report | 75.61 | 34.22 | −54.7% | 64,140 | 16,015 | −75.0% |

These arithmetic averages give each query and dialect equal weight.
Timing starts with a prebuilt statement and ends with SQL containing
inline literals. The separate UPDATE workload averaged **7.61 → 3.10 µs**
(−59.3%) and **9,045 → 2,021 B** (−77.7%) per render.

## Original baseline and current renderer

The original renderer is the build from `c3872dac` before the renderer
optimizations. Both builds ran the same 35 cases across ANSI, PostgreSQL,
MySQL, SQL Server, and Oracle with identical benchmark code and settings.
They produced identical SQL and statement types for every case.

Across all 35 cases, mean render time fell from **38.99 to 17.56 µs
(−55.0%)** and mean allocation fell from **33,709 to 8,162 B per render
(−75.8%)**. All 35 mean times were lower, and 16 cases had non-overlapping
JMH 99.9% timing intervals. Allocation fell **71.6–86.3%** per case.
Both current forks allocated less than either original fork in every case.

## Results by change

Each row compares the change with the previous build in a fresh 35-case
run. The timing and allocation columns are arithmetic means.

| Change | Mean µs/render | Mean B/render | Timing evidence |
| --- | ---: | ---: | --- |
| ASCII identifier check | 30.50 → 24.41 (−20.0%) | 33,741 → 25,567 (−24.2%) | 28 cases had lower means. Three had non-overlapping intervals. |
| `ClassValue` node interface cache | 26.04 → 16.67 (−36.0%) | 25,649 → 8,242 (−67.9%) | 33 cases had lower means. Three had non-overlapping intervals. |
| 70-character SQL buffer | 15.29 → 15.37 (+0.5%) | 8,274 → 8,166 (−1.3%) | All 35 interval pairs overlapped. The latency effect remains inconclusive. |

The interface cache delivered the largest allocation reduction of the
three changes. The ASCII check and cache each reduced allocation in all
35 cases in their separate runs. The buffer change reduced allocation
in 32 cases and saved **88 B per Simple SELECT render** in every dialect.

In the complex-query profiles, identifier regex matching fell from
**30.4% of CPU samples to zero** after the ASCII check. Interface resolution
fell from **33.6% to 10.5%** after caching. With the current renderer,
identifier quoting and SQL writing account for **36.0%** and **22.7%** of
CPU samples respectively.

## Full baseline comparison

<details>
<summary>35-case timing and allocation table</summary>

Latency is the mean ± JMH's 99.9% error margin. Allocation is
`gc.alloc.rate.norm` in bytes per render.

| Dialect | Workload | Before µs/op | After µs/op | Latency Δ | Before B/op | After B/op | Allocation Δ |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| ANSI | Simple SELECT | 3.26 ± 0.78 | 1.36 ± 1.00 | -58.2% | 3,696 | 512 | -86.1% |
| ANSI | Join and aggregate | 27.67 ± 33.19 | 10.00 ± 15.61 | -63.9% | 19,144 | 3,568 | -81.4% |
| ANSI | CTE and window | 10.61 ± 7.09 | 6.80 ± 3.81 | -35.8% | 12,144 | 2,544 | -79.1% |
| ANSI | UPDATE | 10.20 ± 8.59 | 2.56 ± 2.69 | -74.9% | 9,272 | 1,976 | -78.7% |
| ANSI | Multi-CTE report | 70.51 ± 38.16 | 40.20 ± 1.59 | -43.0% | 71,745 | 17,056 | -76.2% |
| ANSI | Correlated subqueries | 64.96 ± 38.09 | 19.22 ± 15.01 | -70.4% | 49,344 | 9,824 | -80.1% |
| ANSI | UNION ALL report | 66.57 ± 50.78 | 39.72 ± 3.54 | -40.3% | 74,598 | 18,528 | -75.2% |
| PostgreSQL | Simple SELECT | 3.50 ± 8.06 | 0.84 ± 0.71 | -76.1% | 3,584 | 512 | -85.7% |
| PostgreSQL | Join and aggregate | 20.54 ± 8.86 | 7.10 ± 2.89 | -65.4% | 18,472 | 3,568 | -80.7% |
| PostgreSQL | CTE and window | 13.86 ± 7.40 | 5.20 ± 2.99 | -62.4% | 11,504 | 2,528 | -78.0% |
| PostgreSQL | UPDATE | 5.92 ± 4.08 | 3.03 ± 1.83 | -48.8% | 8,712 | 1,976 | -77.3% |
| PostgreSQL | Multi-CTE report | 83.92 ± 18.66 | 37.63 ± 2.63 | -55.2% | 64,857 | 16,832 | -74.0% |
| PostgreSQL | Correlated subqueries | 46.90 ± 27.98 | 19.38 ± 15.76 | -58.7% | 47,896 | 9,792 | -79.6% |
| PostgreSQL | UNION ALL report | 116.92 ± 12.68 | 40.32 ± 4.90 | -65.5% | 69,546 | 18,216 | -73.8% |
| MySQL | Simple SELECT | 4.81 ± 7.67 | 1.43 ± 3.12 | -70.2% | 3,536 | 512 | -85.5% |
| MySQL | Join and aggregate | 22.82 ± 23.56 | 7.41 ± 6.51 | -67.5% | 18,832 | 3,568 | -81.1% |
| MySQL | CTE and window | 14.48 ± 9.08 | 7.34 ± 3.52 | -49.3% | 11,560 | 2,584 | -77.6% |
| MySQL | UPDATE | 6.57 ± 4.72 | 2.38 ± 1.71 | -63.7% | 9,096 | 1,920 | -78.9% |
| MySQL | Multi-CTE report | 79.44 ± 5.45 | 40.97 ± 19.17 | -48.4% | 65,945 | 16,944 | -74.3% |
| MySQL | Correlated subqueries | 55.96 ± 37.86 | 22.60 ± 9.67 | -59.6% | 46,583 | 9,808 | -78.9% |
| MySQL | UNION ALL report | 86.09 ± 35.29 | 39.01 ± 1.92 | -54.7% | 73,313 | 18,432 | -74.9% |
| SQL Server | Simple SELECT | 3.28 ± 1.86 | 0.75 ± 0.49 | -77.0% | 3,736 | 512 | -86.3% |
| SQL Server | Join and aggregate | 19.47 ± 9.71 | 7.89 ± 0.43 | -59.5% | 18,568 | 3,712 | -80.0% |
| SQL Server | CTE and window | 12.33 ± 0.68 | 6.23 ± 5.00 | -49.5% | 11,704 | 2,528 | -78.4% |
| SQL Server | UPDATE | 6.87 ± 3.58 | 3.18 ± 0.22 | -53.7% | 8,992 | 1,976 | -78.0% |
| SQL Server | Multi-CTE report | 84.04 ± 18.96 | 34.43 ± 19.08 | -59.0% | 65,145 | 17,232 | -73.5% |
| SQL Server | Correlated subqueries | 52.13 ± 2.80 | 24.67 ± 1.44 | -52.7% | 43,064 | 9,888 | -77.0% |
| SQL Server | UNION ALL report | 85.64 ± 5.71 | 34.77 ± 15.80 | -59.4% | 76,273 | 18,864 | -75.3% |
| Oracle | Simple SELECT | 2.94 ± 1.13 | 0.95 ± 0.68 | -67.6% | 3,848 | 704 | -81.7% |
| Oracle | Join and aggregate | 21.37 ± 5.84 | 17.07 ± 40.50 | -20.1% | 19,224 | 4,680 | -75.7% |
| Oracle | CTE and window | 11.39 ± 12.77 | 5.56 ± 3.84 | -51.2% | 12,944 | 3,304 | -74.5% |
| Oracle | UPDATE | 8.51 ± 0.37 | 4.33 ± 1.17 | -49.2% | 9,152 | 2,256 | -75.3% |
| Oracle | Multi-CTE report | 97.11 ± 5.66 | 48.83 ± 3.79 | -49.7% | 80,921 | 22,558 | -72.1% |
| Oracle | Correlated subqueries | 42.07 ± 32.83 | 26.37 ± 14.12 | -37.3% | 51,927 | 13,232 | -74.5% |
| Oracle | UNION ALL report | 101.92 ± 16.38 | 45.11 ± 2.85 | -55.7% | 80,937 | 23,008 | -71.6% |

</details>

JMH 1.37 ran on Temurin 21.0.10 with one worker, a 512 MiB G1 heap, and
two forks per case. Each fork used four one-second warmups and four
half-second measurements with the GC profiler. The starting build
alternated by dialect.

The original-versus-current JSON, JARs, and run scripts are in
`sqm-benchmarks/target/renderer-original-vs-current`. Earlier runs and
profiles are under `ascii-identifier-check`, `node-interface-cache`, and
`sql-buffer-capacity` in the benchmark target directory.
[Benchmark setup](../../sqm-benchmarks/README.md)
