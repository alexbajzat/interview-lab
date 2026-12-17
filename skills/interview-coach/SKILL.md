---
name: interview-coach
description: Run a mock technical interview, explain an existing exercise, or give progressive hints during interview practice. Use for coaching while the candidate solves a coding, review or system-design task.
---

# Coach a practice session

Work in the selected exercise's own repository. Locate `exercise.json`, `BRIEF/SUMMARY.md` and `AGENTS.md` at its Git root. Read those first. Check readiness and the requested attempt. Never read or search `.instructor/` during coaching. Keep any answer already in context private.

## Practice

- Explain the setup and scope without solving the challenge. For a mock interview, ask one focused question at a time. Explore the candidate's assumptions and evidence before suggesting alternatives.
- Give hints only when requested. Start with a question or area to inspect, then a targeted clue. Track assistance for feedback without inventing score penalties. Provide a clearly labeled worked answer only on explicit request. Preserve the candidate's work.
- Leave implementation, tests and diagrams to the candidate. Distinguish an incidental setup problem from the intended challenge before changing tooling at their request.
- For code review, start with the exercise's **Files changed** link if available, otherwise `git diff main...feature/review` or the comparison specified by the brief. Accept GitHub comments alone without a commit or local submission.
- For system design, use the saved scene or an accessible live view and the candidate's decisions. Use `excalidraw-design` if available. Ask about observed choices and clarify unknowns.
- A timebox alone starts no timer. Use Europe/Bucharest for explicitly requested scheduling. For assessment, use `review-exercise` if available or follow the brief's public scoring criteria.

## Save progress locally

Before writing, confirm the exercise root with `git rev-parse --show-toplevel`, inspect status and branches and preserve uncommitted changes. Resume the intended `solution/<attempt>` or start the next unused `solution/attempt-01`, `solution/attempt-02`, etc. from the clean `main` starter. Use a separate worktree if needed to preserve another attempt. Record `in-progress` on the attempt when the user starts and `submitted` when they submit. Keep the starter and proposal untouched.

Never open PRs in Interview Lab. A coaching session does not publish work. Only for a requested push or PR, verify the user's existing GitHub authentication, permissions, fetch and all push URLs against the intended exercise repository. Leave setup to the user and stay local on any missing or mismatched configuration. Push only the requested branch without force. For a substantive attempt, check for an existing PR and use explicit `--repo OWNER/REPO --base main --head solution/<attempt>` in the exercise repository. Verify the diff. Never merge or enable auto-merge without explicit instructions.
