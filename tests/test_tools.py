"""Exercise the scaffold safety and saved-scene inspection contracts."""

import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
SKILLS = ROOT / "skills"
GENERATOR = SKILLS / "generate-exercise"
sys.path.insert(0, str(GENERATOR / "scripts"))
sys.path.insert(0, str(SKILLS / "excalidraw-design/scripts"))
from inspect_diagram import load_scene, summarize
from new_exercise import create_exercise
from validate_exercise import validate_exercise


class RepositoryToolsTest(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.root = Path(self.temporary.name).resolve() / "practice"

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

    def test_repositories_are_independent_local_starters(self):
        for slug in ("queue", "inbox"):
            path = self.create(slug)
            self.assertEqual(path.parent, self.root)
            self.assertTrue((path / ".git").is_dir())
            for args, expected in ((["rev-parse", "--show-toplevel"], str(path)),
                                   (["symbolic-ref", "--short", "HEAD"], "main"),
                                   (["remote"], "")):
                result = subprocess.check_output(["git", *args], cwd=path, text=True)
                self.assertEqual(result.strip(), expected)
            self.assertEqual(subprocess.call(["git", "check-ignore", "-q", ".instructor/AGENTS.md"],
                                             cwd=path), 0)
        self.assertFalse((self.root / ".git").exists())

    def test_nested_or_symlinked_git_workspaces_rejected(self):
        repo = self.create()
        link = self.root / "alias"
        link.symlink_to(repo, target_is_directory=True)
        for directory in (repo, link, repo / "deeper", GENERATOR / "nested"):
            with self.subTest(directory=directory), self.assertRaises(ValueError):
                create_exercise(directory, "item", "New", "debugging", "Python", "mid", 45)
        self.assertFalse((repo / "deeper").exists())

    def test_numeric_prefix_is_assigned_by_workspace(self):
        with self.assertRaises(ValueError):
            self.create("0001-queue")
        self.root.mkdir()
        (self.root / "0009-older").mkdir()
        path = self.create("new")
        self.assertEqual(path.name, "0010-new")
        renamed = path.rename(self.root / "0009-new")
        self.assertTrue(validate_exercise(renamed)[0])

    def test_validation_requires_git_root_and_private_notes(self):
        path = self.create()
        copy = path / "nested"
        shutil.copytree(path, copy, ignore=shutil.ignore_patterns(".git", "nested"))
        self.assertTrue(validate_exercise(copy)[0])
        subprocess.run(["git", "add", "-f", ".instructor/AGENTS.md"], cwd=path, check=True)
        self.assertTrue(validate_exercise(path)[0])

    def test_standalone_skill_install_from_unrelated_directory(self):
        install = self.root.parent / "installed skills"
        client = self.root.parent / "client"
        client.mkdir()
        shutil.copytree(GENERATOR, install / GENERATOR.name)
        scripts = install / GENERATOR.name / "scripts"
        command = [sys.executable, "-B", str(scripts / "new_exercise.py"), "design-api",
                   "--kind", "system-design", "--title", "API", "--workspace", str(self.root)]
        subprocess.run(command, cwd=client, check=True, capture_output=True)
        path = self.root / "0001-design-api"
        validate = [sys.executable, "-B", str(scripts / "validate_exercise.py"), str(path)]
        subprocess.run(validate, cwd=client, check=True, capture_output=True)
        self.assertNotEqual(subprocess.run(validate + ["--require-ready"], cwd=client,
                                           capture_output=True).returncode, 0)
        diagram = SKILLS / "excalidraw-design"
        shutil.copytree(diagram, install / diagram.name)
        result = subprocess.check_output([sys.executable, "-B",
                                          install / diagram.name / "scripts/inspect_diagram.py",
                                          path / "project/design/architecture.excalidraw"], cwd=client)
        self.assertEqual(json.loads(result)["active_elements"], 0)
        self.assertEqual(list(client.iterdir()), [])
        self.assertEqual(list(install.rglob("exercise.json")), [])

    def test_project_discovery_points_to_the_canonical_packages(self):
        for client in (".agents", ".claude"):
            for skill in SKILLS.iterdir():
                if skill.is_dir():
                    entry = ROOT / client / "skills" / skill.name / "SKILL.md"
                    self.assertTrue(entry.samefile(skill / "SKILL.md"))

    def test_duplicate_slug_does_not_overwrite_candidate_work(self):
        path = self.create()
        answer = path / "SUBMISSION.md"
        answer.write_text("My hard-earned answer", encoding="utf-8")
        with self.assertRaises(ValueError):
            self.create()
        self.assertEqual(answer.read_text(encoding="utf-8"), "My hard-earned answer")
        self.assertEqual(len(list(self.root.iterdir())), 1)

    def test_path_traversal_is_rejected_before_writing(self):
        with self.assertRaises(ValueError):
            self.create("../../outside")
        self.assertFalse(self.root.exists())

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
        exercise = self.create(kind="system-design")
        path = exercise / "project/design/architecture.excalidraw"
        scene = load_scene(path)
        scene["elements"] = [{"id": "same", "type": "text"}, {"id": "same", "type": "text"}]
        path.write_text(json.dumps(scene), encoding="utf-8")
        with self.assertRaises(ValueError):
            load_scene(path)
        self.assertTrue(validate_exercise(exercise)[0])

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
