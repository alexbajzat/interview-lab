# Interview Lab

Four portable [Agent Skills](https://agentskills.io/specification) for technical interview practice. Each exercise gets an independent local Git repository. The skills work without GitHub. Interview Lab holds the skills and their tests and never receives pull requests.

| Skill | Example request |
| --- | --- |
| [generate-exercise](skills/generate-exercise/SKILL.md) | Create a 45-minute Python debugging exercise about a job queue. |
| [interview-coach](skills/interview-coach/SKILL.md) | Run this as a mock interview. Give hints only when I ask. |
| [review-exercise](skills/review-exercise/SKILL.md) | Assess my submission against the brief and show evidence for each score. |
| [excalidraw-design](skills/excalidraw-design/SKILL.md) | Trace a request through my saved architecture diagram and flag unclear connections. |

## Install

Each directory under `skills/` is a complete package. Install just the ones you want. From a local checkout, the [Skills CLI](https://github.com/vercel-labs/skills) can install them for use across projects.

```sh
npx skills add . -g
```

For manual installation, copy or symlink each selected directory into the client's personal skills directory. The following example links all four for [Codex](https://developers.openai.com/codex/skills/). Use `$HOME/.claude/skills` for [Claude Code](https://code.claude.com/docs/en/skills).

```sh
destination="$HOME/.agents/skills"
mkdir -p "$destination"
for skill in "$PWD"/skills/*; do
  target="$destination/${skill##*/}"
  if [ ! -e "$target" ] && [ ! -L "$target" ]; then
    ln -s "$skill" "$target"
  fi
done
```

The checkout also exposes project skills through `.agents/skills/` and `.claude/skills/`. Install personally to use them from separate exercise repositories. Each skill includes discovery metadata and a Codex prompt. Clients without automatic discovery can read the relevant `SKILL.md` and follow its relative links. Give a chat-only model the relevant skill files and candidate artifacts, excluding instructor notes during practice. File changes and command execution require a client with those capabilities.

## Start practicing

Open a writable practice directory outside any Git repository. Ask the client to create an exercise there. For example, in Codex use `$generate-exercise` or in Claude Code use `/generate-exercise` followed by your request. The generator needs Python 3.10+ and Git 2.28+. Individual exercises declare their own tools.

```text
interview-lab/                      Skills checkout
interview-exercises/                Plain parent directory
  0001-debug-job-queue/             Git repository
    BRIEF/SUMMARY.md                Start here
    AGENTS.md                       Exercise instructions
    exercise.json                   Metadata and progress
    project/                        Code or design workspace
    SUBMISSION.md                   Written answers
    FEEDBACK.md                     Created on assessment
    .instructor/                    Ignored local notes
  0002-review-orders/               Another Git repository
```

Open the exercise root and start with `BRIEF/SUMMARY.md`. Keep `main` as the unsolved starter. The coach uses a separate `solution/attempt-01` branch for practice. For a code review run `git diff main...feature/review` in the exercise repository. Record findings locally or submit comments on a requested GitHub PR. The reviewer accepts either and preserves previous feedback.

For system design, save your editable scene in `project/design/architecture.excalidraw`. [Excalidraw instructions](skills/excalidraw-design/references/excalidraw.md) cover local files and optional live drawing. The checkout's `.codex/config.toml` applies only here. Installing a skill leaves client settings unchanged.

## Optional GitHub reviews

You own GitHub setup for **each exercise**. Provision a separate repository, configure its remote and authenticate `gh` with sufficient access. Ask for publication when you want it. The agent checks the destination before pushing and uses that exercise's `main` as the base for a proposal or solution PR. Missing or mismatched configuration leaves the work local. No automatic publishing or merging occurs.

See the [Git workflow](skills/generate-exercise/references/git-workflow.md) and [PR assessment procedure](skills/review-exercise/references/github-assessment.md). Ignored instructor notes are local conveniences and are absent from clones.

## Run the helpers directly

From this checkout, create an empty draft and check its structure with the bundled scripts.

```sh
tools="$PWD/skills/generate-exercise/scripts"
python3 -B "$tools/new_exercise.py" debug-job-queue \
  --workspace ../interview-exercises --title "Background job queue" \
  --kind debugging --language Python --level mid --minutes 45
```

Use the printed path in `python3 -B "$tools/validate_exercise.py" /path/to/exercise`. Add `--require-ready` after filling the draft, running the exercise's documented checks and updating its status. The validator checks structure and metadata only.

Run the collection's tests with `python3 -B -m unittest discover -s tests -v`.
