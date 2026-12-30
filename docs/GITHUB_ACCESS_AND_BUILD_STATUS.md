# GitHub Access & Cloud Build Status — AbhyasCore

**Last Verified:** 2026-12-30

## 1. Repository Verification

| Field | Verified Value |
| :--- | :--- |
| Repository | `Sushant122s/AbhyasCore` |
| URL | `https://github.com/Sushant122s/AbhyasCore` |
| Visibility | **`PUBLIC`** (updated at founder's request on `2026-12-29`; secret scan clean) |
| Default Branch | `main` |
| Preserved Root Commit SHA | `b6630a55a9ee756043c0a2fb9b458e00a4dba8dc` (`b6630a5`) |
| Pre-Redesign Backup Branch | `backup/pre-ui-redesign` (`0371ac4`) |
| Latest Verified Build Commit SHA | `ed521a7bb1b61fd7885efead283b80e93ec6d7d2` (`ed521a7`) |

## 2. ChatGPT & Public Audit Access

- Because `Sushant122s/AbhyasCore` is **`PUBLIC`**, reviewers and ChatGPT can inspect source files, commits, branches, docs, and GitHub Actions runs directly via the public repository URL.
- **Critical reminder:** Never commit signing keys (`.jks`/`.keystore`/`.p12`/`.pem`/`.key`), passwords, API keys, `.env`, or private OTA signing keys to this repository.

## 3. Latest Verified Cloud CI Run (`ed521a7`)

- **Workflow Run:** `https://github.com/Sushant122s/AbhyasCore/actions/runs/52797377816`
- **Overall Result:** **`SUCCESS`**
- **Jobs:**
  - `Content Schema & Math Validation` (`6s`): **`SUCCESS`** (`12/12` Python tests in `0.087s`, `--verify-checksums`, `--assets-mirror`, `exams.json` parity, production DRAFT-rejection gate PASS)
  - `Unit Tests, Lint & APK Build` (`4m28s`): **`SUCCESS`**
    - `:core:common:test`: **`4/4` passed**
    - `:domain:engines:test`: **`15/15` passed**
    - `:core:content:testDebugUnitTest`: **`10/10` passed**
    - `:app:testDebugUnitTest`: **`13/13` passed**
    - **Total Automated Tests:** **`54/54` passed (`0` failures, `0` ignored)**
    - `:app:lintDebug` (`abortOnError = true`): **`0` errors, `52` warnings**
    - `:app:assembleDebug` & `:app:assembleRelease` (unsigned): **`SUCCESS`**

## 4. APK Checksums (Run `52797377816`)

| APK Class | File | SHA-256 | Status |
| :--- | :--- | :--- | :--- |
| **1. Debug APK** (testing only) | `app/build/outputs/apk/debug/app-debug.apk` | `1005d062cd955faafd72a4c650bcfaab0e7898021d1ec8c61b167855aecb282d` | Build-verified, debug-signed; **not yet device-verified** |
| **2. Unsigned Release APK** | `app/build/outputs/apk/release/app-release-unsigned.apk` | `554bb5db7efa9eee0d0bb0fae57bcb305d06ede15cbabfd8674d8d9412849f4c` | Build-verified, **UNSIGNED** (not production-ready) |
| **3. Properly Signed Production Release APK** | *Not built* | — | **BLOCKED** (permanent offline keystore not configured) |

## 5. Earlier Milestone CI History
- `1236db1` (P0 fixes): Run `52794571007` — **`SUCCESS`** (`48/48` tests, `0` lint errors)
- `b7ba663` (CBT/OMR + tests): Run `52507074664` — **`SUCCESS`** (`35/35` tests, `0` lint errors)
- `0ed8ab7` (OTA clients): Run `52505545530` — **`SUCCESS`** (`29/29` tests)
- `4435da5` (UI redesign v2): Run `52470401361` — **`SUCCESS`** (`25/25` tests)
