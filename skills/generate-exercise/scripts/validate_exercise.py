#!/usr/bin/env python3
"""Check exercise structure and metadata; does not execute project tests."""

import argparse
from datetime import datetime
import json
from pathlib import Path
import re
import subprocess

from new_exercise import KINDS, LEVELS

STATUSES = ("draft", "ready", "in-progress", "submitted", "reviewed")
REQUIRED = (".gitignore", "exercise.json", "AGENTS.md", "BRIEF/SUMMARY.md", "SUBMISSION.md", "project/README.md")


def validate_exercise(path, require_ready=False):
    errors = []
    warnings = []
    path = path.expanduser().resolve()
    try:
        top = subprocess.check_output(["git", "rev-parse", "--show-toplevel"], cwd=path,
                                      stderr=subprocess.PIPE, text=True).strip()
        if Path(top).resolve() != path:
            return ["exercise must be a Git repository root"], []
        if subprocess.run(["git", "check-ignore", "-q", ".instructor/AUTHOR_NOTES.md"],
                          cwd=path).returncode:
            errors.append("instructor notes must be ignored")
        if subprocess.check_output(["git", "ls-files", "--", ".instructor/"], cwd=path):
            errors.append("instructor material must never be tracked")
    except (OSError, subprocess.CalledProcessError):
        return ["cannot verify exercise Git repository"], []
    for name in REQUIRED:
        file = path / name
        if not file.is_file() or file.stat().st_size == 0:
            errors.append(f"missing or empty {name}")
    if not (path / "project").is_dir():
        errors.append("missing project directory")
    try:
        metadata = json.loads((path / "exercise.json").read_text(encoding="utf-8"))
    except (OSError, ValueError) as exc:
        return errors + [f"cannot read metadata: {exc}"], warnings
    if not isinstance(metadata, dict):
        return errors + ["metadata must be an object"], warnings
    if type(metadata.get("schema_version")) is not int or metadata["schema_version"] != 1:
        errors.append("schema_version must be 1")
    identifier = metadata.get("id")
    if not isinstance(identifier, str) or not re.fullmatch(r"\d{4,}-[a-z0-9]+(?:-[a-z0-9]+)*", identifier):
        errors.append("metadata id must be <four-or-more-digit-id>-<slug>")
    elif re.match(r"\d{4,}-", path.name) and path.name != identifier:
        errors.append("numbered exercise folder must match the metadata id")
    for field in ("title", "language"):
        if not isinstance(metadata.get(field), str) or not metadata[field].strip():
            errors.append(f"{field} must be a nonempty string")
    for field, choices in (("kind", KINDS), ("level", LEVELS), ("status", STATUSES)):
        if metadata.get(field) not in choices:
            errors.append(f"invalid {field}")
    minutes = metadata.get("timebox_minutes")
    if type(minutes) is not int or minutes <= 0:
        errors.append("timebox_minutes must be a positive integer")
    topics = metadata.get("topics")
    if not isinstance(topics, list) or not all(isinstance(t, str) and t.strip() for t in topics):
        errors.append("topics must be an array of nonempty strings")
    try:
        created = datetime.fromisoformat(metadata.get("created_at", ""))
        if created.utcoffset() is None:
            raise ValueError("timezone offset missing")
    except (ValueError, TypeError):
        errors.append("created_at must be an ISO timestamp with timezone offset")
    draft = metadata.get("status") == "draft"
    if draft:
        warnings.append("draft: scaffold is not a ready exercise")
        if require_ready:
            errors.append("draft is not allowed with --require-ready")
    else:
        for name in ("BRIEF/SUMMARY.md", "AGENTS.md", "project/README.md"):
            file = path / name
            if file.is_file() and re.search(r"\bTODO\b|\{\{\w+\}\}", file.read_text(encoding="utf-8")):
                errors.append(f"unfinished authoring placeholders in {name}")
        if isinstance(topics, list) and not topics:
            errors.append("ready exercises need at least one topic")
        if metadata.get("kind") in KINDS[:3] and (path / "project").is_dir():
            source_files = [f for f in (path / "project").rglob("*")
                            if f.is_file() and f.suffix not in (".md", ".txt") and not f.name.startswith(".")]
            if not source_files:
                errors.append("code exercise has no project files beyond documentation")
    if metadata.get("status") == "reviewed":
        feedback = path / "FEEDBACK.md"
        if not feedback.is_file() or feedback.stat().st_size == 0:
            errors.append("reviewed exercise requires nonempty FEEDBACK.md")
    if metadata.get("kind") == "system-design":
        decisions = path / "project/design/DECISIONS.md"
        if not decisions.is_file():
            errors.append("missing project/design/DECISIONS.md")
        try:
            scene = json.loads((path / "project/design/architecture.excalidraw").read_text(encoding="utf-8"))
            if (not isinstance(scene, dict) or scene.get("type") != "excalidraw"
                    or scene.get("version") != 2 or not isinstance(scene.get("elements"), list)
                    or not isinstance(scene.get("files", {}), dict)):
                raise ValueError("expected a native version 2 scene")
            ids = set()
            for element in scene["elements"]:
                if (not isinstance(element, dict) or not isinstance(element.get("id"), str)
                        or not element["id"] or element["id"] in ids
                        or not isinstance(element.get("type"), str)):
                    raise ValueError("each element needs a unique id and type")
                ids.add(element["id"])
        except (ValueError, OSError) as exc:
            errors.append(f"invalid or missing architecture.excalidraw: {exc}")
    return errors, warnings


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("path", type=Path, help="Root of one exercise repository")
    parser.add_argument("--require-ready", action="store_true", help="Reject draft exercises")
    args = parser.parse_args()
    errors, warnings = validate_exercise(args.path, args.require_ready)
    for message in warnings:
        print(f"WARN {message}")
    for message in errors:
        print(f"ERROR {message}")
    if not errors:
        print(f"OK {args.path} (structure only, project behavior is not checked)")
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
