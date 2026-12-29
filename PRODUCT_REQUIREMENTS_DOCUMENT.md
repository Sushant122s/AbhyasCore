# Product Requirements Document (PRD)

**Product:** `AbhyasCore` — Offline-First All-India Exam Mastery Platform  
**Version:** 1.0 (Initial Architecture & Vertical Slice)  
**Last Updated:** 2026-12-29

## 1. Target Users

Self-studying Indian competitive exam aspirants (including students under 18 preparing for NEET/JEE/CUET/NDA, and adults preparing for SSC/Banking/Railways/Teaching/State PSC) on low-to-mid-range Android devices with intermittent or expensive internet connectivity.

## 2. Non-Goals

- Live classes, coaching schedules, or founder-led mentoring.
- Video lecture hosting or streaming.
- Social feeds, leaderboards, or chat-based doubt solving.
- Guaranteed rank, selection, or "100% exam prediction" claims.
- Mandatory registration, advertisements, or behavioral profiling.
- Paid runtime AI API dependencies.

## 3. Functional Requirements

| ID | Area | Requirement | Priority |
| :--- | :--- | :--- | :--- |
| FR-01 | Onboarding & Setup | Account-free splash, onboarding, language picker (EN/HI/Hinglish), exam selector | P0 |
| FR-02 | Exam Registry | Versioned rules per exam (`source_date`, `valid_from`, `valid_until`, `last_verified_at`, `verification_status`, `stale_status`) | P0 |
| FR-03 | Learning Engine | Concept pages with prerequisites, simple/detailed explanation, analogy, facts, confusions, traps, exceptions, tables, diagrams, recap, notes, bookmarks, TTS wrapper | P0 |
| FR-04 | Micro-Quizzes | Configurable 3–5 question retrieval checks after concept blocks | P0 |
| FR-05 | Question Engine | Multi-archetype support (direct, conceptual, application, statement, assertion-reason, match, numerical, table, sequence, etc.), stable option IDs, option-by-option explanations | P0 |
| FR-06 | Practice Modes | Adaptive, random, topic, chapter, mixed, weak-concept, exam-pattern, timed, untimed, custom, bookmarked, incorrect replay, unseen-only | P0 |
| FR-07 | Mistake Diagnosis | 12 explainable categories including honest `UNKNOWN` fallback when evidence is insufficient | P0 |
| FR-08 | Mastery Engine | Multi-factor explainable heuristic (attempts, archetypes, multi-day spacing, delayed recall, unseen accuracy, difficulty, stability, repeated mistakes, optional confidence) | P0 |
| FR-09 | Spaced Revision | Configurable Day 1/3/7/14/30 schedule adaptive to Remembered/Partially Remembered/Forgotten; duplicate prevention; history preservation | P0 |
| FR-10 | Exam Simulator | Exam-specific CBT vs OMR configuration, sectional timing locks (SSC CGL), negative marking, mark-for-review, transactional persistence, recovery on kill/rotation | P0 |
| FR-11 | Content Packs | Modular, independently versioned packs (1 GB+ aggregate capable), SHA-256 + manifest signature verification, atomic install, rollback, storage check | P0 |
| FR-12 | Update Separation | Content OTA (data-only) separated from Binary App Updates (Play vs Sideload handoff) | P0 |
| FR-13 | Student Data Safety | Local JSON backup/export, validation, preview, safe restore without deleting progress on content updates | P0 |
| FR-14 | Error Reporting | Offline-queued student dispute reports (wrong answer, ambiguity, typo, translation, outdated rule, diagram issue) | P1 |
| FR-15 | Search | Offline Unicode + Hinglish/transliteration-aware search across concepts, questions, formulas, notes | P1 |

## 4. Non-Functional Requirements

- **Offline reliability:** 100% of downloaded study, practice, revision, mock test, search, notes, and analytics features operate with Airplane Mode on.
- **Device floor:** `minSdk = 24`, responsive compact UI, lazy queries, low RAM footprint.
- **Security:** Zero secrets in APK, zero executable code in content packs, TLS-only network, signed manifest verification, safe plain-text/sanitized rendering.
- **Privacy:** Minimal permissions (`INTERNET` only for optional manifest/pack download; `ACCESS_NETWORK_STATE` for Wi-Fi-only guard; zero phone/contacts/location/AD_ID permissions).
- **Primary success metrics:** Unseen-question accuracy, 7-day and 30-day delayed recall, repeated mistake rate, concept mastery consistency, revision completion, question error rate, offline reliability — **not** screen time or streaks.
