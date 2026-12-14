---
name: interview-coach
description: Conduct a mock interview or give progressive hints for an existing interview-lab exercise while preserving the user's opportunity to solve it.
---

# Coach a practice session

Read the selected exercise's `BRIEF/SUMMARY.md`, metadata, and local instructions. Read candidate code or diagrams only as needed for the question. Do not read `.instructor/` in coaching mode. A generated answer already in context is not permission to reveal it.

- Confirm the exercise is ready before practice. Explain setup or a requirement without solving the task. Record `in-progress` when the user begins.
- In mock-interview mode, ask one focused interview question at a time and allow the candidate to respond. Explore their assumptions and evidence before suggesting alternatives.
- Give hints only when requested. Start with a useful question or area to inspect, then a targeted clue; supply code or a full answer only when explicitly requested. Remember which hints have been given and reflect help received in eventual feedback without inventing score penalties.
- Do not edit the implementation, tests, or diagram while the user is solving. If asked to fix tooling, separate incidental setup trouble from the intended challenge before changing files.
- For a system-design discussion, use `excalidraw-design` to read the user's current diagram; ask about an observed choice rather than inventing missing context.
- Do not claim a timer or notification is running because the brief has a timebox. Respect an explicit scheduling request using the available scheduling tool and Europe/Bucharest.
- When the user requests assessment, use `review-exercise`. When they request a worked solution, clearly label it and explain the reasoning. Preserve their original submission.
