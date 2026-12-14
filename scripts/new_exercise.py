#!/usr/bin/env python3
"""Create a draft exercise; the agent supplies the brief and actual project."""

import argparse
from datetime import datetime
import json
from pathlib import Path
import re
from zoneinfo import ZoneInfo

ROOT = Path(__file__).resolve().parents[1]
KINDS = ("code-review", "feature", "debugging", "system-design")
LEVELS = ("junior", "mid", "senior", "staff")


def create_exercise(root, slug, title, kind, language, level, minutes):
    if not re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", slug):
        raise ValueError("slug must use lowercase letters, digits, and single hyphens")
    if kind not in KINDS or level not in LEVELS:
        raise ValueError("unsupported exercise kind or level")
    if not title.strip() or not language.strip() or minutes <= 0:
        raise ValueError("title and language must be nonempty; minutes must be positive")
    exercises = root / "exercises"
    exercises.mkdir(exist_ok=True)
    numbers = []
    for existing in exercises.iterdir():
        if not existing.is_dir():
            continue
        match = re.fullmatch(r"(\d{4,})-(.+)", existing.name)
        if match:
            numbers.append(int(match[1]))
            if match[2] == slug:
                raise ValueError(f"exercise slug already exists: {existing.name}")
    identifier = f"{max(numbers, default=0) + 1:04d}-{slug}"
    # Read templates before reserving the directory, and never overwrite a target.
    brief = (root / "templates/SUMMARY.md").read_text(encoding="utf-8")
    submission = (root / "templates/SUBMISSION.md").read_text(encoding="utf-8")
    values = dict(id=identifier, title=title, kind=kind, language=language,
                  level=level, minutes=str(minutes))
    brief = re.sub(r"\{\{(\w+)\}\}", lambda m: values[m[1]], brief)
    target = exercises / identifier
    target.mkdir()  # Exclusive creation; a concurrent collision fails safely.
    (target / "BRIEF").mkdir()
    (target / "project").mkdir()
    metadata = {
        "schema_version": 1, "id": identifier, "title": title, "kind": kind,
        "language": language, "level": level, "timebox_minutes": minutes,
        "status": "draft", "topics": [],
        "created_at": datetime.now(ZoneInfo("Europe/Bucharest")).isoformat(timespec="seconds"),
    }
    (target / "exercise.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
    (target / "BRIEF/SUMMARY.md").write_text(brief, encoding="utf-8")
    (target / "SUBMISSION.md").write_text(submission, encoding="utf-8")
    (target / "AGENTS.md").write_text(
        f"# {title}\n\n"
        "Follow the repository AGENTS.md. Read BRIEF/SUMMARY.md first.\n\n"
        f"Kind: {kind}. Language: {language}. Level: {level}.\n\n"
        "Work only in this exercise unless the user asks otherwise. Preserve the candidate's "
        "work and do not reveal or fix the assignment during coaching.\n\n"
        "TODO: Document runtime, exact commands from project/, and exercise-specific scope.\n",
        encoding="utf-8",
    )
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
        path = create_exercise(ROOT, args.slug, args.title, args.kind, language, args.level, args.minutes)
    except (ValueError, OSError) as exc:
        parser.exit(1, f"Cannot create exercise: {exc}\n")
    print(f"Created draft: {path.relative_to(ROOT)}")
    print("Fill the brief, build and verify the project, then mark it ready.")


if __name__ == "__main__":
    main()
