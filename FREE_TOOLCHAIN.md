# Free Toolchain & Zero-Dollar Policy Register

**Last Updated:** 2026-12-29  
**Policy:** Zero paid subscriptions, zero billing accounts, zero runtime paid AI APIs. Free-tier quotas change over time — re-verify before relying on any service.

| Tool | Official Site | Purpose | Verified Free-Tier / License | Account Needed? | API Key? | Risks & Limits | Alternatives | Last Verified |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Git** | `https://git-scm.com` | Local version control | Open-source (GPL-2.0), unlimited local use | No | No | Local disk loss if not pushed | Mercurial | `2026-12-29` |
| **GitHub** | `https://github.com` | Source repo, issues, artifacts, release history | Free personal plan | Yes | No | Private repo storage/quota limits | GitLab / Codeberg | `2026-12-29` |
| **GitHub Actions** | `https://github.com/features/actions` | Cloud Android builds, unit tests, lint, APK artifacts | **Public repo:** unlimited standard runners. **Private repo (Free):** `$12/mo` compute (~`2,000` standard Linux min/mo; Windows ~2× rate, macOS ~10× rate) | Yes | No | Private builds stop if quota hits $0 limit; never enable paid overages | GitLab CI / local build on stronger PC | `2026-12-29` |
| **Android Gradle Plugin / Jetpack / Kotlin** | `https://developer.android.com` | Android app stack | Apache-2.0, permanently free | No | No | Requires periodic SDK/targetApi updates (API 36 in 2026) | — | `2026-12-29` |
| **OpenJDK (Temurin)** | `https://adoptium.net` | Java runtime for Gradle | Open-source (GPLv2+CE) | No | No | — | Azul Zulu | `2026-12-29` |
| **Python 3** | `https://www.python.org` | Zero-dep deterministic content validator & packager | PSF open-source | No | No | — | Kotlin CLI | `2026-12-29` |
| **SQLite / Room** | `https://developer.android.com/jetpack/androidx/releases/room` | Offline database | Public domain / Apache-2.0 | No | No | Manual migration discipline required | SQLDelight | `2026-12-29` |
| **GitHub Releases / Pages (future)** | `https://docs.github.com/en/pages` | Static OTA manifest & pack hosting for alpha | Free public limits (bandwidth/file size limits apply) | Yes | No | Not suited for massive 1 GB+ high-bandwidth traffic at scale; check terms | Cloudflare R2 / Archive / CDN (only after founder approval) | `2026-12-29` |
| **Optional AI Drafting Tools** | Various | Offline **authoring-time only** content drafts | Variable free quotas; never assumed permanent | Yes | Authoring only (never in APK) | Rate limits / deprecation / factual errors | Deterministic scripts + human experts | `2026-12-29` |

*Note: Zero paid APIs or billing accounts are used anywhere in this repository.*
