#!/usr/bin/env python3
"""Summarize a native Excalidraw scene without modifying or uploading it."""

import argparse
import json
from pathlib import Path


def load_scene(path):
    scene = json.loads(path.read_text(encoding="utf-8"))
    if not isinstance(scene, dict) or scene.get("type") != "excalidraw":
        raise ValueError("expected a native Excalidraw scene object")
    if scene.get("version") != 2 or not isinstance(scene.get("elements"), list):
        raise ValueError("expected version 2 and an elements array")
    ids = set()
    for element in scene["elements"]:
        if not isinstance(element, dict):
            raise ValueError("each element must be an object")
        identifier = element.get("id")
        if not isinstance(identifier, str) or not identifier or identifier in ids:
            raise ValueError("each element needs a unique nonempty string id")
        ids.add(identifier)
        if not isinstance(element.get("type"), str):
            raise ValueError(f"element {identifier} is missing its type")
    if not isinstance(scene.get("files", {}), dict):
        raise ValueError("scene files must be an object")
    return scene


def summarize(scene):
    active = [e for e in scene["elements"] if not e.get("isDeleted", False)]
    active_ids = {e["id"] for e in active}
    fields = ("id", "type", "text", "originalText", "x", "y", "width", "height",
              "angle", "points", "startBinding", "endBinding", "boundElements",
              "containerId", "groupIds", "frameId", "startArrowhead", "endArrowhead", "fileId")
    warnings = []
    for element in active:
        for key in ("startBinding", "endBinding"):
            binding = element.get(key)
            if isinstance(binding, dict) and binding.get("elementId") not in active_ids:
                warnings.append(f"{element['id']}: {key} references a missing/deleted element")
    files = scene.get("files", {})
    return {
        "active_elements": len(active),
        "deleted_elements": len(scene["elements"]) - len(active),
        "elements": [{key: element[key] for key in fields if key in element} for element in active],
        "embedded_files": [{"id": key, "mimeType": value.get("mimeType")}
                           for key, value in files.items() if isinstance(value, dict)],
        "warnings": warnings,
        "limitations": "Structural summary only; no visual rendering or image-content inspection performed.",
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("path", type=Path)
    args = parser.parse_args()
    try:
        print(json.dumps(summarize(load_scene(args.path)), indent=2, ensure_ascii=False))
    except (OSError, ValueError) as exc:
        parser.exit(1, f"Cannot inspect diagram: {exc}\n")


if __name__ == "__main__":
    main()
