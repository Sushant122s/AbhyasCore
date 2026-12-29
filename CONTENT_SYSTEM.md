# Content System Architecture

**Last Updated:** 2026-12-29

## 1. Separation of App & Content

- **Base App:** Lean engine, UI, exam registry, and one small bundled **draft** demo pack.
- **Modular Optional Packs:** Independently versioned packages supporting 1 GB+ aggregate content across:
  - Examination configuration packs (`exam_config`)
  - Subject packs (`subject`)
  - Chapter packs (`chapter`)
  - Language packs (`language`)
  - Diagram & media packs (`media`)
  - Question packs (`questions`)

## 2. Pack Structure

```
<pack_id>/
  manifest.json      # Pack metadata, compatibility, counts, dependencies, signature envelope
  checksums.json     # Per-file SHA-256 map
  concepts.json      # Learning concepts, prerequisites, traps, analogies, recap, diagram specs
  questions.json     # Original questions, stable option IDs, option-by-option explanations
  cards.json         # Flashcards, formulas, exceptions, examiner traps
  terminology.json   # English / Hindi / Hinglish glossary entries
  sources.json       # Source & copyright/license metadata
  diagrams/          # Optional original SVG/WebP/PNG assets
```

For very large packs (100 MB+), the reader architecture also supports pre-indexed SQLite pack files (`content.sqlite`) in Phase 8+ expansion without changing domain models.

## 3. Deterministic Validation & Packaging Tool

`tools/content_validator.py` (zero external dependencies, Python 3.13) runs locally and in CI to verify:
- Required fields & schema types
- Unique stable IDs
- Valid concept/exam/source cross-references
- Valid `correctOptionId` and explanation for **every** incorrect option
- Duplicate detection via normalized fingerprints
- Exact arithmetic verification for numerical questions declaring `verificationExpr`
- Approval-state & license-status gates (`--production` mode rejects `DRAFT`, `EXPERT_REVIEW_PENDING`, `UNRESOLVED_BLOCKED`)
- Deterministic SHA-256 checksum & manifest generation

## 4. Bundled Demo Pack (Vertical Slice)

- **Path:** `content-packs/ssc-cgl-vertical-slice/` (also mirrored in `app/src/main/assets/packs/ssc-cgl-vertical-slice/` for offline first launch)
- **Status:** `DRAFT` / `DEMO` — **NOT** expert-reviewed. Clearly labeled inside the app UI.
- **Executable code in packs:** Strictly **forbidden**. Validator rejects `.dex`, `.jar`, `.so`, `.sh`, `.py`, `.js`, `.apk` inside packs.
