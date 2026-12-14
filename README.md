# Interview Lab

A personal repository for AI-generated interview practice. Each exercise is an independent project with its own language, dependencies, brief, and submission. No language is imposed on the repository.

## Start practicing

Open this directory as your project in Codex (or another coding agent), then ask:

> Generate a 45-minute, mid-level debugging exercise in Python about a background job queue. Do not reveal the solution.

Other examples:

- “Generate a senior-level code-review exercise in Go involving concurrency.”
- “Create a 60-minute TypeScript exercise where I add pagination to an existing API.”
- “Give me a system-design interview for a notification service. Let me draw my answer in Excalidraw.”
- “Coach me through exercises/0001-job-queue. Give me one hint at a time.”
- “Review my submission in exercises/0001-job-queue and give me an evidence-based score.”

The agent reads [AGENTS.md](AGENTS.md) and the repository skills. Start each exercise at its **`BRIEF/SUMMARY.md`**. Submit code in `project/`, written answers in `SUBMISSION.md`, and system diagrams in `project/design/`. Feedback is saved in `FEEDBACK.md` after you request assessment.

Exercises have ordered numeric prefixes and descriptive names, such as `0001-debug-job-queue` and `0002-add-api-pagination`. Each brief opens with two or three sentences explaining the scope, followed by concise requirements, setup, and deliverables.

## Worktrees and review PRs

Each exercise is authored in its own worktree on `exercise/<id>`. Its curation PR targets `main`, which contains accepted, unsolved exercises and shared repository tooling.

Practice in a separate worktree on `solution/<id>/<attempt>`. Solution-review PRs target the exercise branch, so answers, completed diagrams, progress, and feedback stay off `main`. Agents open PRs but **never merge any branch or enable auto-merge unless you explicitly instruct them to**. Only exercises worth retaining should be recommended for inclusion.

For a code-review exercise, open **Files changed** on the feature PR linked from the brief. Its base branch already contains the project. The separate curation PR adds that baseline to the collection. You can submit your findings as inline comments and a summary on the feature PR, then ask the assessment agent to rate them. It fetches the PR conversation, review summaries, inline comments, and replies, verifies your findings, and applies the existing rubric with links to the evidence. See [GitHub assessment](docs/github-assessment.md).

See [the Git workflow](docs/git-workflow.md) for branch naming, curation criteria, and review steps. These are agent instructions, not installed GitHub branch-protection rules.

## Repository layout

```text
.agents/skills/             Generation, coaching, assessment, Excalidraw
.codex/config.toml          Project-scoped Excalidraw MCP connection
docs/                      Exercise contract, scoring, diagram workflow
templates/                 Brief and submission templates
scripts/                   Standard-library-only scaffolding and validation
exercises/
  0001-example/             Created when you request an exercise
    AGENTS.md              Exercise-specific instructions, no answers
    exercise.json          Type, language, level, timebox, status
    BRIEF/SUMMARY.md        Scenario, requirements, setup, deliverables
    project/               Independent codebase or design workspace
    SUBMISSION.md          Your reasoning, notes, and tradeoffs
    FEEDBACK.md            Created on the solution branch during assessment
.instructor/               Local, ignored answer keys and author checks
```

No exercises are generated yet. The prompts above start the first one; the scripts create scaffolds, while the AI creates the actual project and exercise content.

## Repository tools

Requires Python 3.10+ for the repository scripts. Individual exercises declare their own runtime and setup requirements.

First create the exercise branch and worktree described in [the Git workflow](docs/git-workflow.md). Run the following inside that worktree; the scaffolder creates folders but does not manage Git branches or PRs.

```sh
python3 scripts/new_exercise.py job-queue --title "Background job queue" \
  --kind debugging --language Python --level mid --minutes 45
python3 scripts/validate_repository.py
```

The scaffold is marked `draft` and deliberately contains `TODO` markers. The generator fills it, builds the project, validates its behavior, and changes the status to `ready`. To reject drafts when checking a completed exercise:

```sh
python3 scripts/validate_repository.py --require-ready exercises/0001-job-queue
```

The validator checks structure and metadata, not correctness of the exercise. Run the exercise's documented commands as well. There is no shared application toolchain: run commands from the relevant exercise's `project/` directory.

Run the repository helper tests with `python3 -m unittest discover -s tests -v`. They use temporary directories and do not create practice exercises in your repository.

## Agent and diagram setup

Codex skills live in `.agents/skills/`. If your client does not discover them, ask it to read the matching `SKILL.md` listed in `AGENTS.md`.

The repository includes an Excalidraw MCP configuration. Open/trust this project and start a fresh agent session so the client can load it. Use `/mcp` in Codex to check whether `excalidraw` is connected. A configuration file does not itself activate tools in an already running conversation. See [the Excalidraw guide](docs/excalidraw.md) for drawing, file import, and assessment.

Answer keys in `.instructor/` are excluded from Git to reduce accidental spoilers. This is a workflow convention, not a security boundary or a backup. A clone will not include them; assessment can still use the public brief, submission, and observed behavior. Commit the starter state before beginning an attempt and record its SHA in the review PR for a reliable before/after diff.
