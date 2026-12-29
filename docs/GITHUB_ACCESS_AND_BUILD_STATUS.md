# GitHub Access & Cloud Build Status — AbhyasCore

**Last Verified:** 2026-12-29

## 1. Repository Verification

| Field | Verified Value |
| :--- | :--- |
| Repository | `Sushant122s/AbhyasCore` |
| URL | `https://github.com/Sushant122s/AbhyasCore` |
| Visibility | **`PRIVATE`** |
| Default Branch | `main` |
| Preserved Root Commit SHA | `b6630a55a9ee756043c0a2fb9b458e00a4dba8dc` (`b6630a5`) |
| Uploaded File Count at Root Commit | `105` blobs (verified via GitHub Git Trees API) |
| Local Backup Bundle | Created in session scratch storage (`abhyascore-backup-b6630a5.bundle`) |
| Pre-Push Secret Scan | `0` secret files, `0` hardcoded credential/token hits |

## 2. ChatGPT GitHub Integration Access Status

- **Current Status:** **`NOT VERIFIED` / Owner Action Required**
- **Reason:** Checking installed GitHub Apps via `gh api user/installations` returned HTTP `403` (`You must authenticate with an access token authorized to a GitHub App in order to list installations`). A personal CLI OAuth token cannot inspect or grant ChatGPT's GitHub App repository scope.
- **DO NOT make the repository public to bypass this.**
- **Exact Steps for Account Owner (`Sushant122s`):**
  1. Open GitHub → **Settings** → **Applications** → **Installed GitHub Apps**.
  2. Locate the **ChatGPT / OpenAI** GitHub App used for your `NEXORA` workflow and click **Configure**.
  3. Under **Repository access**, select **Only select repositories** → add **`Sushant122s/AbhyasCore`** (keeping it **PRIVATE**).
  4. Click **Save**, then refresh your ChatGPT GitHub connector and confirm it can list `main`, commits, `docs/`, and Actions runs.

## 3. Verified Cloud CI Run (`b6630a55a9ee756043c0a2fb9b458e00a4dba8dc`)

- **Workflow Run:** `https://github.com/Sushant122s/AbhyasCore/actions/runs/52460521502`
- **Overall Result:** **`SUCCESS` (`CI_EXIT=0`)**
- **Jobs:**
  - `Content Schema & Math Validation` (`162288052254`): **`SUCCESS`** (`8s`)
    - Python validator unit tests: `5/5` passed locally (`0.329s`) & passed in CI.
    - Draft pack & 21-exam registry validation: passed.
  - `Unit Tests, Lint & APK Build` (`162288153394`): **`SUCCESS`** (`13m45s`)
    - Secret-file hygiene check: passed.
    - `:domain:engines` (`DomainEnginesTest`): **`8` tests, `0` failures, `0` ignored (`0.241s`)**.
    - `:core:content` (`SafePackUnpackerTest`): **`3` tests, `0` failures, `0` ignored (`0.185s`)**.
    - `:app:lintDebug` (`abortOnError = true`): **`0` errors, `56` warnings**.
    - `:app:assembleDebug`: **`SUCCESS`**.
    - `:app:assembleRelease` (unsigned): **`SUCCESS`**.
- **Production-content rejection gate** was verified locally (`PROD_GATE_EXIT=1`, blocking all `185` draft items) and added as an explicit CI step in `.github/workflows/ci.yml` immediately after run `52460521502`.

## 4. APK & Report Artifacts (Run `52460521502`)

Clearly distinguishing all three APK classes:

| APK Class | Artifact Name / ID | Size | SHA-256 | Status |
| :--- | :--- | ---: | :--- | :--- |
| **1. Debug APK** (testing only) | `abhyascore-debug-apk` (`18120257540`) | `18,865,635` B | `808c2d21f87689fc329be649f2c17ab90c9b05502144764a032b93b9f4a94ff6` | Build-verified, debug-signed; **not yet tested on physical phone** |
| **2. Unsigned Release APK** | `abhyascore-release-apk` (`18121005100`) | `12,319,588` B | `8a1e77ad76a4b3f711093c83f38e6c7c857becb98cd45d83d52fc018aa02cdaa` | Build-verified, **UNSIGNED** (not directly installable / not release-ready) |
| **3. Properly Signed Production Release APK** | *Not built* | — | — | **BLOCKED** (permanent offline keystore not configured) |

- **CI Reports Artifact:** `abhyascore-ci-reports` (`18119503301`, `43,384` B) — contains `apk-sha256.txt`, `lint-results-debug.html/.xml`, and Gradle JUnit HTML reports.
