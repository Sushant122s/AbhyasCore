# Content OTA Update Architecture

**Last Updated:** 2026-12-29

## 1. Scope (Data Only — Strictly Zero Executable Code)

Content OTA updates **only** structured educational data: concepts, questions, option explanations, diagrams (SVG/WebP/PNG), revision cards, terminology, translations, and versioned exam rules. It **never** downloads or executes DEX, JAR, `.so`, scripts, or executable instructions.

## 2. Manifest Security Chain

A bare SHA-256 checksum is insufficient if an attacker can tamper with both file and checksum. Therefore every remote content manifest uses a 4-layer security chain:

1. **TLS 1.2+ transport** (no SSL bypasses, no cleartext HTTP allowed by `network_security_config.xml`).
2. **Signed manifest verification** via `ManifestSignatureVerifier` (ECDSA P-256 / Ed25519 public key embedded in app config with `keyId` field for safe key rotation).
3. **Anti-downgrade & expiry checks**: reject manifests where `schemaVersion > appSupportedSchema`, `minAppVersionCode > appVersionCode`, `versionCode < installedVersionCode` (unless explicit authorized rollback flag), or `expiresAt < now`.
4. **Per-file SHA-256 verification** inside `checksums.json` before staging promotion.

### Key Rotation Design
- App stores a keyring mapping `keyId -> publicKey` (initially empty/disabled placeholder until founder provisions offline signing keypair).
- To rotate keys: (1) Ship app update carrying both `key_v1` and `key_v2`; (2) begin signing manifests with `key_v2`; (3) retire `key_v1` in a subsequent app update. An attacker cannot introduce an unknown `keyId`.

## 3. Atomic Installation & Rollback

```
Download (.part, resumable Range header) → Storage Check (2.2x pack size)
→ Staging Dir (filesDir/packs_staging/<id>/<ver>)
→ Reject Forbidden Executable Extensions
→ Verify Manifest Signature & Expiry
→ Verify Every File SHA-256
→ Verify Dependencies & Compatibility
→ Transactional DB Upsert (Content Zone ONLY — Student Zone untouched)
→ Atomic Rename staging → active, keep previous version in backup slot
→ Record UpdateHistory
On ANY failure: delete staging, restore previous active version, preserve student progress, log failure outcome.
```

## 4. Current Implementation Status

- Manifest model, validator, downgrade/replay guard, forbidden-extension guard, SHA-256 verifier, signature-verifier interface, staging/atomic installer, and `download_tasks` / `update_history` persistence: **Implemented in `:domain:engines`, `:core:content`, `:core:database`**.
- Live remote hosting URL & production ECDSA/Ed25519 signing keypair: **Not configured yet** (blocked on founder hosting & offline key provisioning). No fake URLs or placeholder trusted keys are shipped as production-active.
