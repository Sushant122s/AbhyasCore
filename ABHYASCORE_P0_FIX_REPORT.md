# ABHYASCORE — P0 Critical Bug Fix & Security Hardening Report

**Repository:** `https://github.com/Sushant122s/AbhyasCore`
**Branch:** `main`
**Baseline Audit Commit:** `a493aec` (`ABHYASCORE_MASTER_AUDIT.md`)
**P0 Fix Commit:** `1236db1` (`1236db1978a4b3a655af3f478b7c2fff7b701905`)
**GitHub Actions CI Run:** `52794571007` — `https://github.com/Sushant122s/AbhyasCore/actions/runs/52794571007` (**SUCCESS**)
**Verification Scope:** Cloud CI (`ubuntu-latest`, Python 3.12, Temurin JDK 17, Gradle 8.11.1). No local Gradle build was run. No physical Android device or API 24/25 emulator runtime test was executed.

---

## Executive Summary

| ID | Issue | Status | Automated Verification |
|---|---|---|---|
| **P0-1** | Android API 24/25 compatibility (`java.util.Base64`, `java.time.LocalDate`, `java.time.Instant`) | **VERIFIED** | `Api24CompatTest` (4/4), CI static import guard PASS, Debug + Unsigned Release APK built |
| **P0-2** | OTA ECDSA P-256 signature verification (self-referential payload) | **VERIFIED** | `RemoteOtaClientsTest` (4/4, real P-256 round-trip + negative cases), `test_ota_manifest.py` (4/4), fail-closed |
| **P0-3** | Complete Backup & Restore (all 12 student-owned tables) | **VERIFIED** | `LocalBackupAndDatabaseTest` (4/4, Robolectric Room v2 full round-trip, v1 compat, rollback on orphan) |
| **P0-4** | Strict SHA-256 validation & mandatory download verification | **VERIFIED** | `ResumableFileDownloaderTest` (3/3), `Api24CompatTest`, `RemoteOtaClientsTest`, `LocalBackupAndDatabaseTest` |

**Note on release readiness:** This commit fixes the four P0 engineering/security defects only. It does **not** make AbhyasCore production-ready. Production signing keystore, pinned production ECDSA P-256 OTA public key, HTTPS OTA host, expert-reviewed content, and physical device testing remain open blockers.

---

## CI Verification Summary (Run `52794571007`)

- **Job 1 — `Content Schema & Math Validation` (`163416253664`):** SUCCESS (11s)
  - `python -m unittest discover -s tools -p 'test_*.py' -v`: **Ran 9 tests in 0.161s — OK** (0 failures)
  - SSC CGL draft pack & exam registry validation: PASS
  - Production-content rejection gate (`--production`): `VALIDATION FAILED (185 error(s))` → **PASS: Production gate correctly rejected DRAFT/unreviewed pack.**
- **Job 2 — `Unit Tests, Lint & APK Build` (`163416542914`):** SUCCESS (4m55s)
  - Signing secret file check: PASS (0 `.jks` / `.keystore` / `signing.properties` committed)
  - API 26+ import guard (`*/src/main */*/src/main`): **`PASS: No API 26+ java.util.Base64 or java.time imports in main sources.`**
  - JVM / Robolectric unit tests: **39/39 passed (0 failures, 0 ignored)**
    - `:core:common:test`: **4/4**
    - `:domain:engines:test`: **15/15**
    - `:core:content:testDebugUnitTest`: **10/10**
    - `:app:testDebugUnitTest`: **10/10**
  - Android Lint (`lint-results-debug.xml`): **0 errors, 52 warnings** (unchanged baseline warning count)
  - Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
    - SHA-256: `5c2ca6305c00841e7bb78a9868f1241cd794c87a48e396d2df9ceb5b2d0097e7`
  - Unsigned Release APK: `app/build/outputs/apk/release/app-release-unsigned.apk`
    - SHA-256: `9f6dbb8732f3fc9b036127dddbac8bf32cdc8e971860287a9fbad591e2690656`
- **Total Automated Tests (Python + JVM/Robolectric):** **48/48 passed (0 failures, 0 ignored)**

---

## P0-1: Android API 24/25 Compatibility

- **Status:** **VERIFIED** (source, unit tests, static CI guard, and Android compilation green; runtime execution on physical API 24/25 device remains NOT RUN).
- **Original defect & root cause:** The project declares `minSdk = 24` without core library desugaring, yet three main-source files imported API 26+ JDK classes (`java.util.Base64`, `java.time.LocalDate`, `java.time.format.DateTimeParseException`, and `java.time.Instant`). Calling those code paths on Android 7.0/7.1 (API 24/25) throws `NoClassDefFoundError` at runtime.
- **Files & functions changed:**
  - **Added** `core/common/src/main/kotlin/in/abhyascore/core/common/Api24Compat.kt`: `decodeBase64Strict`, `encodeBase64`, `parseIsoDateToEpochDay`, `parseIsoInstantMillis`, `isValidSha256Hex`, `normalizeSha256Hex`.
  - **Modified** `domain/engines/src/main/kotlin/in/abhyascore/domain/engines/ExamEngine.kt`: replaced `java.time.LocalDate` / `DateTimeParseException` with `Api24Compat.parseIsoDateToEpochDay`.
  - **Modified** `domain/engines/src/main/kotlin/in/abhyascore/domain/engines/PackManifestValidator.kt`: replaced `java.time.Instant` with `Api24Compat.parseIsoInstantMillis`; added `requireSha256: Boolean = false`.
  - **Modified** `core/content/src/main/kotlin/in/abhyascore/core/content/SafePackUnpacker.kt`: replaced `java.util.Base64` with `Api24Compat.decodeBase64Strict` and added blank `keyId` / `signatureBase64` fail-closed check in `PinnedEcdsaSignatureVerifier.verify`.
  - **Modified** `.github/workflows/ci.yml`: added `Check no API 26+ java.time or java.util.Base64 imports in main sources (minSdk 24)`.
- **Exact implementation:** Implemented pure-Kotlin RFC-4648 strict Base64 encode/decode (rejects bad length, invalid characters, misplaced padding; allows ASCII line whitespace), Howard Hinnant proleptic Gregorian `daysFromCivil` ISO date parser (strict leap-year validation), and ISO-8601 instant parser supporting `Z` and `±HH:MM` offsets. Pure Kotlin was chosen over `coreLibraryDesugaring` because `desugar_jdk_libs` does not provide `java.util.Base64`, and pure Kotlin adds zero desugaring/APK overhead while behaving identically on API 24–36 and plain JVM tests.
- **Tests added & results (CI `52794571007`):**
  - `Api24CompatTest.base64RoundTripAndRejectsMalformedInputs` — PASSED (`0.032s`)
  - `Api24CompatTest.isoDateParsingHandlesLeapYearsAndInvalidDates` — PASSED (`0.015s`)
  - `Api24CompatTest.isoInstantParsingSupportsUtcAndOffsetsAndRejectsInvalid` — PASSED (`0s`)
  - `Api24CompatTest.strictSha256ValidationAcceptsOnly64HexChars` — PASSED (`0.008s`)
- **CI guard result:** `PASS: No API 26+ java.util.Base64 or java.time imports in main sources.`
- **Remaining limitations:**
  - The CI grep guard inspects `import` statements (`^\s*import\s+(java\.util\.Base64|java\.time\.)`) rather than fully qualified inline references; full API-level bytecode verification via an API 24/25 emulator or physical device is NOT RUN.

---

## P0-2: OTA ECDSA P-256 Signature Verification

- **Status:** **VERIFIED** (cryptographic envelope design, fail-closed verification, real P-256 round-trip, negative tests, and Python builder tests all green in CI).
- **Original defect & root cause:** `RemoteContentCatalog` previously embedded `signatureKeyId` and `signatureBase64` inside the same JSON object that verification checked, creating a self-referential signing problem and cross-language JSON canonicalization drift between Python/OpenSSL and Kotlin `kotlinx.serialization`.
- **Files & functions changed:**
  - **Modified** `core/content/src/main/kotlin/in/abhyascore/core/content/RemoteOtaClients.kt`:
    - Added `OTA_ENVELOPE_SCHEMA_V1 = "abhyascore-ota-envelope-v1"` and `SignedContentCatalogEnvelope(schema, payloadBase64, signatureKeyId, signatureBase64)`.
    - Removed `signatureKeyId` and `signatureBase64` from inner `RemoteContentCatalog`.
    - Replaced `verifyCatalogJson(...)` with `RemoteContentManifestClient.verifyCatalogEnvelopeJson(...)`.
    - Wired `requireSha256 = true` into `PackManifestValidator.validate(...)`.
  - **Modified** `tools/build_ota_manifest.py`:
    - Added `OTA_ENVELOPE_SCHEMA_V1`, `build_catalog_payload(...)` (no signature fields), and `build_unsigned_envelope(...)`.
    - `content-catalog` now writes deterministic canonical UTF-8 JSON bytes (`sort_keys=True, separators=(",", ":"), ensure_ascii=False`) to `--out`, and an optional unsigned `abhyascore-ota-envelope-v1` wrapper to `--envelope-out`.
  - **Modified** `core/content/src/test/kotlin/in/abhyascore/core/content/RemoteOtaClientsTest.kt`.
  - **Added** `tools/test_ota_manifest.py`.
- **Exact implementation:**
  1. Verifier parses only the outer `SignedContentCatalogEnvelope` and requires `schema == "abhyascore-ota-envelope-v1"`, non-blank `payloadBase64`, non-blank `signatureKeyId`, and non-blank `signatureBase64`.
  2. Exact signed bytes are decoded from `payloadBase64` via `Api24Compat.decodeBase64Strict`.
  3. `signatureVerifier.verify(payloadBytes, signatureKeyId, signatureBase64)` executes `SHA256withECDSA` over those exact raw bytes **before** parsing the inner `RemoteContentCatalog` JSON.
  4. Missing key, unknown `keyId`, invalid Base64, invalid signature, legacy unsigned JSON, expired `expiresAt`, non-HTTPS `downloadUrl`, downgrade, or blank pack `sha256` all fail closed.
  5. No private keys, production public keys, or fake credentials were added anywhere in the repo.
- **Tests added & results (CI `52794571007`):**
  - `RemoteOtaClientsTest.realEcdsaP256SignAndVerifyRoundTripSucceedsAndBlocksDowngrade` — PASSED (`0.291s`, uses real ephemeral `secp256r1` `KeyPairGenerator`)
  - `RemoteOtaClientsTest.realEcdsaRejectsTamperedPayloadWrongKeyInvalidSigMissingSigAndExpired` — PASSED (`0.091s`, covers 8 negative cases: 1-byte tampered payload, wrong key, corrupted signature bytes, missing signature, unknown `keyId`, legacy raw unsigned JSON, expired catalog, blank pack `sha256`)
  - `RemoteOtaClientsTest.rejectsNonHttpsAndBlankUrls` — PASSED (`0s`)
  - `OtaManifestBuilderTests.test_catalog_payload_contains_no_signature_fields_and_envelope_wraps_exact_bytes` — PASSED
  - `OtaManifestBuilderTests.test_catalog_payload_rejects_non_https_download_url` — PASSED
  - `OtaManifestBuilderTests.test_cli_blocks_draft_pack_without_allow_draft` — PASSED
  - `OtaManifestBuilderTests.test_cli_allow_draft_emits_canonical_payload_and_envelope` — PASSED
- **Remaining limitations:**
  - Production ECDSA P-256 keypair generation/pinning and hosting an HTTPS OTA endpoint remain founder/ops blockers (keys are intentionally unconfigured, so production OTA stays fail-closed).
  - `verifyCatalogEnvelopeJson` validates the **outer catalog envelope** signature (`requireSignature = false` on individual inner `PackManifest` entries, which are already authenticated by the signed catalog + mandatory 64-hex `sha256`).
  - `tools/build_ota_manifest.py` emits unsigned canonical templates; offline OpenSSL signing and key rotation automation are documented but not scripted against live keys.

---

## P0-3: Complete Backup & Restore (All 12 Student-Owned Tables)

- **Status:** **VERIFIED** (Robolectric Room round-trip, v1 backward compatibility, deduplication, and atomic rejection verified in CI; SAF file picker UI remains a P1 follow-up).
- **Original defect & root cause:** `LocalBackupManager` previously counted `mistakes`, `revision_schedules`, and `content_disputes` in metadata but exported and restored only 3 tables (`attempts`, `bookmarks`, `notes`), silently dropping 9 student-owned tables (`local_profiles`, `mistakes`, `concept_progress`, `revision_schedules`, `revision_history`, `test_sessions`, `test_questions`, `test_results`, `content_disputes`).
- **Files & functions changed:**
  - **Modified** `core/database/src/main/kotlin/in/abhyascore/core/database/dao/Daos.kt`: added `getAllTestSessions`, `getAllTestQuestionsForProfile` (`INNER JOIN test_sessions`), `getAllTestResults`, `clearTestQuestionsForProfile`, and `clearProfile`.
  - **Modified** `core/database/src/main/kotlin/in/abhyascore/core/database/LocalBackupManager.kt`: upgraded to `CURRENT_BACKUP_SCHEMA_VERSION = 2` with `@Serializable` DTOs covering all 12 student-owned tables, preserved exact legacy v1 checksum verification via `BackupPayloadV1` / `BackupEnvelopeV1`, added strict `Api24Compat.normalizeSha256Hex` validation, added orphan `test_questions` check before opening transaction, and restored all 12 tables in dependency order inside a single `database.withTransaction { ... }`.
  - **Modified** `app/src/test/kotlin/in/abhyascore/app/data/LocalBackupAndDatabaseTest.kt`.
  - **Modified** `BACKUP_AND_RECOVERY_PLAN.md`.
- **Table coverage:**
  - **Included (12):** `local_profiles`, `attempts` (append-only `IGNORE`), `bookmarks`, `notes`, `mistakes`, `concept_progress`, `revision_schedules`, `revision_history` (append-only `IGNORE`), `test_sessions`, `test_questions`, `test_results`, `content_disputes`.
  - **Explicitly excluded (2 transient device-local tables):** `download_tasks` (filesystem paths & active download status), `update_history` (device-local audit log), plus replaceable Zone 1 content packs.
- **Tests added & results (CI `52794571007`):**
  - `LocalBackupAndDatabaseTest.backupV2ExportsValidatesAndRestoresAllTwelveStudentTables` — PASSED (`7.504s`; seeds all 12 tables, validates SHA-256, rejects tampered payload, clears all 12 tables, restores all 12 tables with intact relationships/IDs, re-restores verifying no duplicate `attempts`, `revision_history`, or `test_questions`)
  - `LocalBackupAndDatabaseTest.backupRejectsOrphanedTestQuestionsAndMalformedSha256WithoutPartialWrite` — PASSED (`0.062s`; confirms 0 rows written on failure and rejects blank/non-hex SHA-256)
  - `LocalBackupAndDatabaseTest.legacySchemaV1BackupStillValidatesAndRestores` — PASSED (`0.129s`)
  - `LocalBackupAndDatabaseTest.contentUpsertDoesNotDeleteStudentProgress` — PASSED (`0.075s`)
- **Remaining limitations:**
  - Backup UI still operates on JSON text rather than Android Storage Access Framework (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`) file picking and optional encrypted archive export (tracked as P1).

---

## P0-4: Strict SHA-256 Validation

- **Status:** **VERIFIED** (all validation paths and corrupt-file deletion paths verified via automated unit tests in CI; live remote HTTP Range download test against an external HTTPS host is NOT RUN).
- **Original defect & root cause:** `ResumableFileDownloader.downloadWithVerify` previously skipped SHA-256 verification when `expectedSha256` was blank, `RemoteAppReleaseClient.parseReleaseJson` only checked `apkSha256.length != 64` (accepting non-hex strings like `"z".repeat(64)`), and `PackManifestValidator` did not enforce `sha256` format for remote packs.
- **Files & functions changed:**
  - **Added** `Api24Compat.isValidSha256Hex` and `Api24Compat.normalizeSha256Hex` (`Regex("^[0-9a-fA-F]{64}$")` after `trim()`).
  - **Modified** `core/content/src/main/kotlin/in/abhyascore/core/content/RemoteOtaClients.kt`:
    - `ResumableFileDownloader`: added `validateExpectedSha256` and `finalizeVerifiedDownload`; removed the blank-SHA-256 bypass; rejects missing/blank/short/long/non-hex hashes before opening any HTTP connection and deletes staging `.part` files on mismatch or invalid expected hash.
    - `RemoteAppReleaseClient.parseReleaseJson`: now uses `Api24Compat.isValidSha256Hex`.
    - `RemoteContentManifestClient.verifyCatalogEnvelopeJson`: now passes `requireSha256 = true` to `PackManifestValidator.validate`.
  - **Modified** `domain/engines/src/main/kotlin/in/abhyascore/domain/engines/PackManifestValidator.kt`: rejects missing/malformed `manifest.sha256` whenever `requireSha256 = true`.
  - **Modified** `core/database/src/main/kotlin/in/abhyascore/core/database/LocalBackupManager.kt`: validates backup envelope `sha256` via `Api24Compat.normalizeSha256Hex`.
  - **Added** `core/content/src/test/kotlin/in/abhyascore/core/content/ResumableFileDownloaderTest.kt`.
- **Tests added & results (CI `52794571007`):**
  - `ResumableFileDownloaderTest.finalizeAcceptsValidSha256AndMovesFile` — PASSED (`0.006s`, verifies uppercase hex normalization)
  - `ResumableFileDownloaderTest.finalizeDeletesCorruptFileOnShaMismatch` — PASSED (`0.003s`, verifies `.part` deleted & final file not created)
  - `ResumableFileDownloaderTest.rejectsBlankShortLongAndNonHexSha256AndDeletesStagingFile` — PASSED (`0.153s`, covers blank, whitespace, short, 63-char, 65-char, non-hex, newline-padded; confirms rejection before network I/O and deletion of staging `.part`)
  - `RemoteOtaClientsTest.appReleaseClientRejectsBlankMalformedNonHexShaAndChecksVersions` — PASSED (`0.082s`)
  - `Api24CompatTest.strictSha256ValidationAcceptsOnly64HexChars` — PASSED (`0.008s`)
- **Remaining limitations:**
  - End-to-end live HTTPS `Range` resume download verification against a real server was not executed (no live OTA server configured yet).

---

## Remaining Open Blockers (Outside P0 Scope)

1. **Production Android signing keystore:** Not configured (`0` GitHub Actions secrets); release artifact is `app-release-unsigned.apk`.
2. **Production OTA ECDSA P-256 keypair & HTTPS hosting:** Not configured; `RemoteContentManifestClient` remains strictly fail-closed.
3. **Content review & licensing:** `ssc-cgl-vertical-slice` remains `DRAFT` and is correctly blocked by `--production` validation (`185` production gate errors).
4. **Physical device / API 24–25 runtime testing:** Not yet executed.
5. **P1/P2 audit items from `ABHYASCORE_MASTER_AUDIT.md`:** SAF document picker for backups, encrypted backup option, warning cleanup (`52` lint warnings), and GitHub Actions Node 24 action upgrades (`actions/checkout`, `actions/setup-java`, `actions/setup-python`, `actions/upload-artifact`).
