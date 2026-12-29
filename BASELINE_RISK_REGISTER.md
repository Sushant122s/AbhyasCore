# Baseline Risk Register

**Audit Date:** 2026-12-29

| ID | Risk | Severity | Category | Mitigation |
| :--- | :--- | :--- | :--- | :--- |
| BR-01 | No GitHub remote configured for CI/APK builds | High | DevOps | Keep local Git committed cleanly; ask founder approval before creating a new GitHub repo. |
| BR-02 | Local laptop has 4 GB RAM (~359 MB free) and no Android SDK | High | Build/Infra | Never run heavy local Gradle builds; configure GitHub Actions (`ubuntu-latest`) for builds, tests, lint, and APKs. |
| BR-03 | Copyright infringement from NCERT/PYQ/coaching material | Critical | Legal | Author 100% original content in vertical slice; maintain `CONTENT_RIGHTS_REGISTER.md`; block unlicensed items in quality gate. |
| BR-04 | Unverified/wrong answers harming learners | Critical | Quality | Enforce 9-state approval lifecycle; display `DRAFT / NOT EXPERT REVIEWED` badge in UI; never fabricate expert approval. |
| BR-05 | DPDP Act 2023 / Rules 2025 compliance for under-18 students (May 2027 enforcement) | High | Privacy/Legal | No mandatory accounts, no behavioral tracking, no ads, local-first storage by default. |
| BR-06 | Tampered OTA content pack or manifest | Critical | Security | Require signed manifest verification + SHA-256 + schema/compatibility checks + atomic install + rollback; zero executable code in packs. |
| BR-07 | Outdated exam pattern silently shown as current | Medium | Product | Store `source_date`, `valid_from`, `valid_until`, `last_verified_at`, `verification_status`, `stale_status` on every exam rule. |
| BR-08 | Loss of student progress on content pack updates | High | Data | Separate student-owned Room tables from content tables; append-only attempt history; safe backup/restore. |
| BR-09 | Missing production release keystore | Medium | Release | Build debug APK + unsigned release APK in CI; provide secure offline keystore setup guide; never commit keys. |
| BR-10 | Free-tier quota changes (GitHub Actions private minutes, AI providers) | Medium | Budget | Public repos get unlimited standard runners; private free plan capped at 2,000 Linux min/mo; core app has zero runtime AI dependency. |
