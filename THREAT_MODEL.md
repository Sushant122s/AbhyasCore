# Threat Model — AbhyasCore

**Last Updated:** 2026-12-29  
**Methodology:** STRIDE-oriented review of offline-first Android + OTA content pack architecture.

| ID | Threat | Attack Vector | Impact | Implemented Mitigation | Residual Risk / Follow-up |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TM-01 | Malicious content pack | Attacker replaces ZIP with `.dex`/`.so`/script payload | Code execution | Validator & installer strictly allowlist extensions & reject `.dex`, `.jar`, `.so`, `.sh`, `.js`, `.apk`, path traversal (`../`) | Add fuzz tests in Phase 9 |
| TM-02 | Tampered manifest & checksum | MITM or compromised host replaces both pack and SHA-256 | Poisoned exam content / wrong answers | `ManifestSignatureVerifier` public-key check + TLS-only `network_security_config.xml` | Requires founder to provision offline signing keypair before enabling live OTA |
| TM-03 | Downgrade / replay attack | Attacker serves older valid signed manifest with outdated exam rules | Stale/wrong scoring or revoked content | `versionCode` monotonic check + `expiresAt` timestamp check | Needs synchronized trusted clock guidance on offline devices |
| TM-04 | Path traversal (Zip Slip) | Entry named `../../db/abhyascore.db` inside pack archive | Arbitrary file overwrite | Installer normalizes canonical paths and asserts entry stays strictly inside staging directory | Unit-tested in Phase 2/7 |
| TM-05 | Corrupted download / partial install | Network drop, low storage, process kill mid-install | Broken app or empty content | Resumable `.part` download, 2.2× storage check, staging dir, SHA-256 verification, atomic promotion, rollback | Test on low-RAM physical device in Phase 9 |
| TM-06 | Progress loss during content update | Destructive DB migration or `REPLACE` cascade | Student loses months of history | Strict Zone 1 vs Zone 2 table separation; no `fallbackToDestructiveMigration()` | Add automated Room migration tests in CI |
| TM-07 | Insecure backup / corrupted restore | Truncated/malformed JSON imported by user | Wipes local progress | Strict schema & checksum validation before restore; transactional replace only after preview & confirmation | Consider optional passphrase encryption (AES-GCM via Keystore/PBKDF2) in Phase 9 |
| TM-08 | Secret leakage in Git / APK | Developer commits keystore or API key | Compromised release identity / billing | `.gitignore` blocks keystores/secrets; zero runtime AI keys; CI check scans obvious key files | Enable GitHub Secret Scanning / push protection once repo exists |
| TM-09 | Untrusted rich text / XSS | Malicious HTML/JS inside imported content pack | Script execution / phishing | Native Compose rendering only; zero `WebView` with JS enabled | Sanitize external source URLs (`https://` allowlist) before opening browser |
| TM-10 | Unvalidated third-party dependencies | Vulnerable library CVE | Crash / exploit | Minimal stable dependency graph; recommend OSV-Scanner step in CI before public release | Add `osv-scanner` job when GitHub repo is live |
