# GitHub Access & Cloud Build Status — AbhyasCore

**Last Verified:** 2026-12-29

## 1. Repository Verification

| Field | Verified Value |
| :--- | :--- |
| Repository | `Sushant122s/AbhyasCore` |
| URL | `https://github.com/Sushant122s/AbhyasCore` |
| Visibility | **`PUBLIC`** (updated at founder's request on `2026-12-29`; secret scan clean) |
| Default Branch | `main` |
| Preserved Root Commit SHA | `b6630a55a9ee756043c0a2fb9b458e00a4dba8dc` (`b6630a5`) |
| Pre-Redesign Backup Branch | `backup/pre-ui-redesign` (`0371ac4`) |
| Latest Verified Build Commit SHA | `4435da582716c9a25edfd7832c0c4040c7da7851` (`4435da5`) |

## 2. ChatGPT & Public Audit Access

- Because `Sushant122s/AbhyasCore` is now **`PUBLIC`**, ChatGPT and reviewers can inspect source files, commits, branches, docs, and GitHub Actions runs directly via the public repository URL.
- Standard GitHub-hosted Actions runners are **unlimited free** on public repositories.
- **Critical reminder:** Never commit signing keys (`.jks`/`.keystore`), passwords, API keys, or private OTA signing keys to a public repository.

## 3. Latest Verified Cloud CI Run (`4435da5`)

- **Workflow Run:** `https://github.com/Sushant122s/AbhyasCore/actions/runs/52470401361`
- **Overall Result:** **`SUCCESS` (`CI5_EXIT=0`)**
- **Jobs:**
  - `Content Schema & Math Validation` (`7s`): **`SUCCESS`** (validator unit tests + draft pack + registry + **explicit production rejection gate**)
  - `Unit Tests, Lint & APK Build` (`4m58s`): **`SUCCESS`**
    - `:domain:engines`: **`12/12` passed (`0.146s`)**
    - `:core:content`: **`3/3` passed (`0.068s`)**
    - `:app` (`UiRedesignComposeTest`, Robolectric SDK 35 Compose UI): **`5/5` passed (`10.323s`)**
    - `:app:lintDebug` (`abortOnError = true`): **`0` errors, `52` warnings**
    - `:app:assembleDebug` & `:app:assembleRelease` (unsigned): **`SUCCESS`**

## 4. APK & Report Artifacts (Run `52470401361`)

| APK Class | Artifact Name / ID | Size | SHA-256 | Status |
| :--- | :--- | ---: | :--- | :--- |
| **1. Debug APK** (testing only) | `abhyascore-debug-apk` (`18123252391`) | `18,998,190` B | `be935dc82bf4a16f6b6937f8db8570d0a0a69e4cbd0f29f534a35b2491e1aad0` | Build-verified, debug-signed; **not yet device-verified** |
| **2. Unsigned Release APK** | `abhyascore-release-apk` (`18124101241`) | `12,399,258` B | `cdb31079c74206195fe3a7de38efa8385f9a4565f090bc53eb0fa41ed68f29b3` | Build-verified, **UNSIGNED** (not production-ready) |
| **3. Properly Signed Production Release APK** | *Not built* | — | — | **BLOCKED** (permanent offline keystore not configured) |
| **CI Reports Artifact** | `abhyascore-ci-reports` (`18123731329`) | `48,180` B | — | Contains `apk-sha256.txt`, lint XML/HTML, and JUnit HTML reports |
