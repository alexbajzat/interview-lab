# Exercise contract

The exercise directory is the Git root. Keep the starter unsolved on `main` and practice on a solution branch. See the [Git workflow](git-workflow.md).

## Required files

- `exercise.json`: metadata described below.
- `AGENTS.md`: exercise-specific scope, working directory, commands, and practice boundaries. Do not disclose intentional defects or solutions.
- `BRIEF/SUMMARY.md`: complete candidate-facing exercise information, from the bundled template.
- `project/`: actual runnable starter for code exercises; a design workspace for system-design exercises.
- `SUBMISSION.md`: candidate's reasoning and evidence, initially an unfilled submission template.

System-design projects also contain `project/design/architecture.excalidraw` (initially blank unless a partial design is part of the task) and `project/design/DECISIONS.md` for assumptions, estimates, and tradeoffs. There is no need to invent runnable code for a design-only exercise; set language to `agnostic` unless code is actually part of the assignment.

## Metadata

```json
{
  "schema_version": 1,
  "id": "0001-job-queue",
  "title": "Background job queue",
  "kind": "debugging",
  "language": "Python",
  "level": "mid",
  "timebox_minutes": 45,
  "status": "draft",
  "topics": ["queues", "retries"],
  "created_at": "2026-12-14T12:00:00+02:00"
}
```

Kinds: `code-review`, `feature`, `debugging`, `system-design`.
Levels: `junior`, `mid`, `senior`, `staff`.
Statuses: `draft`, `ready`, `in-progress`, `submitted`, `reviewed`.
Use a unique increasing numeric prefix padded to at least four digits (`0001-`, `0002-`, etc.) to show practice order. Add a short action/topic slug that communicates the exercise scope, such as `0001-debug-job-queue` or `0002-add-api-pagination`. The scaffolder chooses the next number. Keep existing numbers stable; do not renumber or rename started exercises. The timestamp is an actual creation time in Europe/Bucharest, not the sample above.

`draft` means incomplete authoring. `ready` means the starter and instructions have been checked. The starter retains `ready` on `main`. The following practice statuses apply only to attempt branches. `in-progress` starts when the user begins; `submitted` requires a submission or review request; `reviewed` requires feedback. Do not infer completion from elapsed time.

## Brief and starter quality

Start the brief with a succinct two- or three-sentence description covering the context, candidate task, and main scope boundary or deliverable. Use a short, descriptive title. Aim for roughly 250–400 words for the brief, excluding command blocks and metadata; this is a readability target, not a reason to omit necessary requirements. Avoid long fictional backstories and repeated descriptions.

Include the type, level, language/runtime, estimated duration, learning focus, task, constraints, acceptance criteria, essential setup commands, expected baseline results, deliverables, scoring dimensions, and what is out of scope. Combine related information into compact bullets. Link longer setup details from `project/README.md` and supporting specifications when needed, keeping the core assignment understandable from the brief alone. Timeboxes guide practice; they do not start a timer or create a reminder.

| Kind | Starter and expected candidate output |
| --- | --- |
| `code-review` | A working baseline and a [feature branch](git-workflow.md#code-review) with a realistic, focused diff. Give the local comparison command, distinguish setup for each branch and accept prioritized written or inline findings with consequences and proposed fixes. Implementation is optional unless requested. |
| `feature` | A working baseline with passing existing tests. Specify the new behavior and examples. Candidate implements the feature with regression tests. Do not preimplement it. |
| `debugging` | A reproducible symptom and enough context to investigate it. Separate passing baseline checks from a documented failing reproduction where appropriate. Candidate diagnoses, fixes, and adds a regression test. Avoid giving away the root cause in filenames or comments. |
| `system-design` | A scenario, workload, functional requirements, reliability/latency constraints, and explicit tradeoffs to explore. Candidate delivers a diagram, assumptions, estimates, data/API model, failure analysis, and decisions. Leave architectural choices open. |

Code starters should resemble interview-sized projects, with meaningful behavior and fixtures rather than empty functions everywhere. Keep accidental setup failures separate from deliberate exercise behavior. Demonstrate that the assignment is solvable using a temporary copy or instructor-only reference patch; leave the candidate starter unchanged.

Pin third-party dependencies and include the ecosystem lockfile where applicable. Prefer small local fixtures and avoid requiring credentials or paid services.

## Published scoring

Publish the applicable dimensions and weights in the brief before practice. These are defaults; adjust during generation to match the exercise and record the change publicly. Do not change criteria retroactively during assessment.

| Dimension | Code review | Feature | Debugging | System design |
| --- | ---: | ---: | ---: | ---: |
| Correctness / requirement coverage | 35 | 35 | 30 | 20 |
| Reasoning / diagnosis / tradeoffs | 25 | 15 | 30 | 25 |
| Tests / evidence / quantitative analysis | 15 | 25 | 25 | 15 |
| Maintainability / architecture / reliability | 10 | 15 | 5 | 25 |
| Communication / prioritization | 15 | 10 | 10 | 15 |

Include the applicable weights in the brief. Each dimension earns its weight times the rating from 0 to 4 divided by 4, for up to 100 points.

## Authoring record and feedback

Store optional answer keys and author validation in `.instructor/`. Record expected findings, accepted alternatives, reference checks, and hint progression there. These files are local only and are not required to assess an exercise.

On assessment, write `FEEDBACK.md` on the solution branch only, containing the overall score, per-dimension evidence, strengths, prioritized gaps, checks actually run and their outcomes, limitations, and a focused next practice step. Do not invent runtime results or treat an answer key as the sole valid solution.
