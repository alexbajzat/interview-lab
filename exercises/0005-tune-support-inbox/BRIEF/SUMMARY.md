# Debug a slow support inbox

Agents see slow ticket lists, inconsistent HTTP errors and overlapping exports. Repair the Spring service and tune the PostgreSQL query used by the reporting screen. Both screens show the newest open tickets for one queue and UTC day.

**0005-tune-support-inbox · Senior debugging · Java 21 / Spring Boot 3.5.3 / PostgreSQL 14+ · 60 minutes**

Spend 50 minutes on the four rounds and use 10 minutes for questions anywhere along the way. Start in [project/](../project/). The [run guide](../project/README.md) includes prerequisites and focused commands.

## 1 · Hibernate performance · 10 min

```sh
./mvnw -q -Dtest=InboxTest#rowBudget -Dspring.jpa.show-sql=true test
```

[Inbox.newest](../project/src/main/java/inbox/Inbox.java) returns 20 correct rows in one query but loads 2,001 entities. Trace where the work happens. Return at most the requested number of rows from the database, with one statement and at most that many entities. Preserve descending creation time, then descending ID.

## 2 · Spring DI, REST and exceptions · 8 min

Trace [GET /queues/{queueId}/tickets](../project/src/main/java/inbox/InboxController.java) from parameter binding through error handling. Use the configured Spring policy. Accept sizes 1 through `inbox.max-size` inclusive. For out-of-range integers return HTTP 400 with `{"code":"INVALID_SIZE"}`. Add one regression test at a valid boundary.

## 3 · Java concurrency · 10 min

[ExportGate](../project/src/main/java/inbox/ExportGate.java) runs inside one JVM. While an export is active, reject every overlapping request for that queue immediately without running its callback. Other queues must proceed. Propagate failures and allow retries after completion. Explain the failing thread sequence.

## 4 · PostgreSQL performance · 22 min

```sh
python3 sql/plan.py
```

Compare both plans for 5 minutes, tune for 12, then verify for 5. Edit only [query.sql](../project/sql/query.sql) and [index.sql](../project/sql/index.sql) in this round. Add at most one index. Keep all four results identical, including order, ties and midnight boundaries. Reach at most 150 shared block accesses per measured queue. Explain one plan change and one cost of your approach.

## Finish

Run `./mvnw -q test` and the SQL check. Initially two Java tests pass, four fail and SQL results match but exceed budget. Keep fixtures and existing checks intact. Record evidence in [SUBMISSION.md](../SUBMISSION.md). Deployment and coordination across JVMs are out of scope.

**Scoring** · Correctness 30% · Diagnosis 30% · Tests and evidence 25% · Maintainability 5% · Communication 10%
