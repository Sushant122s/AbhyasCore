# App Binary Update Policy

**Last Updated:** 2026-12-29

## 1. Strict Separation from Content OTA

Content packs and application binaries use completely separate manifests, versioning, verification, and UI sections inside **Update Centre**.

## 2. Two Supported Distribution Tracks

### Track A — Sideload / Direct Release Builds (Testing & Pre-Play)
- Checks a trusted HTTPS release metadata manifest (`app_release_manifest.json`) configured by the founder.
- Displays current version, latest version, release notes, and minimum supported version warning.
- Verifies downloaded APK SHA-256 and expected signing-certificate fingerprint (when configured).
- Hands off installation to Android's official Package Installer (`Intent.ACTION_VIEW` with `FileProvider` URI and `application/vnd.android.package-archive`).
- Android enforces package identity, signature continuity, and explicit user consent.
- Clearly explains failures (insufficient storage, signature mismatch, user cancelled, unknown-sources permission denied).

### Track B — Google Play Distribution (Future)
- Must use official **Google Play In-App Updates API** (Flexible / Immediate flows).
- Must **never** download and sideload its own APK when distributed through Google Play.

## 3. Hard Restrictions

- Never silently replace the app or bypass Android installation consent.
- Never commit `.jks` / `.keystore` / signing passwords to Git or paste them in chat.
- Never generate a throwaway key and claim it is the permanent production signing key.
- Never ship an upgrade that breaks package ID (`in.abhyascore.app`) or signing identity.
- Current builds use **Android Debug signing** for debug APKs and **unsigned** output for release builds until the founder creates and secures a permanent keystore offline.
