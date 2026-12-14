"""Exercise the scaffold safety and saved-scene inspection contracts."""

import json
from pathlib import Path
import shutil
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
from inspect_diagram import load_scene, summarize
from new_exercise import create_exercise
from validate_repository import validate_exercise


class RepositoryToolsTest(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.root = Path(self.temporary.name)
        shutil.copytree(ROOT / "templates", self.root / "templates")

    def create(self, slug="queue", kind="debugging"):
        return create_exercise(self.root, slug, "Queue practice", kind,
                               "agnostic" if kind == "system-design" else "Python", "mid", 45)

    def test_all_exercise_kinds_start_as_valid_drafts(self):
        for kind in ("code-review", "feature", "debugging", "system-design"):
            path = self.create(kind, kind)
            errors, warnings = validate_exercise(path)
            self.assertEqual(errors, [])
            self.assertTrue(warnings)
            self.assertTrue(validate_exercise(path, require_ready=True)[0])

    def test_duplicate_slug_does_not_overwrite_candidate_work(self):
        path = self.create()
        answer = path / "SUBMISSION.md"
        answer.write_text("My hard-earned answer", encoding="utf-8")
        with self.assertRaises(ValueError):
            self.create()
        self.assertEqual(answer.read_text(encoding="utf-8"), "My hard-earned answer")
        self.assertEqual(len(list((self.root / "exercises").iterdir())), 1)

    def test_path_traversal_is_rejected_before_writing(self):
        with self.assertRaises(ValueError):
            self.create("../../outside")
        self.assertFalse((self.root / "exercises").exists())

    def test_marking_unfinished_scaffold_ready_is_rejected(self):
        path = self.create()
        file = path / "exercise.json"
        metadata = json.loads(file.read_text(encoding="utf-8"))
        metadata["status"] = "ready"
        file.write_text(json.dumps(metadata), encoding="utf-8")
        self.assertTrue(validate_exercise(path, require_ready=True)[0])

    def test_design_scaffold_has_readable_empty_scene(self):
        path = self.create(kind="system-design")
        scene = load_scene(path / "project/design/architecture.excalidraw")
        self.assertEqual(summarize(scene)["active_elements"], 0)
        self.assertEqual(validate_exercise(path)[0], [])

    def test_scene_summary_ignores_deleted_elements_and_image_bytes(self):
        scene = {
            "elements": [
                {"id": "api", "type": "text", "text": "API"},
                {"id": "old", "type": "text", "text": "OLD", "isDeleted": True},
                {"id": "edge", "type": "arrow", "endBinding": {"elementId": "old"}},
            ],
            "files": {"image": {"mimeType": "image/png", "dataURL": "private-image-bytes"}},
        }
        result = summarize(scene)
        self.assertEqual(result["active_elements"], 2)
        self.assertEqual(result["deleted_elements"], 1)
        self.assertEqual(len(result["warnings"]), 1)
        self.assertNotIn("private-image-bytes", json.dumps(result))

    def test_scene_with_duplicate_ids_is_rejected(self):
        path = self.create(kind="system-design") / "project/design/architecture.excalidraw"
        scene = load_scene(path)
        scene["elements"] = [{"id": "same", "type": "text"}, {"id": "same", "type": "text"}]
        path.write_text(json.dumps(scene), encoding="utf-8")
        with self.assertRaises(ValueError):
            load_scene(path)

    def test_invalid_metadata_reports_errors(self):
        path = self.create()
        (path / "exercise.json").write_text("[]", encoding="utf-8")
        self.assertTrue(validate_exercise(path)[0])

    def test_completed_structure_passes_and_review_requires_feedback(self):
        path = self.create()
        for name in ("BRIEF/SUMMARY.md", "AGENTS.md", "project/README.md"):
            (path / name).write_text("Completed authoring content", encoding="utf-8")
        (path / "project/main.py").write_text("print('starter')\n", encoding="utf-8")
        file = path / "exercise.json"
        metadata = json.loads(file.read_text(encoding="utf-8"))
        metadata.update(status="ready", topics=["queues"])
        file.write_text(json.dumps(metadata), encoding="utf-8")
        self.assertEqual(validate_exercise(path, require_ready=True)[0], [])
        metadata["status"] = "reviewed"
        file.write_text(json.dumps(metadata), encoding="utf-8")
        self.assertTrue(validate_exercise(path)[0])
        (path / "FEEDBACK.md").write_text("Assessment evidence", encoding="utf-8")
        self.assertEqual(validate_exercise(path)[0], [])

    def test_ids_increment_across_exercise_kinds(self):
        first = self.create("first", "feature")
        second = self.create("second", "system-design")
        self.assertEqual(first.name, "0001-first")
        self.assertEqual(second.name, "0002-second")


if __name__ == "__main__":
    unittest.main()
