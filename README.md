# AbhyasCore

Offline-first, privacy-first Android self-study and question-mastery platform for Indian competitive examinations.

> **Status:** Early Engineering Alpha (`0.1.0-alpha`). **Not production-ready.** All bundled learning content (`ssc-cgl-vertical-slice`) is explicitly labelled `DRAFT` and blocked by the production validation gate until qualified subject-expert review and licensing clearance are completed.

## Core Learning Cycle

`LEARN → RECALL → PRACTISE → DIAGNOSE → REVISE → RETEST → MEASURE MASTERY`

- Zero mandatory accounts, ads, trackers, or paid AI APIs required for core offline learning.
- Two-zone Room database separating replaceable published content packs (13 tables) from student-owned progress and history (14 tables).
- Versioned exam registry (`exams.json`) supporting 21 Indian competitive exams (SSC, Banking, Railway, Defence, Medical, Engineering, University, Teaching, State PSC). Only `ssc_cgl_t1` currently includes a draft vertical-slice pack.

## Repository Structure

| Module / Path | Purpose |
| :--- | :--- |
| `:core:common` | Pure Kotlin enums, `AppResult`, `PackModels`, `AppStrings`, `Api24Compat` (API 24-safe Base64, ISO date/instant, strict SHA-256) |
| `:domain:engines` | Pure Kotlin engines: `ExamEngine`, `QuestionEngine`, `MasteryEngine`, `RevisionEngine`, `MistakeClassifier`, `AdaptiveRecommendationEngine`, `PackManifestValidator`, `ContentQualityGate`, `SearchNormalizer` |
| `:core:database` | Room `2.7.2` database (27 entities), DAOs, `LocalBackupManager` (schema v2 covering all 12 student-owned tables with v1 compatibility) |
| `:core:content` | `BundledContentLoader`, `SafePackUnpacker`, `PinnedEcdsaSignatureVerifier`, `RemoteContentManifestClient` (`abhyascore-ota-envelope-v1`), `RemoteAppReleaseClient`, `ResumableFileDownloader` |
| `:core:designsystem` | Material 3 "Calm Academic Studio" light/dark theme (`AbhyasTheme.colors` semantic tokens) and reusable components |
| `:app` | Jetpack Compose student application (24 routes + onboarding), `StudyRepository`, `PreferencesStore`, `PackDownloadWorker` |
| `content-packs/` | Source JSON exam registry and `ssc-cgl-vertical-slice` draft pack (mirrored byte-for-byte with LF endings into `app/src/main/assets/`) |
| `tools/` | Zero-dependency Python content validator, deterministic vertical-slice generator, canonical OTA manifest builder, and unit tests |

## Key Engineering Reports & Docs

- [ABHYASCORE_MASTER_AUDIT.md](ABHYASCORE_MASTER_AUDIT.md) — Deep source-level baseline audit
- [ABHYASCORE_P0_FIX_REPORT.md](ABHYASCORE_P0_FIX_REPORT.md) — Verified P0 security & compatibility fixes (CI run `52794571007`)
- [COMPLETE_ARCHITECTURE.md](COMPLETE_ARCHITECTURE.md) — Clean Architecture & module boundaries
- [BACKUP_AND_RECOVERY_PLAN.md](BACKUP_AND_RECOVERY_PLAN.md) — Local SHA-256 backup schema v2 & atomic restore
- [SIGNING_SETUP_GUIDE.md](SIGNING_SETUP_GUIDE.md) — Offline Android keystore & OTA keypair setup (never commit keys)
- [docs/PROJECT_EXECUTION_STATUS.md](docs/PROJECT_EXECUTION_STATUS.md) — Honest verification matrix
- [docs/REMAINING_WORK_AND_BLOCKERS.md](docs/REMAINING_WORK_AND_BLOCKERS.md) — Open blockers & roadmap

## Running Checks

### Local (zero heavy SDK needed)
```bash
python -m unittest discover -s tools -p 'test_*.py' -v
python tools/content_validator.py \
  --pack content-packs/ssc-cgl-vertical-slice \
  --registry content-packs/exam-registry/exams.json \
  --verify-checksums \
  --assets-mirror app/src/main/assets/packs/ssc-cgl-vertical-slice
```

### Cloud CI (Android build, tests, lint & APKs)
GitHub Actions workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs on every push to `main`:
- Content validator unit tests, checksums, Android assets mirror parity, and DRAFT production-rejection gate
- Secret-file & API 26+ import guards (`minSdk = 24`)
- JVM & Robolectric unit/Compose tests across all modules
- Android Lint (`abortOnError = true`)
- Debug APK and unsigned Release APK builds + SHA-256 checksums

## Remaining Production Blockers

- Offline permanent Android signing keystore (`app-release-unsigned.apk` only)
- Offline ECDSA P-256 OTA keypair & static HTTPS hosting (OTA remains fail-closed)
- Qualified subject-expert review & Hindi/Hinglish prose translations for draft content
- Physical Android device / API 24–25 runtime testing
- Legal/DPDP compliance review prior to public launch
