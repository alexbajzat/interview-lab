# Git workflow

`main` is the curated collection of unsolved exercises plus shared instructions and tooling. Exercise authoring and candidate attempts have separate branches and worktrees. This is agent workflow policy; the scaffolder and validator do not enforce GitHub branch protection.

## Branch and PR destinations

| Work | Branch | Start from | PR base |
| --- | --- | --- | --- |
| New exercise starter | `exercise/<id>` | Current `origin/main` | `main` |
| Simulated change for a code review | `feature/<number>-<topic>` | Pre-change commit on `exercise/<id>` | `exercise/<id>` |
| Candidate attempt or requested worked solution | `solution/<id>/<attempt>` | The exercise starter commit on `exercise/<id>` | `exercise/<id>` |
| Repository instructions or tooling | `docs/<topic>` or `chore/<topic>` | Current `origin/main` | `main` |

For example, `exercise/0001-debug-job-queue` holds the challenge. `solution/0001-debug-job-queue/attempt-01` holds the candidate's changes and its review PR targets `exercise/0001-debug-job-queue`. The solution branch is never the source of a PR into `main`.

Each exercise starter has its own worktree. Each attempt also has a separate worktree so solving cannot accidentally alter the starter checkout. In Codex, use `~/.codex/worktrees/<worktree-name>/interview-lab` (or the host's required worktree root) and attach the checkout to the active chat when supported. Do not commit machine-specific absolute paths.

## Author and propose an exercise

1. Inspect `git status`, existing worktrees, local and remote branches, and open PRs. Preserve uncommitted and untracked work. Fetch current remote refs when available. Resolve exercise numbering across all pending branches and existing local exercises, not just folders visible on `main`. The scaffold script only sees the current checkout; if its proposed number is already reserved elsewhere, correct the new draft's folder, metadata, and brief before publishing. Never renumber an existing exercise or overwrite a branch to resolve a collision.
2. Create `exercise/<id>` from `origin/main` in a dedicated worktree. Reuse an existing matching worktree/branch for continued authoring. Run the scaffolder in that worktree and follow the generation skill. If the exercise already exists on `main`, create its missing starter branch from a clean commit containing that exercise; do not regenerate it.
3. Keep the candidate workspace unsolved. Commit the brief, starter source, public baseline tests, and unfilled submission/design templates. Keep author solutions and reference checks in ignored `.instructor/<id>/` material or a separate solution branch. Do not force-add ignored answer keys. Record the starter commit SHA in the curation PR and solution-review PRs so later feedback has a stable baseline.
4. Validate the documented starting experience and assess curation quality: useful interview skills, meaningful distinction from existing exercises, realistic scope/timebox, clear acceptance criteria, reproducible setup, and no accidental answers or unrelated changes. If unfinished or unsuitable, explain the gap in a draft PR. Recommend acceptance only when the exercise is ready and worth retaining; the user decides whether it belongs on `main`.
5. Push the exercise branch and open a PR into `main`. Check for an existing PR with that head/base first and update it instead of creating duplicates. Describe the learning goal, language, level, timebox, scope, validation, and curation recommendation without exposing solutions. Use a draft PR for unfinished work; a ready PR still must remain unmerged until explicitly instructed.

## Code-review exercises

For `code-review`, create two PRs during authoring. The curation PR adds the baseline to the collection. **The candidate reviews the feature PR.** For example, `feature/0001-order-import` targets `exercise/0001-review-order-import`, which already contains the catalog service.

1. Commit and push a working pre-change project on the starter branch. Include the build, fixtures, existing code and configuration, brief, and blank submission. Verify the baseline independently and record its SHA.
2. Branch from that commit in a separate worktree. Implement the proposed change as a developer would, including any relevant config, migration and test changes. Keep the intentional issues in the proposal. Leave exercise instructions, generated scaffolding, answer keys and candidate feedback out of the feature diff.
3. Check for an existing PR with that head and base. Open or update the feature PR with a realistic developer description, a link to the requirements and an accurate testing summary. Run the proposed code's documented checks. Compare `git diff <baseline-sha>...<feature-sha>` with GitHub's **Files changed** view. Verify reviewers can comment on the actual source lines and that existing files show edits where appropriate. A patch file or a PR adding the whole project cannot substitute for this review.
4. Link the feature PR from the curation PR and make it discoverable from the brief. Record both SHAs in the curation PR. Give the candidate the feature PR's **Files changed** link first. If publication is blocked, report the missing PR and keep the exercise in draft.
5. Keep the starter branch available while the feature PR depends on it. Leave both PRs open for review. A candidate's merge recommendation is part of the exercise and gives no permission to merge.

## Practice and review

1. Create `solution/<id>/attempt-01` (or the next distinct attempt) and its worktree from the clean exercise starter commit. Keep the `exercise/<id>` branch available as the PR base even after the starter is accepted into `main`.
2. Make candidate changes only on the attempt branch. This includes completed `SUBMISSION.md`, solved code, design answers, `FEEDBACK.md`, feedback history, and `in-progress`/`submitted`/`reviewed` metadata. The starter branch stays at its ready, unsolved state.
3. Push substantive attempt commits and open the review PR with `--base exercise/<id>` and `--head solution/<id>/<attempt>`. If no diff exists yet, wait for an actual submission instead of inventing an empty commit. Use a draft PR while practice is ongoing and a ready PR when assessment is requested. Record the starter SHA and the candidate's relevant verification results.
4. Before rating, fetch the PR discussion, submitted review bodies, inline comments, and replies across all pages as described in [GitHub assessment](github-assessment.md). For code reviews, start with the feature PR and include relevant findings left on other linked PRs. Accept comments alone without a duplicate file submission or an artificial commit. Write the resulting feedback on the attempt branch and open its review PR once those real artifacts provide a diff. Assess the exact reviewed revision against its exercise baseline and public brief. Preserve the candidate's implementation; put feedback commits on the attempt branch. Do not modify the starter to make a solution appear correct. Update the existing review PR and attach it to the chat when supported.
5. Leave the review PR open and unmerged after assessment. Completed review, a high score, passing checks, or an approval is not permission to merge. Keep dependent exercise branches and worktrees until their retention is explicitly addressed.

## Merge boundary

Never execute a branch/PR merge, enable auto-merge, or enqueue a merge without an explicit user instruction authorizing that merge. Requests to generate, push, open a PR, review, or finish an exercise do not authorize merging. Use branch pushes and PRs rather than direct commits or pushes to `main`.

Before an authorized merge, verify the named PR's current base, head, full diff, validation, and scope. A PR into `main` may include only suitable unsolved exercises or repository infrastructure. A request to merge a solution-review PR authorizes only its stated exercise base; it does not authorize forwarding that content to `main`. If a solution was explicitly merged into an exercise branch, do not subsequently merge that contaminated branch into `main`: create a clean starter-only curation branch and PR instead.

Do not silently migrate pre-existing untracked exercises, rewrite branch history, or delete worktrees while applying this policy. Make any necessary migration a separate, scoped change that preserves the user's work.
