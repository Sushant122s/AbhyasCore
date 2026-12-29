# UX Audit Report — AbhyasCore (Pre-Redesign Baseline)

**Audit Date:** 2026-12-29  
**Audited Commit:** `0371ac4` (backup branch: `backup/pre-ui-redesign`)  
**Audited Files:** `AbhyasTheme.kt` (87 lines), `Components.kt` (151 lines), `AbhyasRootApp.kt` (366 lines), `PrimaryScreens.kt` (676 lines), `RevisionAndExamScreens.kt` (337 lines), `UtilityScreens.kt` (510 lines), `StudyRepository.kt` (486 lines), `PreferencesStore.kt` (81 lines).

## 1. Critical Usability Issues Found

| # | Area | Problem Observed in Source | Student Impact | Redesign Fix |
| :--- | :--- | :--- | :--- | :--- |
| 1 | **Home (`HomeScreen`)** | Exposes raw `"VERIFIED_OFFICIAL"`, 4 metric tiles, 4 separate action buttons, 7-step jargon arrow chain, loud amber warning box, and an "Honest Measurement Policy" card all above/near the fold. Missing daily study target, Continue Learning, and personalised plan. | First-time student cannot immediately tell *what to study today* or *where to continue*. | Rebuild as calm daily study dashboard: Greeting + Exam → Daily Study Target → 1 primary Continue Learning card → Today's Plan → Due Revision alert → Concise Progress → Optional Recommended Next. |
| 2 | **Learn (`LearnHubScreen`)** | Renders all 24 concepts as one flat ungrouped list with repeated `"L2"`, `"Mastery: NOT_STARTED"`, and `"DRAFT"` pills on every row. Zero Subject or Chapter hierarchy. | Feels like a raw database dump; hard to browse by subject or see completion per chapter. | Hierarchy: Subject cards (distinct calm accents, progress bar, chapter count) → Chapter list (completion + est. minutes) → Concept list. |
| 3 | **Concept Detail (`ConceptDetailScreen`)** | Screaming raw status banner (`"DRAFT (DRAFT) • Expert Review: PENDING"`), inconsistent outlined boxes, missing reading flow, and zero adaptive feedback buttons ("confusing", "simpler explanation", "another example", "too hard/easy"). | Heavy visual fatigue and no way for learner to steer explanation difficulty. | Calm structured teaching layout + inline adaptive feedback sheet + unobtrusive draft disclosure footnote + clear "Next concept" & "Quick check". |
| 4 | **Practice (`PracticeHubScreen`)** | Displays all `13` `PracticeMode.entries` as identical flat rows. | Choice paralysis — students don't understand difference between `ADAPTIVE`, `MIXED_TOPIC`, `CUSTOM`, `EXAM_PATTERN`. | Group by **6 clear student intents**: Learn through questions, Practise a chapter, Improve weak areas, Review incorrect answers, Mixed practice, Timed exam (with clean chapter picker). |
| 5 | **Revision (`RevisionCentreScreen`)** | Uses technical jargon (`"Day 1 → 3 → 7 → 14 → 30 heuristic"`), mixes Vault/Mistakes buttons awkwardly, shows all scheduled items together without clear Due vs Upcoming sections. | Unclear what needs attention *right now*. | Separate **Due Today** priority queue from **Upcoming**, explain spaced recall warmly, clear `Remembered / Partially / Forgot` action row. |
| 6 | **Profile / More (`MoreHubScreen`)** | Flat 14-item list mixing Analytics, Search, Backup, Update Centre, Settings, and Error Reports with zero grouping. | Hard to discover tools or see learner profile/daily time target. | Rename tab 5 to **Profile**; add compact learner summary + study-time selector + 4 clean categories: *Progress & Insights*, *Study Vault*, *Exam & Content*, *App & Data*. |
| 7 | **Design System (`core:designsystem`)** | Missing spacing/radius/elevation tokens, missing subject accent palette, overused thick warning borders and repeated `StatusPill` tags. | Inconsistent, cramped, "developer prototype" look. | New cohesive `AbhyasTokens` (calm academic palette, light + dark, tonal surfaces instead of heavy borders, restrained elevation, min `48dp` touch targets). |
| 8 | **Localization & Lint** | TopAppBar titles hardcoded in English; `strings.xml` / `values-hi/strings.xml` had 7 `UnusedResources` lint warnings; 4 `AutoboxingStateCreation` warnings. | Breaks Hindi/Hinglish polish and leaves avoidable lint noise. | Route titles & nav labels localized; replace `mutableStateOf(0)` with `mutableIntStateOf(0)` / `mutableLongStateOf(0L)`. |

## 2. Working Features That MUST Be Preserved

- All 6 modules and strict Zone 1 (content) vs Zone 2 (student-owned) Room database separation.
- Append-only `attempts` and `revision_history` records.
- `ExamEngine` versioned rules & negative marking (`SSC CGL Tier-I` + `NEET UG` + 19 registry entries).
- `MasteryEngine`, `RevisionEngine`, `MistakeClassifier`, `QuestionEngine`, `PackManifestValidator`, `ContentQualityGate`, `SearchNormalizer`.
- Transactional mock-test session persistence & auto-recovery.
- `LocalBackupManager` SHA-256 export/validate/restore.
- Offline-first bundled pack loading (`24` concepts, `160` questions, `96` cards, `14` terms).
- Unobtrusive honest draft disclosure + strict `--production` CI rejection gate.
- Zero accounts, zero ads, zero tracking, zero mandatory paid AI APIs.
