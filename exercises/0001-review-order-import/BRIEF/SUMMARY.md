# Review the order import PR

A catalog service is adding bulk order imports and an order-history endpoint. Review the proposed Spring Boot/Hibernate PR for production readiness and leave prioritized findings plus a merge decision. Review code and configuration; implementing fixes is optional.

**Senior · Java 21 · Spring Boot 3.5.0 / Hibernate 6.6 · 45 minutes · Code review**

## Start here

Read [the PR description](../review/PR.md), then [the diff](../review/PR.patch). `project/` is the proposed head; unchanged files are context. Focus on interactions among persistence configuration, transaction boundaries, queries, and tests. The versions are intentionally fixed for this exercise, not a dependency-upgrade assignment.

## Requirements and operating context

- An import contains 1–500 orders, each with 1–20 positive-quantity lines. An unknown SKU or insufficient stock rejects that order. Rejected orders leave **no order, line, or stock changes**; other valid orders commit independently.
- Concurrent requests can reserve the same SKU. Accepted reservations must never exceed available stock. Duplicate delivery/retry handling is provided upstream and is out of scope.
- History returns complete orders, newest ID first, with accurate totals and a maximum page size of 100. There can be two million orders and up to 20 lines each. A page request must not hydrate the entire history.
- Production uses PostgreSQL 16, READ COMMITTED, eight application replicas, and a 120-connection database limit. Reserve 24 connections for other clients/operations. Hibernate uses Spring's default proxy transaction mode.
- Flyway owns production schema changes. Customer emails must not appear in production diagnostic logs. The default configuration is production-effective; deployment supplies credentials but no JPA, logging, or pool overrides. Local/test profiles are not used in production.
- Authentication/authorization and request deduplication are upstream. No remote calls occur inside this service. Do not review those systems.

## Timebox and submission

Spend 5 minutes on context, 25 reviewing, 10 writing findings/test proposals, and 5 prioritizing. Stop at 45 minutes; finding everything is not required.

Use [SUBMISSION.md](../SUBMISSION.md). Aim for 5–8 strong findings: severity (`critical`, `major`, `minor`, `suggestion`), file/line, trigger, consequence, and actionable fix. Include a merge decision, your top three blockers, three targeted regression checks, one good design choice, and any uncertainty. Combine symptoms with the same cause. A test plan is sufficient; distinguish predicted behavior from observations.

## Setup and evaluation

No execution is needed to review. Optional verification, from `project/`, requires JDK 21 and downloads on first use:

```sh
./mvnw test
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The starter has three passing smoke tests; green tests are evidence to assess, not acceptance proof. See [setup details](../project/README.md).

Scoring: correctness/coverage **35**, causal reasoning/tradeoffs **25**, tests/evidence **15**, architecture/reliability **10**, communication/prioritization **15**. Impact and precision outweigh issue count; false positives reduce the relevant dimension. Ask for a hint or assessment when ready. The timebox does not schedule a timer.
