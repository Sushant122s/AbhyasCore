# Project Overview — AbhyasCore (All-India Exam Mastery Platform)

**Working Name:** `AbhyasCore` (original, neutral working title; package `in.abhyascore.app`)  
**Platform:** Offline-first Android self-study & question-mastery system  
**Status:** Active greenfield build (Phase 0–8 scaffold + vertical slice in progress)  
**Founder Constraint:** Zero live classes, zero personal mentoring, zero mandatory accounts, zero paid runtime APIs, zero-dollar/free-only tooling.

## 1. Mission

Build a maintainable, scalable, offline-first Android platform that takes learners through a genuine mastery cycle:

**LEARN → RECALL → PRACTISE → DIAGNOSE → REVISE → RETEST → MEASURE MASTERY**

Rather than becoming another video-lecture app, streak game, or repetitive MCQ dump, `AbhyasCore` focuses on concept prerequisites, multi-archetype question patterns, full option-by-option explanations, explainable mistake diagnosis, adaptive spaced revision, and honest measurement of unseen-question performance and delayed recall.

## 2. Core Principles

1. **Offline-first truth:** Local Room/SQLite DB is the single source of truth for study, practice, search, revision, mock tests, and progress.
2. **Account-free core:** No login required for learning, practice, mock tests, bookmarks, notes, or local backups.
3. **AI-provider independence:** Core app requires zero AI calls or API keys. Optional future drafting sits strictly outside the runtime app behind replaceable interfaces.
4. **Honest provenance & approval:** Every item tracks independent statuses (`DRAFT` → `AI_AUDITED` → `EXPERT_REVIEW_PENDING` → `EXPERT_REVIEWED` → `APPROVED` → `PUBLISHED` / `DEPRECATED` / `REJECTED` / `UNDER_DISPUTE`). Draft items visibly display a warning badge.
5. **Strict update separation:** Signed Content OTA (data only, never executable code) is strictly separated from App Binary Updates (Play in-app update vs sideload package-installer handoff with checksum verification).
6. **Large optional pack architecture:** Lean base APK; modular, independently versioned packs supporting 1 GB+ aggregate optional content subject to device storage.
7. **Privacy by design:** No behavioral ads, no hidden tracking, minimal permissions, DPDP Act 2023 / Rules 2025 readiness for under-18 students.

## 3. Initial Vertical Slice Scope

- **Selected Examination:** `SSC CGL Tier-I` (official 100 Q / 200 marks / 60 min / 4×15 min sectional timing / +2 / -0.50 rules).
- **Content Status:** Original **draft/demonstration** pack (`DRAFT`, `expertReviewStatus = PENDING`, **not** expert-reviewed for production release).
- **Target Scope:** 24 original concepts (Quantitative Aptitude + Indian Polity fundamentals), 160 original multi-archetype questions with option-by-option explanations, common traps, prerequisites, revision cards, formula/exception vault items, and diagram specs — deterministically validated by Python tooling.
- **Extensible Registry:** Schema and registry entries already support NEET UG, JEE Main, JEE Advanced, CUET UG/PG, SSC CGL/CHSL/MTS/GD, IBPS PO/Clerk, SBI PO/Clerk, RRB NTPC/Group D, NDA, CDS, CTET, State TET, BPSC, and BSSC.
