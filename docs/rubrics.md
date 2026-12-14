# Assessment rubrics

Publish the applicable dimensions and weights in the brief before practice. These are defaults; adjust during generation to match the exercise and record the change publicly. Do not change criteria retroactively during assessment.

| Dimension | Code review | Feature | Debugging | System design |
| --- | ---: | ---: | ---: | ---: |
| Correctness / requirement coverage | 35 | 35 | 30 | 20 |
| Reasoning / diagnosis / tradeoffs | 25 | 15 | 30 | 25 |
| Tests / evidence / quantitative analysis | 15 | 25 | 25 | 15 |
| Maintainability / architecture / reliability | 10 | 15 | 5 | 25 |
| Communication / prioritization | 15 | 10 | 10 | 15 |

Rate each dimension from 0 to 4, using half-points only when evidence lies between anchors:

- **0:** absent or contradicts a core requirement.
- **1:** partial attempt with major gaps; needs substantial guidance.
- **2:** handles common cases but misses significant edge cases or justification.
- **3:** sound solution meeting the brief, with appropriate evidence and explained tradeoffs.
- **4:** thorough within scope; anticipates relevant failures and supports decisions clearly.

Compute points as `weight × rating / 4`, then sum to a score out of 100. Show the table and evidence. This is a practice score, not a prediction of any company's hiring decision. If artifacts are missing or unreadable, mark relevant dimensions **not assessed** and report assessed weight/coverage; do not invent a complete score. Distinguish missing candidate work from a tool limitation.

## GitHub evidence

For PR submissions, follow [GitHub assessment](github-assessment.md) before assigning ratings. Use the candidate's discussion comments, submitted review summaries, inline findings, and replies as evidence, and cite their permalinks. Comments-only code reviews are valid submissions. Keep the existing weights and 0–4 scale; do not score by comment volume, GitHub approval state, or whether threads are resolved. Missing access is an assessment limitation, not evidence of poor performance.

## Type-specific evidence

- **Code review:** correctness and impact of findings, useful severity, precise locations/reproductions, low false-positive rate, and actionable fixes. Do not reward volume or style-only nitpicks. Judge missed issues by effect, not count.
- **Feature:** acceptance behavior, existing behavior preserved, useful tests and boundary handling, fit with the project's conventions, and justified scope.
- **Debugging:** demonstrated reproduction, causal explanation, targeted fix, regression evidence, and consideration of related failure modes. A coincidentally passing test is weaker evidence than an explained mechanism.
- **System design:** functional coverage and clarified assumptions; plausible capacity estimates with units; API and data model; consistency and partition choices; bottlenecks; retries, idempotency, backpressure, durability, and observability when relevant. Judge the tradeoffs against the workload and level. Do not require distributed machinery a small workload does not need, or reward drawing polish over engineering.

Findings should identify evidence, consequence, and a concrete improvement. Use `critical`, `major`, `minor`, or `suggestion` relative to the brief. Separate an actual violation from an optional alternative. Cite file locations, diagram element labels/IDs, or specific statements in the submission.
