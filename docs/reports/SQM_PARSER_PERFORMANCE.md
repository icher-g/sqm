# SQM parser performance

## Current benchmark coverage

The parser was measured on the same seven SQL statements in ANSI, PostgreSQL,
MySQL, SQL Server, and Oracle. The 35 cases cover simple filters, joins and
aggregation, CTEs and window functions, correlated subqueries, `UNION ALL`,
and an `UPDATE` with arithmetic and a compound filter. Parsing starts with
SQL text and includes tokenization and statement model construction.

## Current throughput and allocation

| Workload | Cases | Parses/s with one worker | Bytes/parse |
| --- | ---: | ---: | ---: |
| Small SELECT | 5 | 85,586–150,817 | 3,752–3,832 |
| Medium SELECT | 10 | 21,199–58,735 | 11,488–17,849 |
| Large SELECT | 15 | 3,760–12,237 | 46,737–72,171 |
| UPDATE | 5 | 39,197–69,231 | 9,216–9,408 |

Each range spans the case means in its group. The highest measured total was
**337,640 parses/s** for PostgreSQL Simple SELECT with eight workers.
[Benchmark setup and per-case results](SQM_THROUGHPUT.md)
