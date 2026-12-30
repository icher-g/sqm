# SQM renderer performance

## Current benchmark coverage

The renderer was measured on the same seven statements in ANSI, PostgreSQL,
MySQL, SQL Server, and Oracle. The 35 cases cover simple filters, joins and
aggregation, CTEs and window functions, correlated subqueries, `UNION ALL`,
and an `UPDATE` with arithmetic and a compound filter. Rendering starts with
a prebuilt statement model and produces SQL with inline literals.

## Current throughput and allocation

| Workload | Cases | Renders/s with one worker | Bytes/render |
| --- | ---: | ---: | ---: |
| Small SELECT | 5 | 697,652–1,710,863 | 512–704 |
| Medium SELECT | 10 | 123,820–358,556 | 2,528–4,680 |
| Large SELECT | 15 | 18,891–57,733 | 9,808–22,865 |
| UPDATE | 5 | 311,780–484,609 | 1,976–2,312 |

Each range spans the case means in its group. The highest measured total was
**3,808,507 renders/s** for MySQL Simple SELECT with eight workers.
[Benchmark setup and per-case results](SQM_THROUGHPUT.md)
