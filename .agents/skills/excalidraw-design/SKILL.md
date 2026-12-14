---
name: excalidraw-design
description: Create Excalidraw context diagrams or inspect and assess the user's system-design diagrams for interview-lab exercises. Use for system-design drawing and diagram-based feedback.
---

# System design with Excalidraw

Read `docs/excalidraw.md` for the connection and artifact workflow. Read the selected brief before drawing or assessing. Decide whether this is exercise authoring, candidate coaching, or submission assessment; do not draw the answer during practice without a request for a solution.

Follow `docs/git-workflow.md`: blank candidate scenes and provided context belong to the exercise starter; completed architectures, worked reference diagrams, and assessment feedback belong only to a solution branch or ignored instructor material. Never include a solution diagram in a curation PR into `main`.

## Drawing

Discover the live Excalidraw tools. Call its format reference (`read_me` on the configured official server) before the first drawing call. Use stable IDs, legible labels, directional arrows, a compact legend, and grouping for trust or deployment boundaries when relevant. Show important data flow and synchronous/asynchronous behavior. Prefer a small readable diagram over a dense inventory of technologies.

Save an editable scene under `project/design/`. The candidate's file is `architecture.excalidraw`; use `context.excalidraw` for provided context and `reference.excalidraw` only for an explicitly requested worked answer. A create-view response or screenshot alone is not proof that the user's latest edits were saved. Never overwrite the candidate's scene when generating an illustration or suggested alternative.

## Assessment

Read the actual submitted `.excalidraw` JSON or an accessible current scene. Run `python3 scripts/inspect_diagram.py <path>` to summarize active elements, labels, bindings, and embedded-image metadata. Use the original JSON for detail and inspect a rendered image/live view when available. External image contents and visual layout cannot be inferred from label summaries; state these limits or request an exported PNG/SVG if essential.

Trace an important request end to end using observed nodes and connections. Compare the diagram to `DECISIONS.md` and `SUBMISSION.md`. Assess requirement coverage, data ownership, consistency, capacity assumptions, failure handling, operations, and tradeoffs appropriate to the brief. Identify contradictions and ambiguous arrows explicitly. Absence of a label is evidence of missing documentation, not proof that the candidate chose the wrong architecture.

Use the system-design weights in the published brief and `docs/rubrics.md`. Cite labels/IDs in findings. Distinguish observed facts, candidate-stated assumptions, and your inferences. Preserve the original and write assessment through `review-exercise`.
