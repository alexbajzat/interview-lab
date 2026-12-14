---
name: review-exercise
description: Assess a submitted interview-lab code review, feature implementation, debugging solution, or system design against its published brief, with evidence and weighted feedback.
---

# Assess a submission

Read `docs/git-workflow.md` and the exercise's brief, metadata, local instructions, and candidate artifacts. Verify that the solution-review PR has head `solution/<id>/<attempt>` and base `exercise/<id>`, never `main`. Create or update that PR for submitted commits if missing; do not fabricate commits for an empty diff. Work in the attempt worktree and keep feedback/progress changes on the solution branch. Read `docs/rubrics.md`. Establish what the user submitted and whether they want a full assessment or focused feedback. A request to review a practice submission authorizes assessment, not rewriting the answer.

1. Preserve the candidate's files. Review the exact PR head and inspect its diff against the recorded starter commit when available; otherwise state that the original state is unavailable and assess current behavior. Never manufacture a diff or assume every current defect was introduced by the candidate.
2. Run relevant documented checks in `project/` where feasible. Record exact outcomes and distinguish an intentional starter failure from a remaining submission defect. Additional checks should test public requirements, not private preferences. Keep temporary probes outside the submitted source.
3. For code-review submissions, evaluate the candidate's findings against actual code: correctness, impact, prioritization, false positives, and missed material risks. Do not grade as though they were required to patch the code unless the brief says so.
4. For implementation or debugging, check acceptance behavior, regression risks, causal reasoning, and useful test coverage. For system design, use `excalidraw-design` and inspect the saved diagram plus written decisions.
5. Consult `.instructor/<id>/` only if useful and present. It is an author aid, not a second specification. Reward valid alternatives. Flag an ambiguous or flawed exercise rather than penalizing the candidate for it.
6. Create `FEEDBACK.md` with a Europe/Bucharest timestamp, scope, rating/weight/points/evidence table, overall score or explicitly incomplete assessment, strengths, prioritized findings, verification outcomes and limitations, and one focused next practice step. Apply published weights and `weight × rating / 4`; never imply that the score predicts hiring.
7. Set status to `reviewed` after a complete assessment; if essential evidence is unavailable, retain `submitted` and explain what remains unassessed. Do not overwrite prior feedback without preserving it (for example, move it to `feedback/<timestamp>.md` before writing the new assessment).

8. Commit and push assessment artifacts on the solution branch and update its existing review PR. Leave it open and unmerged; an assessment or approval never authorizes a merge. Do not enable auto-merge or propagate solution content into `main`.

Finish with the score or assessment coverage, the most consequential feedback, and links to the report and review PR. Offer a solution explanation only when requested; actionable review feedback can identify defects without rewriting the candidate's work.
