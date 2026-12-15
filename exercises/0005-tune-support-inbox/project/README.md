# Support inbox run guide

Open this folder as a Maven project. Start with the [assignment](../BRIEF/SUMMARY.md). All commands run here.

## Java

Use JDK 21. The Maven 3.9.9 wrapper resolves dependencies on first use. Tests start Spring Boot 3.5.3, MockMvc and H2 in process. There is no separate web server. The first command checks the two working scenarios.

```sh
./mvnw -q '-Dtest=InboxTest#validRequest,ExportGateTest#failedExportAllowsRetry' test
./mvnw -q -Dtest=InboxTest#rowBudget -Dspring.jpa.show-sql=true test
./mvnw -q '-Dtest=InboxTest#configuredMaximum+invalidMinimum' test
./mvnw -q -Dtest=ExportGateTest test
./mvnw -q test
```

| Failing starter test | Observed behavior |
| --- | --- |
| rowBudget | One statement, 2,001 entities for 20 tickets |
| configuredMaximum | Size 21 returns 200 with a configured maximum of 20 |
| invalidMinimum | Size 0 returns 500 |
| concurrentRequests | The second retry for the active queue is admitted |

Run tests sequentially. [InboxTest](src/test/java/inbox/InboxTest.java) uses shared Hibernate statistics. [ExportGateTest](src/test/java/inbox/ExportGateTest.java) controls overlap with latches. Full reports are under `target/surefire-reports/`.

## PostgreSQL

Use Python 3.10+ and PostgreSQL 14+ on macOS or Linux with `initdb`, `pg_ctl` and `psql` on PATH. Run as a regular user. No Python packages, Docker, credentials or running PostgreSQL service are needed.

```sh
python3 sql/plan.py
```

Each run creates a private, temporary PostgreSQL cluster using a Unix socket, seeds 288,004 tickets, compares the original and candidate, then shuts down and discards the cluster. H2 tests the application. This separate SQL workload exercises PostgreSQL's planner on the reporting query.

- Inspect [seed.sql](sql/seed.sql) for data distribution and existing indexes. Timestamps represent UTC. Keep [baseline.sql](sql/baseline.sql), seed and runner unchanged.
- Keep the `:queue_id` and `:'day'` inputs in [query.sql](sql/query.sql). Return the same columns and newest 20 open tickets for any requested queue and day. Preserve the existing indexes, data and planner settings. Write optional DDL in [index.sql](sql/index.sql).
- Compare the two original plans with the candidate plans. Inspect scan type, actual rows, rows removed, sort and buffers. Budget uses root shared hits plus reads from a second warm measurement. Child counts overlap with the root. Timing and estimates can vary.
- The script compares ordered output for a busy queue, a quieter queue, dates at the day boundary and an empty day. Exit status 1 is expected until the budget passes.

Ask for a hint or a walkthrough at any point.
