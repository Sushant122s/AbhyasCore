# Active Risk Register

**Last Updated:** 2026-12-29

| ID | Risk | Severity | Likelihood | Owner | Status | Mitigation |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| R-01 | No authorized GitHub repository exists yet for cloud CI & APK build | High | Active | Founder | `OPEN` | Complete all local code, tests, docs, and `ci.yml`; await founder approval to create repo & push |
| R-02 | Local laptop (4 GB RAM, ~359 MB free, no Android SDK) cannot compile APKs | High | Active | Infra | `MITIGATED` | Offload Android compile/test/lint/APK builds to GitHub Actions `ubuntu-latest` |
| R-03 | Draft vertical-slice content has not undergone qualified subject-expert review | Critical | Active | Content | `OPEN` | All items tagged `DRAFT` / `PENDING`; UI displays prominent warning badge; `--production` gate blocks shipping drafts |
| R-04 | Production signing keystore not configured | Medium | Active | Founder | `OPEN` | Debug APK + unsigned Release APK only; `SIGNING_SETUP_GUIDE.md` provided |
| R-05 | Live OTA remote URL & signing keypair not provisioned | Medium | Active | Founder | `OPEN` | Verifier fails closed when no trusted key is configured; zero fake URLs |
| R-06 | Copyright similarity risk in future expanded content | Critical | Medium | Content/Legal | `MONITORED` | Original authorship + `CONTENT_RIGHTS_REGISTER.md` + duplicate fingerprinting |
| R-07 | DPDP Act 2023 / Rules 2025 enforcement for under-18 students (May 2027) | High | Medium | Legal | `MITIGATED_BY_DESIGN` | Account-free, tracking-free, ad-free local-only default; legal review required before public launch |
| R-08 | Stale exam pattern rules as official notices change | Medium | High | Content | `MITIGATED` | Versioned rule metadata + `stale_status` warnings in UI |
| R-09 | Free-tier CI quota exhaustion on private repo | Medium | Low | DevOps | `MITIGATED` | Single efficient Linux job with Gradle caching; path filters; public repo option gives unlimited standard runners |
| R-10 | Unverified physical-device performance on low-RAM Android 7–11 phones | Medium | Medium | QA | `OPEN` | Phase 9 physical device testing checklist required before public release |
