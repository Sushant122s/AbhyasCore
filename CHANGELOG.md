# Changelog

All notable changes to `AbhyasCore` are documented in this file.

## [Unreleased — 0.1.0-alpha Hardening] — 2026-12-30

### Added & Fixed (P2-A Engineering Hardening & Repo Hygiene)
- Added `README.md`, `LICENSE` (All Rights Reserved notice), and Android 12+ `app/src/main/res/xml/data_extraction_rules.xml` (`android:dataExtractionRules` wired in `AndroidManifest.xml`).
- Added Android Storage Access Framework (`CreateDocument` / `OpenDocument`) `.json` file export & import to `BackupScreen` (zero broad storage permissions).
- Upgraded `actions/setup-java@v4` → `v5`, expanded CI secret file checks, and added `core/database/schemas/` upload in `.github/workflows/ci.yml`.
- Hardened `.github/workflows/release.yml`: added unit test & lint gate before `production-signed` builds, dynamic `versionCode`/`versionName` extraction, and explicit opt-in GitHub Release publishing.
- Reconciled stale status documents (`CHANGELOG.md`, `docs/PROJECT_EXECUTION_STATUS.md`, `docs/GITHUB_ACCESS_AND_BUILD_STATUS.md`, `docs/REMAINING_WORK_AND_BLOCKERS.md`).

### Added & Fixed (P1 Sprint — `b238582`, `44ffd7e`, `ed521a7`, CI `52797377816`: 54/54 tests)
- Added `BackHandler` in `AbhyasRootApp`, eliminated cold-start Onboarding flash in `MainActivity`, wired `BuildConfig` version metadata and `container.hasTrustedOtaKey`, switched `nowMillis` to live refresh, and wired single-query `prerequisiteIds` into `AdaptiveConceptSnapshot`.
- Added theme-aware `AbhyasTheme.colors` semantic tokens (`success`, `successBg`, `warningBg`, `warningBorder`, `warningText`, `error`, `errorBg`) fixing pastel light surfaces in dark mode across student screens.
- Fixed `HomeScreen` `todayMinutesDone` to sum actual `responseTimeMs`, fixed `ConceptDetailScreen` `TextToSpeech` leak, restored `ExamSelectorScreen` & `PackManagerScreen` verification/hash metadata, and enabled HI/Hinglish option localization in `PracticeSessionScreen`.
- Upgraded `MockSimulatorScreen` & `StudyRepository`: DB-driven section mapping, `ExamEngine.canNavigateToSection()`, `ExamEngine.isRuleStale()` notice, 15s timer checkpointing, real `timeSpentMs` tracking, and structured `MockResultAnalysisDto` JSON.
- Reused singleton `AppContainer.database` in `PackDownloadWorker` and added `versionCode` upgrade check in `BundledContentLoader`.
- Added `.gitattributes` enforcing LF line endings for `content-packs/**` & `app/src/main/assets/**`, regenerated canonical LF `checksums.json` (`sizeBytes = 376855`), and added `--verify-checksums`, `--assets-mirror`, `difficultyLevel` (1..6), and `exams.json` section rule checks to `tools/content_validator.py` & CI.
- Added `StudyRepositoryMockTest`, dark-semantic/metadata Compose UI test, and 3 new validator tests.

### Added & Fixed (P0 Critical & Security Hardening — `1236db1`, `1fe7b19`, CI `52794571007`: 48/48 tests)
- **P0-1 (API 24/25):** Added pure-Kotlin `Api24Compat` replacing `java.util.Base64`, `java.time.LocalDate`, and `java.time.Instant` in main sources + CI static import guard.
- **P0-2 (OTA ECDSA P-256):** Implemented detached canonical envelope `abhyascore-ota-envelope-v1` (`payloadBase64`) in `RemoteOtaClients.kt` & `tools/build_ota_manifest.py` with real P-256 sign→verify round-trip + negative tests.
- **P0-3 (Complete Backup v2):** Expanded `LocalBackupManager` to export, validate, and transactionally restore all 12 student-owned tables with v1 backward compatibility and orphan rollback.
- **P0-4 (Strict SHA-256):** Removed blank SHA-256 bypass in `ResumableFileDownloader`; enforced strict 64-hex validation across downloader, OTA clients, manifest validator, and backup manager.
- Added `ABHYASCORE_P0_FIX_REPORT.md` and `tools/test_ota_manifest.py`.

### Earlier Milestones (`b6630a5` → `a493aec`)
- `a493aec`: Deep source-verified `ABHYASCORE_MASTER_AUDIT.md`.
- `b7ba663`: `CbtSectionLockBar`, `OmrBubbleSheetCard`, `QuestionEngineTest`, `LocalBackupAndDatabaseTest` (`35/35` tests).
- `0ed8ab7`: HTTPS OTA clients, `ResumableFileDownloader`, `PackDownloadWorker`, `tools/build_ota_manifest.py`, `.github/workflows/release.yml` (`29/29` tests).
- `b67d2f3`–`8c30bb5`: Calm Academic Studio v2 UI redesign, `AdaptiveRecommendationEngine`, Robolectric Compose UI tests (`25/25` tests).
- `b6630a5`–`0371ac4`: Initial 6-module Android scaffold, 24 core docs, SSC CGL `DRAFT` vertical slice, validator, CI production rejection gate.
