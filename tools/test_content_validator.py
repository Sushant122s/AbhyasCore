import json
import shutil
import tempfile
import unittest
from pathlib import Path

import content_validator as cv


class ContentValidatorTests(unittest.TestCase):
    def _make_minimal_pack(self, root: Path, status: str = "DRAFT", expr: str = "20 * 1.25", num: str = "25", lic: str = "ORIGINAL_AUTHORED") -> Path:
        (root / "manifest.json").write_text(json.dumps({
            "packId": "p_test", "title": "Test", "examId": "ssc_cgl_t1",
            "subjectId": "quant", "packType": "demo", "version": "1.0.0",
            "versionCode": 1, "schemaVersion": 1, "minAppVersionCode": 1,
            "language": "en", "sizeBytes": 100, "createdAt": "2026-12-29",
            "publishedAt": "2026-12-29", "approvalStatus": status
        }), encoding="utf-8")
        (root / "sources.json").write_text(json.dumps([
            {"sourceId": "s1", "title": "Orig", "organization": "Test", "licenseType": "First-party", "commercialOk": True}
        ]), encoding="utf-8")
        (root / "concepts.json").write_text(json.dumps({
            "subjects": [], "chapters": [], "topics": [],
            "concepts": [{
                "conceptId": "c1", "topicId": "t1", "chapterId": "ch1",
                "subjectId": "q", "examId": "ssc_cgl_t1", "titleEn": "Pct",
                "learningObjective": "Learn pct", "basicExplanation": "Per hundred",
                "sourceId": "s1", "approvalStatus": status
            }]
        }), encoding="utf-8")
        (root / "questions.json").write_text(json.dumps([{
            "questionId": "q1", "conceptId": "c1", "examId": "ssc_cgl_t1",
            "subjectId": "q", "chapterId": "ch1", "topicId": "t1",
            "archetype": "NUMERICAL", "difficultyLevel": 2,
            "bodyEn": "What is 25% more than 20?",
            "options": [
                {"optionId": "A", "textEn": "25", "incorrectExplanation": ""},
                {"optionId": "B", "textEn": "24", "incorrectExplanation": "Added 20% instead of 25%."}
            ],
            "correctOptionId": "A", "correctExplanation": "20 * 1.25 = 25.",
            "numericAnswer": num, "verificationExpr": expr,
            "sourceId": "s1", "approvalStatus": status, "licenseStatus": lic
        }]), encoding="utf-8")
        (root / "cards.json").write_text(json.dumps([]), encoding="utf-8")
        (root / "terminology.json").write_text(json.dumps([]), encoding="utf-8")
        return root

    def test_valid_draft_pack_passes_non_production(self):
        with tempfile.TemporaryDirectory() as d:
            p = self._make_minimal_pack(Path(d))
            errs, stats = cv.validate_pack(p, production=False)
            self.assertEqual(errs, [])
            self.assertEqual(stats["questions"], 1)

    def test_draft_pack_blocked_in_production_mode(self):
        with tempfile.TemporaryDirectory() as d:
            p = self._make_minimal_pack(Path(d), status="DRAFT")
            errs, _ = cv.validate_pack(p, production=True)
            self.assertTrue(any("Production gate blocked" in e for e in errs))

    def test_wrong_math_answer_caught(self):
        with tempfile.TemporaryDirectory() as d:
            p = self._make_minimal_pack(Path(d), expr="20 * 1.25", num="26")
            errs, _ = cv.validate_pack(p, production=False)
            self.assertTrue(any("Math verification failed" in e for e in errs))

    def test_forbidden_executable_rejected(self):
        with tempfile.TemporaryDirectory() as d:
            p = self._make_minimal_pack(Path(d))
            (p / "payload.dex").write_bytes(b"bad")
            errs, _ = cv.validate_pack(p, production=False)
            self.assertTrue(any("Forbidden executable" in e for e in errs))

    def test_duplicate_question_detected(self):
        with tempfile.TemporaryDirectory() as d:
            p = self._make_minimal_pack(Path(d))
            qs = json.loads((p / "questions.json").read_text(encoding="utf-8"))
            q2 = dict(qs[0])
            q2["questionId"] = "q2"
            qs.append(q2)
            (p / "questions.json").write_text(json.dumps(qs), encoding="utf-8")
            errs, _ = cv.validate_pack(p, production=False)
            self.assertTrue(any("Duplicate question content" in e for e in errs))

    def test_invalid_difficulty_level_rejected(self):
        with tempfile.TemporaryDirectory() as d:
            p = self._make_minimal_pack(Path(d))
            qs = json.loads((p / "questions.json").read_text(encoding="utf-8"))
            qs[0]["difficultyLevel"] = 9
            (p / "questions.json").write_text(json.dumps(qs), encoding="utf-8")
            errs, _ = cv.validate_pack(p, production=False)
            self.assertTrue(any("invalid difficultyLevel" in e for e in errs))

    def test_verify_checksums_and_assets_mirror_detect_tampering(self):
        with tempfile.TemporaryDirectory() as d1, tempfile.TemporaryDirectory() as d2:
            src = self._make_minimal_pack(Path(d1))
            cv.write_checksums(src)
            self.assertEqual(cv.verify_checksums(src), [])
            mirror = Path(d2)
            shutil.copytree(src, mirror, dirs_exist_ok=True)
            self.assertEqual(cv.verify_assets_mirror(src, mirror), [])
            # Tamper mirror file -> parity check catches drift
            (mirror / "cards.json").write_text("[{}]", encoding="utf-8")
            self.assertTrue(any("drift" in e for e in cv.verify_assets_mirror(src, mirror)))
            # Tamper source file -> checksum check catches mismatch
            (src / "cards.json").write_text("[{}]", encoding="utf-8")
            self.assertTrue(any("SHA-256 mismatch" in e for e in cv.verify_checksums(src)))

    def test_exam_registry_rejects_invalid_section_rules(self):
        with tempfile.TemporaryDirectory() as d:
            reg = Path(d) / "exams.json"
            reg.write_text(json.dumps({"exams": [{
                "examId": "bad_exam",
                "sourceDate": "2026-12-29",
                "validFrom": "2026-01-01",
                "validUntil": "2027-01-01",
                "lastVerifiedAt": "2026-12-29",
                "verificationStatus": "VERIFIED_OFFICIAL",
                "staleStatus": "CURRENT",
                "sections": [{"sectionId": "s1", "questionCount": 0, "marksCorrect": 0, "marksIncorrect": 1}]
            }]}), encoding="utf-8")
            errs = cv.validate_exam_registry(reg)
            self.assertEqual(len(errs), 3)


if __name__ == "__main__":
    unittest.main()
