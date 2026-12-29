# Development Roadmap & Phase Gates

**Last Updated:** 2026-12-29

| Phase | Scope | Gate / Acceptance Criteria | Current Status |
| :--- | :--- | :--- | :--- |
| **Phase 0** | Baseline audit, docs, competitor research, DPDP/Play checks, ADRs, local Git init | Baseline docs + 24 core docs authored and committed | `IN_PROGRESS` |
| **Phase 1** | Core offline platform (`:core:common`, `:core:database`, `:core:designsystem`, DI container, DataStore, nav, localization foundation, exam registry) | Clean architecture scaffold compiles in CI; local DB separation verified | `IN_PROGRESS` |
| **Phase 2** | Content schema, pack manifest validator, reader, atomic installer, rollback, search normalizer | Valid pack installs/updates/rolls back without losing student progress | `IN_PROGRESS` |
| **Phase 3** | First complete vertical slice (`SSC CGL Tier-I` draft pack: 24 concepts, 160 original questions, option explanations, traps, cards, diagrams, formulas) | Independent offline learn → micro-quiz → explanation → bookmark/note flow works | `IN_PROGRESS` |
| **Phase 4** | Question engine, archetype tracking, adaptive selection, 12-category mistake diagnosis, explainable mastery engine | Unit tests verify scenario determinism and honest factor breakdowns | `IN_PROGRESS` |
| **Phase 5** | Spaced revision engine (1/3/7/14/30 adaptive, duplicate prevention, weakness bucket, history preservation) | Unit tests verify restart/migration safety & recall adaptation | `IN_PROGRESS` |
| **Phase 6** | Exam simulator (exam-configured CBT/OMR, SSC sectional timer lock, negative marking, transactional crash recovery, results) | Unit tests verify scoring & session state transitions | `IN_PROGRESS` |
| **Phase 7** | Content ops CLI (`tools/content_validator.py`), quality gate (9 states), rights register, duplicate/math checks | Validator passes cleanly with exit 0 & Python unit tests pass locally | `IN_PROGRESS` |
| **Phase 8** | Signed content OTA separation, binary update policy, GitHub Actions CI (`ci.yml`), signing setup guide | CI builds debug + unsigned release APKs once GitHub repo is authorized | `BLOCKED` (awaiting founder approval to create GitHub remote) |
| **Phase 9** | Usability pilot, offline Airplane Mode device test, security red-team, performance benchmarks, expert academic review | Real-device test evidence + qualified expert sign-off | `NOT_STARTED` |
| **Phase 10** | Gradual expansion to NEET UG, JEE Main, CUET, Banking, Railways, Defence, Teaching, State PSC + regional languages | Same engine, versioned packs only, zero code duplication | `DEFERRED` |
