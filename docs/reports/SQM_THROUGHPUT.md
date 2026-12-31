# SQM parser and renderer throughput

## Current benchmark workloads

The suite verifies that each of the seven statements below parses and renders in
**ANSI, PostgreSQL, MySQL, SQL Server, and Oracle**, for 35 cases per operation.
For dialect-specific features, see [SQL model and dialect support](../model/MODEL.md#representability-vs-dialect-support).

| Workload | Statements covered | Cases per operation | Parses/s | Renders/s |
| --- | --- | ---: | ---: | ---: |
| Small SELECT | Single-table SELECT with an equality filter | 5 | 85,586–150,817 | 697,652–1,710,863 |
| Medium SELECT | Join with grouped aggregation and a compound filter, plus a CTE with a partitioned window function | 10 | 21,199–58,735 | 123,820–358,556 |
| Large SELECT | Multi-CTE report with joins and window functions, a query with correlated and nested subqueries, and a three-branch `UNION ALL` report | 15 | 3,760–12,237 | 18,891–57,733 |
| `UPDATE` | Arithmetic and string assignments with a compound filter | 5 | 39,197–69,231 | 311,780–484,609 |

The range in each row spans the slowest and fastest case means with one worker.

## Throughput by worker count

The scaling run used the highest-throughput single-worker case for each operation. Each entry is the total rate across the workers.

| Workers | Parse PostgreSQL Simple SELECT | Render MySQL Simple SELECT |
| ---: | ---: | ---: |
| 1 | 150,817 | 1,710,863 |
| 2 | 228,440 | 1,414,515 |
| 4 | 217,602 | 2,605,576 |
| 8 | 337,640 | 3,808,507 |

Highest measured parse rate was **337,640 queries/s** with 8 workers.

Highest measured render rate was **3,808,507 queries/s** with 8 workers.

The eight-worker fork means ranged from 308,373 to 366,907 parses/s and
3,639,266 to 3,977,749 renders/s. Some one-worker case means had wide timing
intervals. Use these figures as observed rates for warmed, repeated queries
on this host.

## Benchmark setup

Parsing takes SQL text and returns a statement model, including tokenization.
Rendering takes a prebuilt statement and returns SQL with inline literals.
The numbers represent steady-state in-process throughput on a single machine.

The build is SQM `67baec53`. The run used an Intel Core i7-8565U with eight logical CPUs and Temurin HotSpot 21.0.10 on Windows. JMH 1.37 used throughput mode, two forks, four one-second warmup iterations, four half-second measurements per fork, and a 512 MiB G1 heap. The parser uses ordinary registry lookup at the arithmetic precedence hand-offs.

Raw JMH data and the CSV are in `sqm-benchmarks/target/current-throughput`.

## Full matrix

Rates show each one-worker mean and JMH 99.9% error margin. Allocation is normalized per operation.

| Dialect | Workload | Parse queries/s | Parse B/query | Render queries/s | Render B/query |
| --- | --- | ---: | ---: | ---: | ---: |
| ANSI | Simple SELECT | 148,047 ± 106,248 | 3,752 | 1,709,654 ± 1,339,715 | 512 |
| ANSI | Join and aggregate | 22,186 ± 7,761 | 17,657 | 123,820 ± 24,400 | 3,568 |
| ANSI | CTE and window | 57,363 ± 43,893 | 11,488 | 276,026 ± 202,899 | 2,544 |
| ANSI | UPDATE | 42,084 ± 16,131 | 9,216 | 324,416 ± 19,109 | 2,032 |
| ANSI | Multi-CTE report | 10,151 ± 7,378 | 63,834 | 43,110 ± 31,558 | 16,832 |
| ANSI | Correlated subqueries | 8,985 ± 6,832 | 46,962 | 57,733 ± 43,510 | 9,824 |
| ANSI | UNION ALL report | 8,207 ± 6,474 | 71,686 | 32,189 ± 25,826 | 18,144 |
| PostgreSQL | Simple SELECT | 150,817 ± 114,442 | 3,768 | 1,040,781 ± 52,256 | 512 |
| PostgreSQL | Join and aggregate | 21,687 ± 1,112 | 17,389 | 217,622 ± 167,173 | 3,568 |
| PostgreSQL | CTE and window | 58,735 ± 42,918 | 11,592 | 199,853 ± 112,706 | 2,528 |
| PostgreSQL | UPDATE | 39,197 ± 4,818 | 9,296 | 484,609 ± 341,863 | 1,976 |
| PostgreSQL | Multi-CTE report | 10,126 ± 8,137 | 63,538 | 42,712 ± 31,424 | 16,832 |
| PostgreSQL | Correlated subqueries | 7,459 ± 284 | 47,522 | 40,503 ± 3,018 | 9,808 |
| PostgreSQL | UNION ALL report | 6,995 ± 4,679 | 71,366 | 44,483 ± 34,527 | 18,120 |
| MySQL | Simple SELECT | 98,164 ± 1,384 | 3,752 | 1,710,863 ± 1,339,993 | 512 |
| MySQL | Join and aggregate | 28,335 ± 19,252 | 17,849 | 140,543 ± 3,445 | 3,568 |
| MySQL | CTE and window | 36,990 ± 1,137 | 11,520 | 358,556 ± 109,123 | 2,584 |
| MySQL | UPDATE | 55,732 ± 38,915 | 9,300 | 320,307 ± 6,928 | 2,040 |
| MySQL | Multi-CTE report | 6,291 ± 366 | 63,602 | 47,419 ± 33,057 | 16,944 |
| MySQL | Correlated subqueries | 12,237 ± 10,291 | 47,953 | 41,762 ± 1,534 | 9,824 |
| MySQL | UNION ALL report | 5,503 ± 500 | 71,734 | 44,483 ± 33,633 | 18,432 |
| SQL Server | Simple SELECT | 90,811 ± 5,489 | 3,832 | 1,664,045 ± 1,252,602 | 512 |
| SQL Server | Join and aggregate | 36,675 ± 24,616 | 17,736 | 133,432 ± 6,049 | 3,712 |
| SQL Server | CTE and window | 32,029 ± 11,457 | 11,708 | 289,554 ± 223,731 | 2,528 |
| SQL Server | UPDATE | 69,231 ± 57,555 | 9,408 | 311,780 ± 19,758 | 2,040 |
| SQL Server | Multi-CTE report | 5,751 ± 808 | 63,938 | 44,008 ± 34,403 | 17,344 |
| SQL Server | Correlated subqueries | 12,146 ± 9,985 | 47,581 | 41,041 ± 2,602 | 9,904 |
| SQL Server | UNION ALL report | 5,412 ± 249 | 72,171 | 42,071 ± 34,453 | 18,864 |
| Oracle | Simple SELECT | 85,586 ± 6,368 | 3,768 | 697,652 ± 193,406 | 704 |
| Oracle | Join and aggregate | 21,199 ± 11,390 | 17,713 | 167,047 ± 133,336 | 4,680 |
| Oracle | CTE and window | 35,264 ± 14,274 | 11,580 | 134,461 ± 21,699 | 3,288 |
| Oracle | UPDATE | 57,512 ± 44,155 | 9,312 | 358,548 ± 365,721 | 2,312 |
| Oracle | Multi-CTE report | 5,458 ± 114 | 63,422 | 18,891 ± 4,932 | 22,335 |
| Oracle | Correlated subqueries | 3,760 ± 4,160 | 46,737 | 51,925 ± 49,112 | 13,216 |
| Oracle | UNION ALL report | 6,396 ± 4,178 | 71,106 | 19,492 ± 5,275 | 22,865 |
