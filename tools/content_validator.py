#!/usr/bin/env python3
"""Zero-dependency deterministic validator & packager for AbhyasCore content packs."""
import argparse
import hashlib
import json
import os
import re
import sys
import unicodedata
from pathlib import Path
from typing import Any, Dict, List, Tuple

FORBIDDEN_EXTS = {".dex", ".jar", ".so", ".apk", ".sh", ".bat", ".exe", ".py", ".js", ".php", ".class"}
ALLOWED_EXTS = {".json", ".sqlite", ".db", ".svg", ".png", ".webp", ".jpg", ".jpeg", ".txt"}
PUBLISHABLE_STATES = {"APPROVED", "PUBLISHED"}
ALL_APPROVAL_STATES = {
    "DRAFT", "AI_AUDITED", "EXPERT_REVIEW_PENDING", "EXPERT_REVIEWED",
    "APPROVED", "PUBLISHED", "DEPRECATED", "REJECTED", "UNDER_DISPUTE",
}
REQUIRED_MANIFEST_FIELDS = {
    "packId", "title", "examId", "subjectId", "packType", "version",
    "versionCode", "schemaVersion", "minAppVersionCode", "language",
    "sizeBytes", "createdAt", "publishedAt", "approvalStatus",
}


def normalize_text(raw: str) -> str:
    decomposed = unicodedata.normalize("NFKC", raw.lower())
    no_marks = "".join(ch for ch in decomposed if unicodedata.category(ch) != "Mn")
    cleaned = re.sub(r"[^\w\s]", " ", no_marks)
    return re.sub(r"\s+", " ", cleaned).strip()


def duplicate_fingerprint(body: str, option_texts: List[str]) -> str:
    norm_body = normalize_text(body)
    norm_opts = "|".join(sorted(normalize_text(o) for o in option_texts))
    return hashlib.sha256(f"{norm_body}::{norm_opts}".encode("utf-8")).hexdigest()[:24]


def safe_eval_arith(expr: str) -> float:
    """Strictly evaluates safe arithmetic expressions (digits, + - * / ( ) . ** only)."""
    if not re.fullmatch(r"[0-9+\-*/().\s]+", expr):
        raise ValueError(f"Unsafe arithmetic expression: {expr!r}")
    return float(eval(expr, {"__builtins__": {}}, {}))


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(8192), b""):
            h.update(chunk)
    return h.hexdigest()


def validate_pack(pack_dir: Path, production: bool = False) -> Tuple[List[str], Dict[str, Any]]:
    errors: List[str] = []
    if not pack_dir.is_dir():
        return [f"Pack directory not found: {pack_dir}"], {}

    # 1. File safety check
    for root, _, files in os.walk(pack_dir):
        for fname in files:
            fpath = Path(root) / fname
            ext = fpath.suffix.lower()
            if ext in FORBIDDEN_EXTS:
                errors.append(f"Forbidden executable file in pack: {fpath.name}")
            elif ext not in ALLOWED_EXTS:
                errors.append(f"Disallowed file extension in pack: {fpath.name}")

    def load_json(name: str) -> Any:
        p = pack_dir / name
        if not p.exists():
            errors.append(f"Missing required file: {name}")
            return None
        try:
            return json.loads(p.read_text(encoding="utf-8"))
        except Exception as exc:
            errors.append(f"Invalid JSON in {name}: {exc}")
            return None

    manifest = load_json("manifest.json")
    concepts_doc = load_json("concepts.json")
    questions = load_json("questions.json")
    cards = load_json("cards.json")
    terms = load_json("terminology.json")
    sources = load_json("sources.json")

    if any(x is None for x in (manifest, concepts_doc, questions, cards, terms, sources)):
        return errors, {}

    # 2. Manifest checks
    missing_mf = REQUIRED_MANIFEST_FIELDS - set(manifest.keys())
    if missing_mf:
        errors.append(f"Manifest missing fields: {sorted(missing_mf)}")
    if manifest.get("versionCode", 0) <= 0:
        errors.append("Manifest versionCode must be > 0")
    if production and manifest.get("approvalStatus") not in PUBLISHABLE_STATES:
        errors.append(f"Production gate blocked: manifest status is {manifest.get('approvalStatus')}")

    # 3. Source & license checks
    source_ids = set()
    for src in sources:
        sid = src.get("sourceId", "")
        if not sid:
            errors.append("Source missing sourceId")
        elif sid in source_ids:
            errors.append(f"Duplicate sourceId: {sid}")
        source_ids.add(sid)
        if production and not src.get("commercialOk", False):
            errors.append(f"Production gate blocked: source {sid} not cleared for commercial use")

    # 4. Concept checks
    concept_ids = set()
    for c in concepts_doc.get("concepts", []):
        cid = c.get("conceptId", "")
        if not cid:
            errors.append("Concept missing conceptId")
        elif cid in concept_ids:
            errors.append(f"Duplicate conceptId: {cid}")
        concept_ids.add(cid)
        if c.get("sourceId") not in source_ids:
            errors.append(f"Concept {cid} references unknown sourceId {c.get('sourceId')}")
        if c.get("approvalStatus") not in ALL_APPROVAL_STATES:
            errors.append(f"Concept {cid} has invalid approvalStatus {c.get('approvalStatus')}")
        if not c.get("basicExplanation") or not c.get("learningObjective"):
            errors.append(f"Concept {cid} missing learningObjective or basicExplanation")
        diff = c.get("difficultyLevel")
        if diff is not None and (not isinstance(diff, int) or isinstance(diff, bool) or not (1 <= diff <= 6)):
            errors.append(f"Concept {cid} has invalid difficultyLevel {diff!r} (expected int 1..6)")
        if production and c.get("approvalStatus") not in PUBLISHABLE_STATES:
            errors.append(f"Production gate blocked: concept {cid} status is {c.get('approvalStatus')}")

    # 5. Prerequisite integrity
    for c in concepts_doc.get("concepts", []):
        for pid in c.get("prerequisiteIds", []):
            if pid not in concept_ids:
                errors.append(f"Concept {c.get('conceptId')} references unknown prerequisite {pid}")

    # 6. Question checks + duplicates + math checks
    question_ids = set()
    fingerprints: Dict[str, str] = {}
    archetype_counts: Dict[str, int] = {}
    for q in questions:
        qid = q.get("questionId", "")
        if not qid:
            errors.append("Question missing questionId")
            continue
        if qid in question_ids:
            errors.append(f"Duplicate questionId: {qid}")
        question_ids.add(qid)

        if q.get("conceptId") not in concept_ids:
            errors.append(f"Question {qid} references unknown conceptId {q.get('conceptId')}")
        if q.get("sourceId") not in source_ids:
            errors.append(f"Question {qid} references unknown sourceId {q.get('sourceId')}")

        q_diff = q.get("difficultyLevel")
        if q_diff is not None and (not isinstance(q_diff, int) or isinstance(q_diff, bool) or not (1 <= q_diff <= 6)):
            errors.append(f"Question {qid} has invalid difficultyLevel {q_diff!r} (expected int 1..6)")

        status = q.get("approvalStatus")
        if status not in ALL_APPROVAL_STATES:
            errors.append(f"Question {qid} has invalid approvalStatus {status}")
        if production and status not in PUBLISHABLE_STATES:
            errors.append(f"Production gate blocked: question {qid} status is {status}")

        lic = q.get("licenseStatus")
        if lic == "UNRESOLVED_BLOCKED" and production:
            errors.append(f"Production gate blocked: question {qid} has UNRESOLVED_BLOCKED license")

        if production and q.get("isHighRisk") and q.get("expertReviewStatus") not in {"EXPERT_REVIEWED", "APPROVED"}:
            errors.append(f"Production gate blocked: high-risk question {qid} missing expert review")

        opts = q.get("options", [])
        if len(opts) < 2:
            errors.append(f"Question {qid} has fewer than 2 options")
            continue
        opt_ids = [o.get("optionId") for o in opts]
        if len(set(opt_ids)) != len(opt_ids):
            errors.append(f"Question {qid} has duplicate optionIds")
        correct_id = q.get("correctOptionId")
        if correct_id not in opt_ids:
            errors.append(f"Question {qid} correctOptionId {correct_id!r} not in options {opt_ids}")
        if not q.get("correctExplanation", "").strip():
            errors.append(f"Question {qid} missing correctExplanation")
        for o in opts:
            if o.get("optionId") != correct_id and not o.get("incorrectExplanation", "").strip():
                errors.append(f"Question {qid} option {o.get('optionId')} missing incorrectExplanation")

        fp = duplicate_fingerprint(q.get("bodyEn", ""), [o.get("textEn", "") for o in opts])
        if fp in fingerprints:
            errors.append(f"Duplicate question content: {qid} matches {fingerprints[fp]} (fp={fp})")
        else:
            fingerprints[fp] = qid

        expr = q.get("verificationExpr")
        num_ans = q.get("numericAnswer")
        if expr and num_ans is not None:
            try:
                computed = safe_eval_arith(expr)
                expected = float(num_ans)
                if abs(computed - expected) > 1e-4:
                    errors.append(f"Math verification failed on {qid}: {expr} = {computed}, expected {expected}")
            except Exception as exc:
                errors.append(f"Math expression error on {qid}: {exc}")

        arch = q.get("archetype", "UNKNOWN")
        archetype_counts[arch] = archetype_counts.get(arch, 0) + 1

    # 7. Cards & terms checks
    card_ids = set()
    for card in cards:
        cid = card.get("cardId", "")
        if cid in card_ids:
            errors.append(f"Duplicate cardId: {cid}")
        card_ids.add(cid)
        if card.get("conceptId") not in concept_ids:
            errors.append(f"Card {cid} references unknown conceptId {card.get('conceptId')}")

    stats = {
        "packId": manifest.get("packId"),
        "concepts": len(concept_ids),
        "questions": len(question_ids),
        "cards": len(card_ids),
        "terms": len(terms),
        "sources": len(source_ids),
        "archetypes": archetype_counts,
        "approvalStatus": manifest.get("approvalStatus"),
    }
    return errors, stats


def write_checksums(pack_dir: Path) -> Dict[str, str]:
    checksums: Dict[str, str] = {}
    for p in sorted(pack_dir.rglob("*")):
        if p.is_file() and p.name != "checksums.json":
            rel = p.relative_to(pack_dir).as_posix()
            checksums[rel] = sha256_file(p)
    (pack_dir / "checksums.json").write_text(json.dumps(checksums, indent=2) + "\n", encoding="utf-8")
    return checksums


def verify_checksums(pack_dir: Path) -> List[str]:
    """Verifies an existing checksums.json against every file inside pack_dir."""
    errors: List[str] = []
    cs_path = pack_dir / "checksums.json"
    if not cs_path.exists():
        return [f"Missing checksums.json in {pack_dir}"]
    try:
        recorded = json.loads(cs_path.read_text(encoding="utf-8"))
    except Exception as exc:
        return [f"Invalid checksums.json: {exc}"]
    if not isinstance(recorded, dict) or not recorded:
        return ["checksums.json must be a non-empty JSON object"]
    actual_files = {
        p.relative_to(pack_dir).as_posix(): p
        for p in sorted(pack_dir.rglob("*"))
        if p.is_file() and p.name != "checksums.json"
    }
    for rel, expected_hash in recorded.items():
        if rel not in actual_files:
            errors.append(f"checksums.json entry missing on disk: {rel}")
            continue
        actual_hash = sha256_file(actual_files[rel])
        if actual_hash.lower() != str(expected_hash).lower():
            errors.append(f"SHA-256 mismatch for {rel}: expected {expected_hash}, got {actual_hash}")
    for rel in actual_files:
        if rel not in recorded:
            errors.append(f"Pack file missing from checksums.json: {rel}")
    return errors


def verify_assets_mirror(pack_dir: Path, assets_dir: Path) -> List[str]:
    """Verifies byte-for-byte SHA-256 parity between source pack_dir and Android assets mirror."""
    errors: List[str] = []
    if not assets_dir.is_dir():
        return [f"Assets mirror directory not found: {assets_dir}"]
    src_files = {p.relative_to(pack_dir).as_posix(): p for p in pack_dir.rglob("*") if p.is_file()}
    dst_files = {p.relative_to(assets_dir).as_posix(): p for p in assets_dir.rglob("*") if p.is_file()}
    for rel, sp in sorted(src_files.items()):
        if rel not in dst_files:
            errors.append(f"Assets mirror missing file: {rel}")
            continue
        if sha256_file(sp) != sha256_file(dst_files[rel]):
            errors.append(f"Assets mirror drift detected for {rel}")
    for rel in sorted(dst_files):
        if rel not in src_files:
            errors.append(f"Extra untracked file in assets mirror: {rel}")
    return errors


def validate_exam_registry(path: Path) -> List[str]:
    errors: List[str] = []
    if not path.exists():
        return [f"Missing exam registry: {path}"]
    data = json.loads(path.read_text(encoding="utf-8"))
    ids = set()
    for e in data.get("exams", []):
        eid = e.get("examId", "")
        if not eid or eid in ids:
            errors.append(f"Invalid or duplicate examId: {eid!r}")
        ids.add(eid)
        for req in ("sourceDate", "validFrom", "validUntil", "lastVerifiedAt", "verificationStatus", "staleStatus"):
            if req not in e:
                errors.append(f"Exam {eid} missing metadata field {req}")
        for sec in e.get("sections", []):
            sid = sec.get("sectionId", "?")
            if sec.get("questionCount", 0) <= 0:
                errors.append(f"Exam {eid} section {sid} questionCount must be > 0")
            if sec.get("marksCorrect", 0) <= 0:
                errors.append(f"Exam {eid} section {sid} marksCorrect must be > 0")
            if sec.get("marksIncorrect", 0) > 0:
                errors.append(f"Exam {eid} section {sid} marksIncorrect must be <= 0")
    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate AbhyasCore content packs")
    parser.add_argument("--pack", type=Path, required=True, help="Path to content pack directory")
    parser.add_argument("--registry", type=Path, help="Optional path to exams.json registry")
    parser.add_argument("--production", action="store_true", help="Enforce strict production approval & license gates")
    parser.add_argument("--verify-checksums", action="store_true", help="Verify existing checksums.json matches pack files")
    parser.add_argument("--assets-mirror", type=Path, help="Verify byte-for-byte SHA-256 parity with Android assets mirror")
    parser.add_argument("--write-checksums", action="store_true", help="Generate checksums.json after clean validation")
    args = parser.parse_args()

    errors, stats = validate_pack(args.pack, production=args.production)
    if args.registry:
        errors.extend(validate_exam_registry(args.registry))
    if args.verify_checksums:
        errors.extend(verify_checksums(args.pack))
    if args.assets_mirror:
        errors.extend(verify_assets_mirror(args.pack, args.assets_mirror))

    if errors:
        print(f"VALIDATION FAILED ({len(errors)} error(s)):")
        for err in errors:
            print(f"  - {err}")
        return 1

    if args.write_checksums:
        write_checksums(args.pack)

    print("VALIDATION PASSED")
    print(json.dumps(stats, indent=2))
    return 0


if __name__ == "__main__":
    sys.exit(main())
