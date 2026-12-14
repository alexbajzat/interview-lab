# Design workspace

Read the [30-minute brief](../BRIEF/SUMMARY.md) before starting. Use the files in your practice worktree. No database, model account, installation or application runtime is required.

1. In [Excalidraw](https://excalidraw.com), choose **Open** and load [architecture.excalidraw](design/architecture.excalidraw). The starter canvas is blank.
2. Draw your design and save the editable scene back to the same file. Browser edits do not sync to Git.
3. Use [DECISIONS.md](design/DECISIONS.md) for short notes. Link the artifacts from [SUBMISSION.md](../SUBMISSION.md) without repeating the design.

## Optional file check

From `project/` with Python 3.10+ and the standard library, run

```sh
python3 ../../../scripts/inspect_diagram.py design/architecture.excalidraw
```

Expect zero active elements at the start. After saving, check that the summary includes your labels. This check does not evaluate the design.
