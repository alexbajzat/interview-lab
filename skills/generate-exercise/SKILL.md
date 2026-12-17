---
name: generate-exercise
description: Create or revise a standalone technical interview exercise for debugging, feature implementation, code review or system design. Use for practice material and simulated changes, including requested GitHub review PRs.
---

# Generate an interview exercise

Treat the installed skill as read-only. Resolve `SKILL_DIR` to the directory containing this file. Read the [exercise contract](references/exercise-contract.md) and [Git workflow](references/git-workflow.md). Each exercise owns a separate Git repository. Never create exercises or PRs in Interview Lab.

1. Infer topic, kind, runtime, level and timebox from the request. Default to mid-level and 45 minutes, and mention defaults used. Use the user's practice workspace. Otherwise reuse the current `interview-exercises` directory or an existing exercise's parent. From the skills checkout use a sibling `../interview-exercises`, and from a plain directory default to `./interview-exercises`. Resolve the absolute path and show it to the user. If the destination is ambiguous or unwritable, ask for a writable parent outside Git.
2. Check sibling metadata and relevant briefs for duplication. Use a short action/topic slug without a number. For revisions, verify the existing exercise repository and preserve attempts instead of scaffolding again.
3. For a new exercise, run the bundled helper with Git and Python 3.10+ from any working directory. Adapt this example, supplying a language for code. System design defaults to `agnostic`.

   ```sh
   python3 -B "$SKILL_DIR/scripts/new_exercise.py" debug-job-queue \
     --workspace "$WORKSPACE" --title "Background job queue" \
     --kind debugging --language Python --level mid --minutes 45
   ```

4. Use the printed absolute path as `EXERCISE`. Fill the brief with a two- or three-sentence scope, measurable requirements, setup, deliverables and published scoring weights. Set metadata topics, complete the exercise instructions and build the actual starter under `project/`. Keep the submission blank. For system design, leave the candidate scene blank and use `excalidraw-design` if available for any separate context diagram.
5. Run the documented checks and verify the intended baseline. Check solvability in a temporary copy or sanity-check design constraints. Save checks, answer notes and optional progressive hints in ignored `.instructor/AUTHOR_NOTES.md`. Remove authoring placeholders. For code review, also build and check the [separate proposal](references/git-workflow.md#code-review) before handing it over.
6. Mark a verified starter `ready`, run `python3 -B "$SKILL_DIR/scripts/validate_exercise.py" --require-ready "$EXERCISE"` and commit the unsolved starter locally. Leave incomplete work in draft and explain gaps. When the client lacks filesystem or shell access, supply the files and commands it can prepare, clearly identifying unperformed steps.
7. For a requested PR, follow the publication checks in the Git workflow. Otherwise stay local. For reviews, lead with the verified **Files changed** link or local diff command. Give the repository path, brief, starter SHA, language, level, timebox, checks and any remaining setup. Preserve the challenge.
