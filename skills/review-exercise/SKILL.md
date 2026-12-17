---
name: review-exercise
description: Assess a technical interview submission against its published rubric, including local implementations, written findings, GitHub review comments and system designs. Use for scoring and evidence-based practice feedback.
---

# Assess an interview submission

Locate the selected exercise's own repository. Read its `AGENTS.md`, `exercise.json`, `BRIEF/SUMMARY.md`, the [rubric](references/rubrics.md) and relevant candidate artifacts. Establish the attempt, scope and submission sources. Keep local assessment independent of GitHub. Preserve all candidate files and tests.

1. For a local submission, include uncommitted changes and relevant new files. Compare to the starter SHA or verified `main` baseline. If unavailable, explain the limitation and avoid attributing pre-existing defects to the candidate.
2. For PR evidence, follow [GitHub assessment](references/github-assessment.md) before scoring. Verify the exercise repository, candidate identity, base, head and reviewed revision. A code review compares the proposed feature with the pre-change baseline. A solution PR compares the attempt with the starter. Accept comments alone. If essential evidence is inaccessible, mark affected dimensions unassessed.
3. Run relevant documented checks in `project/` when feasible. Keep probes outside the submission. Distinguish expected starter failures from remaining defects. For code reviews verify findings at the reviewed revision, consolidate duplicates, consider replies and cite comment permalinks. For design, inspect the saved scene and decisions, using `excalidraw-design` if available. Explain inspection limits.
4. Consult local `.instructor/` only as an optional assessment aid. Reward valid alternatives. Apply only published requirements. Flag flawed or ambiguous tasks without penalizing the candidate.
5. Before saving, verify the Git root, branch and working state. Use the existing `solution/<attempt>` branch or create the next unused `solution/attempt-01`, `solution/attempt-02`, etc. from the clean starter for comments-only feedback. Use a separate worktree when needed to preserve other changes. Keep `main` and the proposal unchanged. If writes are unavailable, deliver the report in chat.
6. Preserve prior reports under unique `feedback/<timestamp>.md` paths. Write `FEEDBACK.md` with Europe/Bucharest timestamp, scope, revision, checks and limitations, a dimension/rating/weight/points/evidence table, total or incomplete coverage, strengths, prioritized findings and one next practice step. Include source coverage and links for PR evidence. Set status to `reviewed` after a complete assessment or `submitted` for incomplete evidence.
7. Give the score or coverage, most consequential finding and report path. Supply a worked solution only when requested.

Assessment alone never posts comments, pushes or opens a PR. For an explicitly requested publication, follow the [exercise repository checks](references/github-assessment.md#publishing-feedback). Never open PRs in Interview Lab or merge without explicit merge instructions.
