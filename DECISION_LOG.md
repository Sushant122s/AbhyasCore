# Architecture Decision Log (ADRs)

**Last Updated:** 2026-12-29

## ADR-001: Working Product Name & Package Identity
- **Status:** Accepted (provisional until founder trademark check)
- **Decision:** Use working name `AbhyasCore` and package ID `in.abhyascore.app`.
- **Alternatives:** Generic `com.example.examapp` (rejected — unprofessional and non-unique); trademarked exam brand names (rejected — legal risk).
- **Consequences:** Never change `applicationId` after public distribution or upgrades break.

## ADR-002: Manual Constructor DI (`AppContainer`) Instead of Hilt for Initial Phases
- **Status:** Accepted
- **Decision:** Use a clean `AppContainer` interface/implementation inside `:app` for dependency wiring instead of Dagger Hilt.
- **Alternatives:** Hilt (`2.54+`), Koin.
- **Rationale:** Zero KSP/annotation-processing overhead for DI, faster builds on free CI runners and low-RAM hosts, zero Kotlin metadata mismatch failures, trivial constructor injection in unit tests.
- **Revisit When:** Module graph exceeds ~25 feature modules or multi-team scoping warrants compile-time DI graphs.

## ADR-003: Pure Kotlin/JVM `:domain:engines` Module
- **Status:** Accepted
- **Decision:** Place Exam, Question, Mastery, Revision, Mistake, Search, ContentQualityGate, and PackManifestValidator engines in pure Kotlin/JVM `:domain:engines` with zero Android imports.
- **Consequences:** Fast deterministic JVM unit tests; guaranteed zero UI/Room coupling.

## ADR-004: Strict Two-Zone Room Database Separation
- **Status:** Accepted
- **Decision:** Separate published content/registry tables (Zone 1) from student-owned progress tables (Zone 2); make `attempts` and `revision_history` append-only; forbid `fallbackToDestructiveMigration()`.
- **Consequences:** Content pack updates/rollbacks never erase student history, notes, bookmarks, or revision schedules.

## ADR-005: Verify Current Toolchain (`Gradle 8.11.1`, `AGP 8.9.1`, `Kotlin 2.1.20`, `compileSdk/targetSdk 36`, `Room 2.7.2`)
- **Status:** Accepted
- **Decision:** Pin mutually verified stable releases supporting Android 16 (API 36) and `minSdk 24`.
- **Rationale:** Meets Google Play 2026 target API requirement (API 36) while avoiding alpha/experimental AGP 9.x/Room 3.x migration risk on CI.

## ADR-006: Initial Vertical Slice Selection — `SSC CGL Tier-I` (Draft Demo Pack)
- **Status:** Accepted
- **Decision:** Build the first vertical slice for `SSC CGL Tier-I` covering **Quantitative Aptitude** (Number System, Percentage, Ratio & Proportion, Profit & Loss) and **Indian Polity** (Constitutional Framework & Fundamental Rights).
- **Alternatives:** NEET UG Biology (higher copyright similarity risk with NCERT phrasing + requires medical/biology subject expert for every factual nuance); JEE Advanced (very high problem verification complexity).
- **Rationale:** SSC CGL Tier-I has a clear official CBT structure with strict 4×15 min sectional timing (exercises the hardest simulator rule!), objective arithmetic questions whose answers are **deterministically verifiable via Python math checks**, and public constitutional fundamentals allowing clean original authoring. Every item stays clearly labeled `DRAFT / NOT EXPERT REVIEWED`.

## ADR-007: Zero-Dependency Python Content Validator & Packager
- **Status:** Accepted
- **Decision:** Implement `tools/content_validator.py` using only Python 3 standard library.
- **Rationale:** Runs instantly on a 4 GB RAM Windows laptop AND on GitHub Actions Linux runners with zero `pip install` or Node/npm dependency.

## ADR-008: Strict Content OTA vs App Binary Update Separation & Fail-Closed Signature Check
- **Status:** Accepted
- **Decision:** Data-only content packs use signed manifest + SHA-256 + staging + rollback; app binary updates use Play In-App Updates (future Play track) or Android Package Installer handoff (sideload track). Signature verifier **fails closed** when no trusted production key is configured.
