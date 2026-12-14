# Interview Lab agent instructions

## Purpose and modes

This repository is for the user's interview practice. Each exercise is self-contained under `exercises/<four-or-more-digit-id>-<slug>/`. Every exercise must have `BRIEF/SUMMARY.md`. Choose a language and runtime per exercise; use the user's choice when provided.

Prefix exercise folders with an increasing, zero-padded number (`0001-`, `0002-`, etc.) so practice order is visible. Follow it with a short, descriptive action/topic slug, such as `0001-debug-job-queue` or `0002-add-api-pagination`. Keep existing numbers stable. Start each brief with a concise two- or three-sentence scope description: the context, what the candidate must do, and the main boundary or deliverable. Keep the rest focused and avoid repeating the same information across sections.

Select the mode from the user's request:

| Request | Read |
| --- | --- |
| Generate or revise an exercise | `.agents/skills/generate-exercise/SKILL.md` |
| Run a mock interview, explain the brief, or offer hints | `.agents/skills/interview-coach/SKILL.md` |
| Assess a completed code or written submission | `.agents/skills/review-exercise/SKILL.md` |
| Draw or assess a system design | `.agents/skills/excalidraw-design/SKILL.md` (plus generation or assessment as appropriate) |

Read `docs/exercise-contract.md` before creating an exercise. Scope subsequent reads and commands to the selected exercise. Do not glob or read `.instructor/` during coaching. If you already know the answer from generation, preserve the same spoiler boundary in your replies.

## Branches, worktrees, and pull requests

Read `docs/git-workflow.md` before generating, practicing, or reviewing an exercise.

- Every exercise has a dedicated `exercise/<id>` starter branch and its own Git worktree. Create new exercises there, never in the main checkout. Check existing worktrees, branches, open PRs, and local untracked exercises before allocating an ID.
- `main` contains curated exercise starters and repository infrastructure. Never commit solutions, completed submissions, answer diagrams, assessment feedback, or practice-progress changes to `main` or to a starter branch intended for it.
- Open an exercise curation PR from `exercise/<id>` into `main`. Recommend inclusion only after checking usefulness, distinctness, scope, reproducibility, and absence of spoilers. Passing tests alone does not establish that an exercise is worth including.
- For a `code-review` exercise, put the runnable pre-change project on `exercise/<id>`. Open a separate feature PR against that branch containing only the simulated change. Verify its Files changed view and give the candidate that link first. See [Code-review exercises](docs/git-workflow.md#code-review-exercises).
- Practice on a separate `solution/<id>/<attempt>` branch and worktree created from `exercise/<id>`. Open solution-review PRs with that exercise branch as the base, never `main`. Keep assessment feedback on the solution branch.
- **Never merge any branch or PR unless the user explicitly instructs you to merge it.** Do not enable auto-merge or a merge queue, bypass PR review with direct pushes to `main`, or treat a request to create, publish, review, approve, or finish work as merge authorization.
- Even after an explicitly authorized solution merge, never propagate solution content into `main`. Keep or reconstruct a clean starter-only branch for curation. Preserve the exercise base branch while solution PRs depend on it; do not delete branches or worktrees automatically.
- Repository maintenance also uses a dedicated branch and PR into `main`. Before publishing, verify the PR base, head, and complete diff; avoid duplicate PRs and never include unrelated user changes.

## Practice boundaries

- Generating an exercise means creating the starter, not completing the candidate's assignment. Do not repair intentional bugs, add the requested feature, or prefill the candidate's design.
- During practice, give hints only when requested, progressively. Do not edit the candidate's solution unless they ask you to implement or fix it. An explicit request for a worked solution overrides the spoiler boundary; label the result as a solution.
- Before rating a PR submission, fetch the GitHub discussion comments, submitted review bodies, inline review comments, and replies across all pages, following `docs/github-assessment.md`. Treat the candidate's PR comments as valid submission evidence, including comments-only code reviews. Attribute findings by author, verify them against the relevant code revision, and use the existing published rubric with comment permalinks in the feedback. Missing access is incomplete evidence, not a zero score.
- When assessing, preserve the candidate's files. Put findings and scoring in `FEEDBACK.md`; do not silently fix the submission or regenerate its tests. Judge alternative valid approaches against the brief, not similarity to a reference answer.
- Intentional defects must be confined to exercise projects. Repository tooling and instructions should be correct.
- Keep assumptions and public acceptance criteria in the brief. No secret requirements in grading. Separate untested claims from observed results.
- Never overwrite another exercise or an existing submission. Check existing metadata and topics before generating to avoid accidental duplicates; explicit repeat practice may create a new variation.
- Record the runtime, exact install/run/test commands, and expected starter behavior. Pin third-party dependency versions and include the ecosystem's lockfile when applicable. Prefer small projects and local fixtures with no paid services or credentials.
- Use `Europe/Bucharest` for dated feedback and practice logs. If asked to create external work-related tasks, reuse the existing `Work` label, infer priority, preserve explicit dates, and avoid duplicates. A due date is not a notification.

## Excalidraw

Read `docs/excalidraw.md`. Use the configured Excalidraw MCP when available; discover its tools and follow its element-format reference. Retain an editable `.excalidraw` artifact in the exercise. Assess the user's saved file or current accessible scene, never an imagined diagram. If tools are unavailable, explain that limitation and use the local-file workflow. Do not claim a live connection or visual inspection that did not occur.
