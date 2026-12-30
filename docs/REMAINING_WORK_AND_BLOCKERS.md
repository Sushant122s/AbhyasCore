# Remaining Work & Blockers — AbhyasCore

**Last Updated:** 2026-12-30

## 1. Blockers Requiring Founder / External Action

| ID | Blocker | Type | Required Action |
| :--- | :--- | :--- | :--- |
| B-01 | **Permanent Release Signing Keystore** | Security / Credentials | Generate offline per `SIGNING_SETUP_GUIDE.md`; add `ANDROID_KEYSTORE_*` to GitHub Actions Secrets only when ready for signed release testing. Never commit keys or paste into chat. |
| B-02 | **OTA Manifest Signing Keypair & Static HTTPS Hosting** | Security / Infra | Generate separate ECDSA P-256 keypair offline; pin public key with `keyId` in `AppContainer.kt`; choose static HTTPS host before enabling live remote OTA checks. |
| B-03 | **Subject-Expert Review of Draft Content** | Content Quality | All `24` concepts and `160` questions are `DRAFT` / `PENDING`. Engage qualified subject experts before promoting any item through `EXPERT_REVIEWED` → `APPROVED`. |
| B-04 | **Physical Android Device Testing (API 24–36)** | QA | Install latest `abhyascore-debug-apk`, test Airplane Mode, API 24/25 compatibility, mock timer/kill recovery, Hindi/Hinglish switching, SAF backup export/import, and TalkBack accessibility. |
| B-05 | **Legal & Trademark Review** | Legal | Review India DPDP Act 2023 / Rules 2025, Copyright Act 1957, open-source vs proprietary license choice (`LICENSE`), and trademark clearance for `AbhyasCore` before public launch. |

## 2. Engineering Backlog — Next Safe Autonomous Work

1. **Full `PackDownloadWorker` Promote & Room Import Flow:** Wire enqueue/cancel/retry buttons inside `UpdateCentreScreen` & `PackManagerScreen`, verify manifest signature inside worker, call `SafePackUnpacker.promoteAtomically()`, and import unpacked JSON into Zone 1 tables.
2. **Commit Room `1.json` Schema Snapshot & Migration Tests:** Retrieve `core/database/schemas/` from CI artifact, commit `1.json`, and add automated Room migration tests.
3. **Encrypted Backup Option:** Optional passphrase-encrypted local backup envelope built on `LocalBackupManager` schema v2.
4. **R8 / ProGuard Hardening:** Test `isMinifyEnabled = true` and `isShrinkResources = true` on `release` in CI with verified keep rules; evaluate removing unused `navigation-compose` / `lifecycle-viewmodel-compose` dependencies or adopting them.
5. **Large-Pack Search Scale (1 GB+):** Replace in-memory `getAllConcepts()` / `getAllQuestions()` search scans with SQLite FTS4/FTS5 or paginated queries.
6. **Lint Warning Reduction:** Clean up remaining `GradleDependency` / `AndroidGradlePluginVersion` warnings (currently `51`–`52` non-error warnings after Android 12+ `data_extraction_rules.xml`).
7. **Content Quality & Localization Expansion:** Add Hindi/Hinglish prose for all 160 questions & 96 cards, balance option `D`, add Level 5–6 and missing 6 archetypes, tag high-risk Polity/constitutional questions, and verify remaining 19 exams in `exams.json`.
