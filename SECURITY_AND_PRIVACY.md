# Security & Privacy Policy (Engineering Spec)

**Last Updated:** 2026-12-29

## 1. Privacy by Design & Minimal Permissions

Declared Android permissions:
- `android.permission.INTERNET` (optional manifest/content pack download only; zero background telemetry)
- `android.permission.ACCESS_NETWORK_STATE` (Wi-Fi-only download guard)

**Explicitly NOT requested:** Camera, Microphone, Location, Contacts, Phone State, SMS, Call Log, Bluetooth, Advertising ID (`AD_ID`), broad external storage (`MANAGE_EXTERNAL_STORAGE`).

## 2. Zero Tracking / Zero Mandatory Accounts

- No account creation or login required.
- No behavioral analytics SDKs, crash-reporting beacons, ad SDKs, or third-party trackers.
- All student progress, notes, bookmarks, attempts, and mistakes live strictly locally on-device.
- Explicit user-controlled JSON backup export, restore preview, and "Delete All Local Data" action.

## 3. India DPDP Act 2023 & DPDP Rules 2025 Readiness

Verified regulatory context (as of 2026-12-29):
- **DPDP Rules, 2025** were notified on **November 13, 2025**.
- Under the DPDP Act, a **"child"** is anyone under **18 years of age**.
- Section 9 / Rule 10 duties (**verifiable parental consent**, ban on behavioral monitoring/tracking/targeted ads to children) have an 18-month enforcement window landing in **May 2027**.
- Because `AbhyasCore` collects **no personal data on remote servers**, runs **no accounts**, **no tracking**, and **no targeted ads**, it minimizes DPDP exposure by architecture.
- **Caveat:** This is engineering guidance, NOT formal legal verification. Qualified legal counsel must review compliance before public launch or before adding any optional cloud/account/analytics feature.

## 4. Application Security Controls

- **Cleartext blocked:** `usesCleartextTraffic="false"` and `network_security_config.xml` enforcing HTTPS/TLS.
- **No secrets in APK:** Zero embedded AI/API keys or signing credentials.
- **No WebView JS execution:** Explanations, notes, and diagrams render as native Compose text/tables/Vector Canvas — zero untrusted HTML or script execution.
- **Safe logging:** No tokens, passwords, or private notes logged.
- **Backup safety:** `android:allowBackup="false"` by default so sensitive local data isn't silently uploaded without consent; explicit user-triggered local backup/restore provided instead.
