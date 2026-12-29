# Backup & Recovery Plan

**Last Updated:** 2026-12-29

## 1. Student-Owned Local Backup (Zero Cloud Account Needed)

Implemented via `BackupManager` (JSON export/import using Android Storage Access Framework — zero broad storage permission required):
- **Exported tables:** `local_profiles`, `attempts`, `bookmarks`, `notes`, `mistakes`, `concept_progress`, `revision_schedules`, `revision_history`, `test_sessions`, `test_questions`, `test_results`, `content_disputes`.
- **Excluded:** Replaceable published content packs (users can re-download packs anytime).
- **Integrity envelope:** `{ "backupSchemaVersion": 1, "exportedAt": "...", "sha256": "...", "payload": { ... } }`.

## 2. Safe Restore Sequence

1. User picks backup JSON via system document picker.
2. Parse and validate `backupSchemaVersion`, required keys, and payload `sha256`.
3. Show **Restore Preview** (counts of attempts, notes, bookmarks, sessions, date exported).
4. Ask explicit user confirmation (merge vs replace — default: **safe merge by stable ID**, never duplicating append-only attempt IDs).
5. Execute restore inside a single Room `withTransaction { ... }`.
6. If ANY validation or SQL error occurs, roll back the transaction so the existing database remains intact.

## 3. Repository & Disaster Recovery

- Source code, docs, content packs, schemas, and CI configs live in local Git (`main` branch).
- Once founder approves creating a GitHub remote, push every verified phase commit so GitHub becomes the primary off-device backup.
- Keep offline signing keystore (once created) in at least two secure offline locations chosen by the founder — **never** inside GitHub or chat.
