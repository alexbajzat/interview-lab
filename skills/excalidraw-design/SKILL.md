---
name: excalidraw-design
description: Create Excalidraw context diagrams or inspect and assess the user's system-design diagrams for interview-lab exercises. Use for system-design drawing and diagram-based feedback.
---

# System design with Excalidraw

Read the [diagram workflow](references/excalidraw.md) and the selected exercise's `BRIEF/SUMMARY.md` and `AGENTS.md`. Paths under `project/` belong to the exercise's own Git repository. Keep the installed skill read-only. Work locally and never open PRs in Interview Lab.

Keep the starter on `main` blank except for requested context. Put answers and feedback on `solution/<attempt>` in the exercise repository. Never inspect `.instructor/` during coaching or draw a solution without an explicit request.

## Drawing

Discover the live Excalidraw tools. Call its format reference (`read_me` on the configured official server) before the first drawing call. Use stable IDs, legible labels, directional arrows, a compact legend, and grouping for trust or deployment boundaries when relevant. Show important data flow and synchronous/asynchronous behavior. Prefer a small readable diagram over a dense inventory of technologies.

Save an editable scene under `project/design/`. The candidate's file is `architecture.excalidraw`; use `context.excalidraw` for provided context and `reference.excalidraw` only for an explicitly requested worked answer. A create-view response or screenshot alone is not proof that the user's latest edits were saved. Never overwrite the candidate's scene when generating an illustration or suggested alternative.

## Assessment

Read the actual submitted `.excalidraw` JSON or an accessible current scene. With `SKILL_DIR` set to the directory containing this file, run `python3 "$SKILL_DIR/scripts/inspect_diagram.py" <path>` to summarize active elements, labels, bindings, and embedded-image metadata. Use the original JSON for detail and inspect a rendered image/live view when available. External image contents and visual layout cannot be inferred from label summaries; state these limits or request an exported PNG/SVG if essential.

Trace an important request end to end using observed nodes and connections. Compare the diagram to `DECISIONS.md` and `SUBMISSION.md`. Assess requirement coverage, data ownership, consistency, capacity assumptions, failure handling, operations, and tradeoffs appropriate to the brief. Identify contradictions and ambiguous arrows explicitly. Absence of a label is evidence of missing documentation, not proof that the candidate chose the wrong architecture.

Use the system-design weights in the published brief. Cite labels/IDs in findings. Distinguish observed facts, candidate-stated assumptions, and your inferences. Preserve the original and use `review-exercise` if available, otherwise give evidence against the published criteria.
