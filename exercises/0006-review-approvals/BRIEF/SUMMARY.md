# Approve a repair estimate from a signed link

A customer opens a signed estimate after an advisor has discussed the price. Review whether the new approval path can authorize work at the agreed price while the desk still handles edits. Leave a prioritized PR review and a release decision without implementing fixes.

**Senior · Code review · 45 minutes · Java 21 · Spring Boot 3.5.3 · Spring Data JPA · Hibernate 6.6**

## What to review

[Review the proposed change on GitHub (PR #10 · Files changed)](https://github.com/alexbajzat/interview-lab/pull/10/files)

Compare `feature/0006-approvals` against `exercise/0006-review-approvals`. From any Interview Lab checkout run

```sh
git diff exercise/0006-review-approvals...feature/0006-approvals
```

Production uses MySQL 8.4 InnoDB at READ COMMITTED, standard Spring proxy transactions and UTC database sessions. Assume the baseline works as documented.

## Acceptance criteria

- Each trusted link carries a globally unique estimate ID, the published revision and a USD amount. Signing, identity and expiry checks happen upstream. The same price can appear on multiple revisions. Amounts have at most two fractional digits and may omit trailing zeros.
- Only a pending estimate with that exact revision and monetary value can be approved. A missing estimate raises `NoSuchElementException`. A stale, mismatched or already used link raises `ApprovalConflict` without changing the row.
- A success advances the revision once. Return a receipt with the committed revision, price and approval flag. For example, approving revision 4 at $90.00 with a $90 link returns revision 5, approved.
- Two advisors or customers can act on the same estimate from different replicas. Two writes based on one revision must never both succeed. An edit that loses may surface an optimistic locking failure. The approval path must report a conflict if it loses.
- Use the existing single-row model and primary key. Allow at most three SQL statements per successful approval. No history table or external calls.

## Your review

Spend 5 minutes reading, 22 tracing the diff, 13 drafting comments and 5 defending your decision aloud. Group related symptoms. For each finding give severity, file and line, a concrete trigger, impact and a practical fix. Distinguish observed results from predictions.

Recommend approval or changes. Identify the highest risk, two focused regression checks and one tradeoff. Use inline comments or [SUBMISSION.md](../SUBMISSION.md) on an attempt branch. Static review is sufficient.

**Interviewer follow-up** — The team wants to drop one database round trip. Which guarantee would you demonstrate before agreeing?

## Optional verification

In either checkout run `./mvnw -q test` from [project](../project/). The wrapper installs dependencies on first use. Both suites should pass. The baseline covers desk edits. The proposal tests a matching link. See the [run guide](../project/README.md) for limitations.

[Scoring](../../../docs/rubrics.md) weights correctness 35%, reasoning and tradeoffs 25%, test evidence 15%, maintainability and reliability 10%, communication and prioritization 15%.
