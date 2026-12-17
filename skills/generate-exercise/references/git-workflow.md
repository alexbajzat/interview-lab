# Git workflow for one exercise

Use Git from the exercise root. Confirm `git rev-parse --show-toplevel` resolves there and check status and existing branches before writing. The scaffold runs `git init -b main` in a new directory. It creates no commits, worktrees, remotes or PRs. Never open a PR in the skills repository, including for maintenance.

| Branch in the exercise repository | Contents |
| --- | --- |
| `main` | Ready, unsolved starter and blank submission |
| `feature/review` | Proposed change for a code-review exercise |
| `solution/attempt-01`, `solution/attempt-02`, … | Candidate work, progress, submitted answers and feedback for each attempt |

Inspect the staged files for spoilers, secrets, generated output and unrelated work. Keep instructor files ignored. Save the starter SHA before practice. Preserve existing work and the original base for active attempts. For a revision, inspect dependent branches before changing the starter. Avoid rewriting published history. Use a separate worktree when it helps preserve ongoing work.

## Code review

1. Build and verify the working pre-change project. Include the requirements, both sets of setup instructions and `git diff main...feature/review` in the brief. If publishing, a link to the exercise repository's PR search filtered to this head and base can go in the brief before the PR exists.
2. Commit the baseline locally. Create `feature/review` from that commit. Implement a realistic developer change with relevant tests, configuration and migrations. Keep intentional issues in the proposal. Leave scaffolding, assessment and solutions out of the diff.
3. Run the proposal checks and inspect the complete three-dot diff. Verify it contains only the intended change. Return to `main`, finish validation and commit any readiness metadata there. The proposal and starter must share the pre-change project. Record both SHAs. A local review can proceed without GitHub.
4. If the user requested a GitHub review, publish the starter and proposal under the rules below. Open one feature PR with explicit base `main` and head `feature/review`. Describe the change, requirements and actual test outcomes without hints. Compare **Files changed** with the local diff and give the candidate its direct link. If blocked, report the PR as pending and provide the local diff. Never fabricate a link.

## Optional publishing

Only publish when the user requests it. The user provisions the exercise's GitHub repository, remote, authentication and permissions. Do not create a remote repository, add or retarget remotes, log in, change account settings or request credentials.

- Verify the exercise root, local head, intended owner/repository and branch. Inspect the configured fetch and **all** push destinations (`git remote get-url --all origin` and `git remote get-url --push --all origin` for an origin named `origin`). Reject mismatches, ambiguous destinations and any skills repository, including `alexbajzat/interview-lab`. Never fall back to the current client's default repository.
- Check `gh auth status`, `gh repo view OWNER/REPO --json nameWithOwner,viewerPermission` and remote refs. Confirm the authenticated account can perform the requested operation. Stop publication on missing configuration, access errors, unrelated history or conflicting refs. Explain what the user needs to configure while preserving local work.
- Push only the requested, verified branch refs to the named remote without force. Include the clean starter as the PR base when needed. Use explicit `--repo OWNER/REPO`, `--base main` and `--head BRANCH` with `gh pr list` and `gh pr create`. Reuse a matching open PR. For an attempt, use its solution branch and a substantive diff. Verify repository, base, head and full diff afterward.
- Never merge, enable auto-merge, queue a merge or delete branches or worktrees without explicit instructions for that action. A candidate's recommendation is part of the exercise.
