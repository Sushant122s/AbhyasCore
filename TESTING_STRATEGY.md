# Testing Strategy & Quality Gates

**Last Updated:** 2026-12-29

## 1. Test Pyramid

| Layer | Location | Tooling | Runs Locally on 4 GB Laptop? | Runs in GitHub Actions CI? |
| :--- | :--- | :--- | :---: | :---: |
| Content Validation & Math Audit | `tools/content_validator.py` | Python 3 stdlib | **YES** (fast, <1s) | **YES** |
| Content Validator Unit Tests | `tools/test_content_validator.py` | Python `unittest` | **YES** | **YES** |
| Pure Domain Engine Tests | `:domain:engines/src/test` | JUnit 4 + Kotlin Test | Avoid (low RAM) | **YES** |
| Common Model Tests | `:core:common/src/test` | JUnit 4 | Avoid (low RAM) | **YES** |
| Room DB & Migration Tests | `:core:database/src/androidTest` (planned) | Room Testing | `NO` (no SDK) | Planned (emulator/Robolectric) |
| Pack Installer & Security Tests | `:core:content/src/test` | JUnit 4 (Zip Slip, forbidden ext, bad SHA, bad sig, rollback) | Avoid (low RAM) | **YES** |
| Android Lint & Compile | All modules | Gradle `lintDebug` / `assembleDebug` / `assembleRelease` | `NO` (no SDK) | **YES** |
| UI / Offline / Physical Device | Android phone / emulator | Manual Airplane Mode & Espresso checklist | `NO` | `NO` (physical phone) |

## 2. Mandatory Honest Reporting Rules

- Never hide failing checks behind `continue-on-error: true`.
- Separate verification tiers explicitly:
  - `Source-verified`
  - `Python-validator-verified`
  - `Unit-test-verified`
  - `CI-build-verified`
  - `Emulator-verified`
  - `Physical-device-verified`
  - `Not yet verified`
- Record exact exit codes, counts, and timestamps in `docs/reports/`.
