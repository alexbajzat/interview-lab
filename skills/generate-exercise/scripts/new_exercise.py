#!/usr/bin/env python3
"""Create a draft exercise; the agent supplies the brief and actual project."""

import argparse
from datetime import datetime
import json
import os
from pathlib import Path
import re
import subprocess
from zoneinfo import ZoneInfo

ASSETS = Path(__file__).resolve().parents[1] / "assets"
KINDS = ("code-review", "feature", "debugging", "system-design")
LEVELS = ("junior", "mid", "senior", "staff")


def create_exercise(workspace, slug, title, kind, language, level, minutes):
    if not re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", slug):
        raise ValueError("slug must use lowercase letters, digits, and single hyphens")
    if re.match(r"[0-9]{4,}-", slug):
        raise ValueError("omit the numeric prefix, the generator assigns it")
    if kind not in KINDS or level not in LEVELS:
        raise ValueError("unsupported exercise kind or level")
    if not title.strip() or not language.strip() or minutes <= 0:
        raise ValueError("title and language must be nonempty; minutes must be positive")
    if any(key in os.environ for key in ("GIT_DIR", "GIT_WORK_TREE", "GIT_COMMON_DIR", "GIT_INDEX_FILE")):
        raise ValueError("unset Git repository overrides before creating an exercise")
    workspace = workspace.expanduser().resolve()
    if workspace.is_relative_to(ASSETS.parent):
        raise ValueError("choose a workspace outside the installed skill")
    for parent in (workspace, *workspace.parents):
        if (parent / ".git").exists() or (parent / ".git").is_symlink():
            raise ValueError(f"choose a workspace outside the Git repository at {parent}")
    existing_parent = next(p for p in (workspace, *workspace.parents) if p.exists())
    if subprocess.run(["git", "rev-parse", "--git-dir"], cwd=existing_parent,
                      capture_output=True).returncode == 0:
        raise ValueError("choose a workspace outside Git repositories")

    workspace.mkdir(parents=True, exist_ok=True)
    numbers = []
    for existing in workspace.iterdir():
        if not existing.is_dir():
            continue
        match = re.fullmatch(r"(\d{4,})-(.+)", existing.name)
        if match:
            numbers.append(int(match[1]))
            if match[2] == slug:
                raise ValueError(f"exercise slug already exists: {existing.name}")
    identifier = f"{max(numbers, default=0) + 1:04d}-{slug}"
    # Read templates before reserving the directory, and never overwrite a target.
    values = dict(id=identifier, title=title, kind=kind, language=language,
                  level=level, minutes=str(minutes))
    files = {}
    for source, output in (("SUMMARY.md", "BRIEF/SUMMARY.md"), ("SUBMISSION.md", "SUBMISSION.md"),
                           ("AGENTS.md", "AGENTS.md"), ("gitignore", ".gitignore"),
                           ("INSTRUCTOR.md", ".instructor/AGENTS.md")):
        template = (ASSETS / source).read_text(encoding="utf-8")
        files[output] = re.sub(r"\{\{(\w+)\}\}", lambda m: values[m[1]], template)
    target = workspace / identifier
    target.mkdir()  # Never reuse an existing directory.
    subprocess.run(["git", "init", "-q", "-b", "main"], cwd=target, check=True)
    for name, content in files.items():
        (target / name).parent.mkdir(exist_ok=True)
        (target / name).write_text(content, encoding="utf-8")
    (target / "project").mkdir()
    metadata = {
        "schema_version": 1, "id": identifier, "title": title, "kind": kind,
        "language": language, "level": level, "timebox_minutes": minutes,
        "status": "draft", "topics": [],
        "created_at": datetime.now(ZoneInfo("Europe/Bucharest")).isoformat(timespec="seconds"),
    }
    (target / "exercise.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
    (target / "project/README.md").write_text(
        f"# {title}\n\nSee ../BRIEF/SUMMARY.md for the assignment.\n\n"
        "TODO: Build the starter project and document setup, commands, and baseline results.\n",
        encoding="utf-8",
    )
    if kind == "system-design":
        design = target / "project/design"
        design.mkdir()
        scene = {"type": "excalidraw", "version": 2, "source": "https://excalidraw.com",
                 "elements": [], "appState": {"viewBackgroundColor": "#ffffff"}, "files": {}}
        (design / "architecture.excalidraw").write_text(json.dumps(scene, indent=2) + "\n", encoding="utf-8")
        (design / "DECISIONS.md").write_text(
            "# Design decisions\n\n## Requirements and assumptions\n\n"
            "## Capacity estimates\n\n## APIs and data model\n\n"
            "## Main flows\n\n## Failures and recovery\n\n"
            "## Tradeoffs and alternatives\n\n## Observability and operations\n",
            encoding="utf-8",
        )
    return target


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("slug")
    parser.add_argument("--workspace", type=Path, required=True,
                        help="Parent directory for independent exercise repositories")
    parser.add_argument("--title", required=True)
    parser.add_argument("--kind", required=True, choices=KINDS)
    parser.add_argument("--language", help="Required for code; defaults to agnostic for system design")
    parser.add_argument("--level", choices=LEVELS, default="mid")
    parser.add_argument("--minutes", type=int, default=45)
    args = parser.parse_args()
    language = args.language or ("agnostic" if args.kind == "system-design" else None)
    if language is None:
        parser.error("--language is required for a code exercise")
    try:
        path = create_exercise(args.workspace, args.slug, args.title, args.kind, language, args.level, args.minutes)
    except (ValueError, OSError, subprocess.CalledProcessError) as exc:
        parser.exit(1, f"Cannot create exercise: {exc}\n")
    print(f"Created draft: {path}")
    print("Fill the brief, build and verify the project, then mark it ready.")


if __name__ == "__main__":
    main()
