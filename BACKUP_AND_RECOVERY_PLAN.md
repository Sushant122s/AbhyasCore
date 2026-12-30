# Backup & Recovery Plan

**Last Updated:** 2026-12-30

## 1. Student-Owned Local Backup (Zero Cloud Account Needed)

Implemented via `LocalBackupManager` (`core/database/src/main/kotlin/in/abhyascore/core/database/LocalBackupManager.kt`) using deterministic JSON envelopes (strictly local, zero cloud account or broad storage permission required):

- **Current schema version:** `backupSchemaVersion = 2` (backward-compatible restore support for legacy `backupSchemaVersion = 1` 3-table backups).
- **Included tables (all 12 student-owned learning & record tables):**
  1. `local_profiles`
  2. `attempts` (append-only, deduplicated by `attempt_id` using `OnConflictStrategy.IGNORE`)
  3. `bookmarks`
  4. `notes`
  5. `mistakes`
  6. `concept_progress`
  7. `revision_schedules`
  8. `revision_history` (append-only, deduplicated by `history_id` using `OnConflictStrategy.IGNORE`)
  9. `test_sessions`
  10. `test_questions` (scoped by `INNER JOIN test_sessions` for `profile_id`)
  11. `test_results`
  12. `content_disputes`
- **Excluded tables:**
  - Replaceable Zone 1 published content packs (users can re-download packs anytime).
  - Transient device-local tables: `download_tasks` (holds device-specific file paths and active download status) and `update_history` (device-local install/update audit log).
- **Integrity envelope:** `{ "backupSchemaVersion": 2, "exportedAtMillis": 1700000000000, "sha256": "<64 lowercase hex>", "payload": { ... } }`.
  - Checksum validation is strict (`Api24Compat.normalizeSha256Hex`): missing, blank, malformed, or mismatched hashes are rejected before any database writes occur.

## 2. Safe Restore Sequence

1. Parse envelope version (`1` or `2`).
2. Validate strict 64-hex `sha256` against the serialized payload (`BackupPayloadV1` for schema v1 so default v2 fields never skew legacy hashes; `BackupPayload` for schema v2).
3. Parse and validate **all** serialized table arrays in memory **before** opening a write transaction. Reject orphaned `test_questions` whose `session_id` is absent from `test_sessions`.
4. Execute restore inside a single Room `database.withTransaction { ... }` in dependency-safe order (`local_profiles` → `attempts` → `bookmarks` → `notes` → `mistakes` → `concept_progress` → `revision_schedules` → `revision_history` → `test_sessions` → `test_questions` → `test_results` → `content_disputes`).
5. Preserve stable IDs and avoid duplicating append-only rows (`attempts`, `revision_history`).
6. If any validation or SQL error occurs, roll back atomically so existing student data remains untouched.

## 3. Known Current UI Limitation

- The current `SettingsScreen` / backup UI exposes JSON backup copy/paste handling. Integrating Android Storage Access Framework (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`) file picking and optional encrypted backup archives is tracked as a follow-up (P1) item.

## 4. Repository & Disaster Recovery

- Source code, docs, content packs, schemas, and CI configs live in Git (`main` branch) hosted on GitHub (`Sushant122s/AbhyasCore`).
- Offline signing keystores and ECDSA P-256 OTA private keys (when created) must be stored in at least two secure offline locations chosen by the founder — **never** inside GitHub or chat.
