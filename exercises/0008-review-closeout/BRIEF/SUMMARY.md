# Reconcile the daily shop closeout

A manager compares deposit totals with register receipts before closing the shop. Review the new per-method closeout and decide whether the figures can be used to sign off the day. Leave a prioritized PR review and a release decision without implementing fixes.

**Senior · Code review · 45 minutes · Java 21 · Spring Boot 3.5.3 · Spring Data JPA · Hibernate 6.6**

## What to review

[Review the proposed change on GitHub (PR #12 · Files changed)](https://github.com/alexbajzat/interview-lab/pull/12/files)

Compare `feature/0008-closeout` against `exercise/0008-review-closeout`. From any Interview Lab checkout run

```sh
git diff exercise/0008-review-closeout...feature/0008-closeout
```

Production uses MySQL 8.4 InnoDB at READ COMMITTED, standard Spring proxy transactions and UTC database sessions. Assume the baseline works as documented.

## Acceptance criteria

- Report one shop for one UTC calendar day, from midnight inclusive to the next midnight exclusive. Include settled tenders only. Sales are positive, refunds negative. Stored amounts are signed USD cents. See [production DDL](../project/schema.sql).
- Return one row per payment method with activity, sorted by method. Show net cents, tender count and distinct invoices touched for each method. An unapplied deposit counts even with zero invoices. Several tenders may pay one invoice. One tender may cover multiple invoices. All allocations belong to their tender’s shop.
- For CARD, a 6,000-cent payment split between invoices A and B, a 1,000-cent deposit and a −500-cent refund on A yield 6,500 cents, three tenders and two invoices.
- The headline net and method rows must represent one committed snapshot even during concurrent settlement. An empty day returns zero and no rows.
- Across 80 million tenders the largest shop has two million, about 2,000 per day. Each has 0–10 allocations. Avoid scanning a shop’s history or loading individual entities. Give a MySQL plan check and justify any added index. Currency conversion, payout timing and schema migrations are excluded.

## Your review

Spend 5 minutes reading, 22 tracing the diff, 13 drafting comments and 5 defending your decision aloud. Group related symptoms. For each finding give severity, file and line, a concrete trigger, impact and a practical fix. Distinguish observed results from predictions.

Recommend approval or changes. Identify the highest risk, two focused regression checks and one tradeoff. Use inline comments or [SUBMISSION.md](../SUBMISSION.md) on an attempt branch. Static review is sufficient.

**Interviewer follow-up** — If a dashboard refresh disagrees with a printed total, how would you distinguish a timing effect from a query error?

## Optional verification

In either checkout run `./mvnw -q test` from [project](../project/). The wrapper installs dependencies on first use. Both suites should pass. The baseline covers individual receipts. The proposal adds one allocated payment. See the [run guide](../project/README.md) for limitations.

[Scoring](../../../docs/rubrics.md) weights correctness 35%, reasoning and tradeoffs 25%, test evidence 15%, maintainability and reliability 10%, communication and prioritization 15%.
