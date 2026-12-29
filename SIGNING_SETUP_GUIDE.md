# Secure Release Signing Setup Guide

**NEVER commit `.jks`, `.keystore`, `signing.properties`, or passwords to Git. NEVER paste signing secrets into chat.**

## 1. Generate a Permanent Upload/Release Keystore (Offline)

On a trusted private computer with JDK 17/21 installed:

```powershell
keytool -genkeypair -v -keystore abhyascore-release.jks -keyalg RSA -keysize 4096 -validity 9125 -alias abhyascore_release
```

Store `abhyascore-release.jks` and its passwords in at least two encrypted offline backups. If lost, future updates cannot replace existing installs.

## 2. Configure GitHub Actions Secrets (When Repo Is Created)

Under **GitHub Repository → Settings → Secrets and variables → Actions**, add:
- `ANDROID_KEYSTORE_BASE64`: Base64-encoded contents of `abhyascore-release.jks`
- `ANDROID_KEYSTORE_PASSWORD`: Keystore password
- `ANDROID_KEY_ALIAS`: `abhyascore_release`
- `ANDROID_KEY_PASSWORD`: Key password

When these secrets are absent, `.github/workflows/ci.yml` produces:
- `app-debug.apk` (standard debug-signed for testing ONLY)
- `app-release-unsigned.apk` (clearly labeled **unsigned**, NOT installable/production-ready)

## 3. Generate Separate OTA Content Manifest Signing Keypair (Offline)

Use an ECDSA P-256 (`secp256r1`) keypair completely **separate** from your APK signing key. Embed only the **public** key in app configuration with a `keyId` (e.g., `content_key_v1`) to enable future key rotation. Keep the private key offline to sign `manifest.json` releases.
