# Changelog

All notable changes to `AbhyasCore` are documented in this file.

## [0.1.0-alpha] — 2026-12-29 (Phase 0–8 Initial Foundation & Vertical Slice)

### Added
- Baseline audit documents (`BASELINE_AUDIT.md`, `BASELINE_FEATURE_MATRIX.md`, `BASELINE_ARCHITECTURE_REPORT.md`, `BASELINE_TEST_REPORT.md`, `BASELINE_RISK_REGISTER.md`).
- Full project documentation suite (24 core documents + ADRs + `SIGNING_SETUP_GUIDE.md` + `docs/reports/`).
- Multi-module Android scaffold (`:core:common`, `:domain:engines`, `:core:database`, `:core:content`, `:core:designsystem`, `:app`) targeting Android 16 (API 36) / `minSdk 24` with Gradle `8.11.1`, AGP `8.9.1`, Kotlin `2.1.20`, Compose BOM `2025.05.00`, Room `2.7.2`, Navigation Compose `2.8.9`, DataStore `1.1.4`, WorkManager `2.10.0`.
- Pure JVM domain engines (`ExamEngine`, `QuestionEngine`, `MasteryEngine`, `RevisionEngine`, `MistakeClassifier`, `PackManifestValidator`, `ContentQualityGate`, `SearchNormalizer`) + JUnit 4 test suites.
- Two-zone Room database separating published content from student-owned progress (append-only `attempts` and `revision_history`), plus safe transactional JSON backup/restore.
- Content pack reader, SHA-256 + fail-closed signature verifier, Zip Slip & forbidden-extension guard, staging/atomic installer with rollback, and AI-provider-independent `ContentDraftProvider` interface.
- Extensible exam registry (`exams.json`) covering 21 Indian competitive examinations with staleness metadata.
- Original **DRAFT** SSC CGL Tier-I vertical slice pack (24 concepts, 160 original multi-archetype questions, option-by-option explanations, traps, flashcards, formulas, exceptions, terminology, diagram specs).
- Zero-dependency Python CLI validator/packager (`tools/content_validator.py`) and unit tests (`tools/test_content_validator.py`).
- GitHub Actions CI workflow (`.github/workflows/ci.yml`) for content validation, JVM tests, Android Lint, debug APK, and unsigned release APK + SHA-256 checksums.

### Pending / Blocked
- GitHub remote creation & cloud CI execution awaiting explicit founder approval.
- Permanent offline Android release keystore & OTA manifest signing keypair.
- Qualified subject-expert review of all draft content items.
- Physical Android device verification.
