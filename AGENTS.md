# Interview Lab

This repository distributes AI skills. Never create PRs here, including for maintenance. Never generate an exercise, attempt, answer key or assessment in this repository or its worktrees. Do not configure GitHub for the user.

## Using the skills

Read the matching entry point when the client has not loaded it automatically. Resolve bundled files relative to that skill's directory. Keep exercise files in the selected standalone Git repository.

| Request | Entry point |
| --- | --- |
| Generate or revise practice material | [generate-exercise](skills/generate-exercise/SKILL.md) |
| Run a mock interview or give a hint | [interview-coach](skills/interview-coach/SKILL.md) |
| Assess a submission or PR comments | [review-exercise](skills/review-exercise/SKILL.md) |
| Draw or inspect an interview diagram | [excalidraw-design](skills/excalidraw-design/SKILL.md) |

Use the user's workspace or the sibling `../interview-exercises/` when starting here. Each exercise has its own `main` starter, optional `feature/review` proposal and separate solution branches. Keep practice local by default. Only publish on request to the user's verified exercise remote. Never merge or enable auto-merge without explicit instructions.

## Maintaining the collection

Edit canonical packages under `skills/`. Project discovery paths under `.agents/skills/` and `.claude/skills/` are relative symlinks. Each skill must work when installed alone. Keep client settings in `agents/openai.yaml` and portable instructions in `SKILL.md`. Avoid required network dependencies and implicit tool permissions.

Run `python3 -B -m unittest discover -s tests -v`. Use temporary directories outside this checkout for exercise tests. Keep intentional defects confined to generated practice projects.
