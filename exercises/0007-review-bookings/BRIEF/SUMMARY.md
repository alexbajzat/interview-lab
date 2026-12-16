# Book a service bay online

Shops want to offer open bay times directly to drivers. Review the booking command alongside the existing calendar and decide if a shop can trust a confirmation. Leave a prioritized PR review and a release decision without implementing fixes.

**Senior · Code review · 45 minutes · Java 21 · Spring Boot 3.5.3 · Spring Data JPA · Hibernate 6.6**

## What to review

[Review the proposed change on GitHub (PR #11 · Files changed)](https://github.com/alexbajzat/interview-lab/pull/11/files)

Compare `feature/0007-bookings` against `exercise/0007-review-bookings`. From any Interview Lab checkout run

```sh
git diff exercise/0007-review-bookings...feature/0007-bookings
```

Production uses MySQL 8.4 InnoDB at READ COMMITTED, standard Spring proxy transactions and UTC database sessions. Assume the baseline works as documented.

## Acceptance criteria

- A bay ID is globally unique. A trusted shop zone and a local date and time come from the booking form. Accept whole-minute starts and durations of 15 through 180 minutes inclusive. Reject other values with `IllegalArgumentException`.
- Staff may book overnight. Durations measure elapsed time. Reject times that do not exist or map to two instants in the shop zone. In Chicago, 02:15 on March 8 and 01:15 on November 1 are examples for 2026.
- Confirm only if the entire interval is available. A 09:00–10:00 visit permits a 10:00 start. A conflict throws `BayBusy` with no change. Preserve the board’s existing start-day view.
- Four replicas can book the same empty bay simultaneously. Exactly one overlapping request may commit. Allow independent bays to proceed. No global mutex. This command is the only writer during rollout.
- A hot bay has 100,000 historical visits, all at most three hours. Propose a way to bound the search using the existing index. There is a stable parent bay row in production. No travel buffers, recurring appointments or cancellations.

## Your review

Spend 5 minutes reading, 22 tracing the diff, 13 drafting comments and 5 defending your decision aloud. Group related symptoms. For each finding give severity, file and line, a concrete trigger, impact and a practical fix. Distinguish observed results from predictions.

Recommend approval or changes. Identify the highest risk, two focused regression checks and one tradeoff. Use inline comments or [SUBMISSION.md](../SUBMISSION.md) on an attempt branch. Static review is sufficient.

**Interviewer follow-up** — How would you prove the guarantee on a previously empty calendar with two database connections?

## Optional verification

In either checkout run `./mvnw -q test` from [project](../project/). The wrapper installs dependencies on first use. Both suites should pass. The baseline covers the shop-local board. The proposal adds a confirmed visit. See the [run guide](../project/README.md) for limitations.

[Scoring](../../../docs/rubrics.md) weights correctness 35%, reasoning and tradeoffs 25%, test evidence 15%, maintainability and reliability 10%, communication and prioritization 15%.
