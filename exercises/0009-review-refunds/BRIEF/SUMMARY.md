# Dispatch pending card refunds

The payments team wants to send approved partial refunds from a background worker. Review the proposed dispatcher and decide whether it can recover safely from provider failures. Leave a prioritized PR review and a release decision without implementing fixes.

**Senior · Code review · 45 minutes · Java 21 · Spring Boot 3.5.3 · Spring Data JPA · Hibernate 6.6**

## What to review

[Review the proposed change on GitHub (PR #13 · Files changed)](https://github.com/alexbajzat/interview-lab/pull/13/files)

Compare `feature/0009-refunds` against `exercise/0009-review-refunds`. From any Interview Lab checkout run

```sh
git diff exercise/0009-review-refunds...feature/0009-refunds
```

Production uses MySQL 8.4 InnoDB at READ COMMITTED, standard Spring proxy transactions and UTC database sessions. Assume the baseline works as documented.

## Acceptance criteria

- One committed request is one refund. Two requests for the same charge and amount are legitimate. Validation of the available balance happens upstream. Only the dispatcher updates pending rows.
- Two replicas call `dispatch()` every minute. Runs can overlap. Each run selects at most 50 pending rows in ID order, waits for its work and reports the number of new local successes. Backlogs are finite. A failed item must not roll back successful siblings.
- The gateway accepts one refund per key and returns the original receipt on replay for the entire retry window. A timeout may happen before or after acceptance. A definitive decline is terminal. A crash may happen between any two steps. The next run must be able to recover ambiguous work without issuing a second refund.
- Persist the receipt and SENT together. Store DECLINED only for a definitive decline. Surface unexpected infrastructure errors to the scheduler. No permanent loss of work after restart.
- Limit provider calls to four in flight per replica across runs. The pool has eight database connections per replica. Hold none during network I/O. Use the existing pending table. The scheduler, real provider transport and customer notifications are out of scope.

## Your review

Spend 5 minutes reading, 22 tracing the diff, 13 drafting comments and 5 defending your decision aloud. Group related symptoms. For each finding give severity, file and line, a concrete trigger, impact and a practical fix. Distinguish observed results from predictions.

Recommend approval or changes. Identify the highest risk, two focused regression checks and one tradeoff. Use inline comments or [SUBMISSION.md](../SUBMISSION.md) on an attempt branch. Static review is sufficient.

**Interviewer follow-up** — What would you tell support when the provider shows a credit but the local dashboard still says pending?

## Optional verification

In either checkout run `./mvnw -q test` from [project](../project/). The wrapper installs dependencies on first use. Both suites should pass. The baseline covers request intake. The proposal adds a successful dispatch. See the [run guide](../project/README.md) for limitations.

[Scoring](../../../docs/rubrics.md) weights correctness 35%, reasoning and tradeoffs 25%, test evidence 15%, maintainability and reliability 10%, communication and prioritization 15%.
