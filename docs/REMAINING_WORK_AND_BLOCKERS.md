# Remaining Work & Blockers — AbhyasCore

**Last Updated:** 2026-12-29

## 1. Blockers Requiring Founder / External Action

| ID | Blocker | Type | Required Action |
| :--- | :--- | :--- | :--- |
| B-01 | **ChatGPT GitHub App Access** | Owner Permission | In GitHub Settings → Applications → Installed GitHub Apps → ChatGPT/OpenAI → Configure → grant access to **`Sushant122s/AbhyasCore`** (keep repo **PRIVATE**). |
| B-02 | **Permanent Release Signing Keystore** | Security / Credentials | Generate offline per `SIGNING_SETUP_GUIDE.md`; add `ANDROID_KEYSTORE_*` to GitHub Actions Secrets only when ready for signed release testing. Never commit keys or paste into chat. |
| B-03 | **OTA Manifest Signing Keypair & Static HTTPS Hosting** | Security / Infra | Generate separate ECDSA P-256 keypair offline; embed public key with `keyId`; select free/approved static HTTPS host before enabling live remote OTA checks. |
| B-04 | **Subject-Expert Review of Draft Content** | Content Quality | All `24` concepts and `160` questions are `DRAFT` / `PENDING`. Engage qualified subject experts before promoting any item through `EXPERT_REVIEWED` → `APPROVED`. |
| B-05 | **Physical Android Device Testing** | QA | Download `abhyascore-debug-apk` (`18120257540`) from CI run `52460521502`, install on Android phone, test Airplane Mode, mock timer/kill recovery, Hindi/Hinglish switching, backup/restore, and report issues. |
| B-06 | **Legal & Trademark Review** | Legal | Review India DPDP Act 2023 / Rules 2025 (child consent May 2027), Copyright Act 1957, and trademark clearance for `AbhyasCore` before public launch. |

## 2. Engineering Roadmap — Next Safe Autonomous Work

1. **Lint Warning Cleanup:** Inspect and resolve actionable warnings among the `56` non-error lint warnings reported in `lint-results-debug.xml` (e.g., `setup-java@v5` deprecation notice, `Locale` / Compose hygiene).
2. **Deeper Unit & DB Tests:** Add unit tests for `QuestionEngine` adaptive modes, `LocalBackupManager` checksum mismatch/merge safety, `StudyRepository` attempt/mastery persistence, and Room schema migration tests.
3. **Exam-Specific Simulator Behavior:** Complete strict **sectional timer lock & auto-advance** UI inside `MockSimulatorScreen` for `SSC CGL Tier-I` (4×15 min locked CBT) plus an explicit **OMR bubble-sheet view** toggle for `NEET UG` (`OMR` format).
4. **Full Resumable Download Worker:** Wire WorkManager `PackDownloadWorker` with HTTP `Range` resume, Wi-Fi-only constraint check, SHA-256 verification, and `SafePackUnpacker` atomic promotion + rollback test harness.
5. **Expand Registry Verification & Future Content Packs:** Verify official exam notices for remaining 19 examinations (JEE Main/Advanced, CUET UG/PG, SSC CHSL/MTS/GD, IBPS/SBI, RRB, NDA/CDS, CTET/State TET, BPSC/BSSC) and author original packs gradually behind the `--production` gate.
6. **Hindi & Hinglish Full Prose Translation:** Complete full Hindi/Hinglish translations of concepts and questions with independent language review tracking.
