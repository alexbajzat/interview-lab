---
name: generate-exercise
description: Generate or revise an interview practice exercise in this repository, including its brief, independent starter project, and author validation. Use when the user asks for new practice material.
---

# Generate an exercise

Read root `AGENTS.md` and `docs/exercise-contract.md`. Infer kind, level, language, topic, and timebox from the request and previous practice; ask only when the missing choice materially changes the assignment. When unspecified, choose a manageable mid-level 45-minute exercise and explain your choice. Design-only exercises default to `agnostic`.

1. Inspect existing exercise metadata and relevant briefs to avoid repeating the same exercise accidentally. Preserve the user's explicit requests for repetition or a new variation.
2. Choose a short, descriptive action/topic slug (for example, `debug-job-queue`) and title. Run `python3 scripts/new_exercise.py <slug> --title <title> --kind <kind> --language <language> --level <level> --minutes <minutes>` from the repository root. The scaffolder adds the next zero-padded ordering prefix automatically; do not put the number in the slug or renumber existing exercises. This reserves a new draft folder without overwriting existing work.
3. Fill `BRIEF/SUMMARY.md` with a two- or three-sentence scope description followed by concise requirements and instructions. Follow the brevity guidance in `docs/exercise-contract.md`; keep essential scope explicit and avoid repetition. Publish measurable acceptance criteria and rubric weights from `docs/rubrics.md`. Update `exercise.json` topics and exercise `AGENTS.md` with runtime/commands and scope, without spoilers.
4. Build a realistic, small, independent `project/`. For feature tasks, make the existing baseline pass without implementing the requested feature. For debugging, establish a reproducible symptom. For code review, make the reviewed code/diff explicit. For system design, use the `excalidraw-design` skill and leave the candidate's solution blank; generate only the diagram context the brief calls for.
5. Validate the candidate starting experience using the documented commands. Check that the task is solvable in a temporary copy or instructor-only reference patch; do not apply the solution to the starter. For a design task, sanity-check workload and constraint consistency. Record checks and results in `.instructor/<id>/AUTHOR_NOTES.md`, with answer notes and optional progressive hints. Public setup commands must not depend on these ignored files.
6. Replace every authoring `TODO` in the brief, project README, and exercise instructions. Keep the candidate's submission template unfilled. Set metadata to `ready` only after the actual starter has been checked. Run `python3 scripts/validate_repository.py --require-ready exercises/<id>` and resolve errors.

Finish by linking the brief, stating the language, level, timebox, and setup/verification status. Do not reveal intentional defects, the reference solution, or the grading answer key. If dependencies or runtime are unavailable, leave the exercise `draft` and state the exact limitation rather than claiming readiness.
