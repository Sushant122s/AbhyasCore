# Release & Rollback Runbook

**Last Updated:** 2026-12-29

## 1. Pre-Release Checklist (Mandatory Gate)

1. Confirm all automated unit tests, content validator (`--production` mode for public content!), and Android Lint pass with exit code `0` on the target Git commit SHA.
2. Confirm `CONTENT_RIGHTS_REGISTER.md` has **zero** `UNRESOLVED_BLOCKED` sources inside the release pack.
3. Confirm every high-risk question/answer key in the release pack is `EXPERT_REVIEWED` and `APPROVED` (never fake approvals).
4. Confirm version bump (`versionCode` strictly incremented, `versionName` semantic) and `CHANGELOG.md` updated.
5. Confirm production release APK is signed with the founder's **offline permanent keystore** (never debug key, never committed to Git).
6. Record SHA-256 checksums for every APK and content pack artifact.
7. Run independent pre-release security & diff review.
8. Obtain explicit founder sign-off before public distribution or Google Play upload.

## 2. Content Pack Rollback Procedure

1. Keep the previous verified pack version in `filesDir/packs_backup/<pack_id>/<prev_ver>/`.
2. If an OTA pack fails checksum, signature, schema, or post-install sanity check:
   - Delete staging directory.
   - Retain previous active pack record in `installed_packs`.
   - Record failure event in `update_history`.
   - Student-owned tables (`attempts`, `bookmarks`, `notes`, `concept_progress`, `revision_schedules`, `test_sessions`) remain completely untouched.
3. If a bad content pack was already published remotely:
   - Publish a **higher `versionCode`** manifest pointing to the known-good content snapshot (do not reuse an old `versionCode` because clients enforce anti-downgrade).

## 3. App Binary Rollback Procedure

- Android prevents downgrading an installed APK in-place without uninstalling (which loses local data unless backed up first).
- Always ship a **forward patch** with a higher `versionCode` and remind users to export a local backup before major upgrades.
- Keep `RELEASE_TAG` git tags immutable.
