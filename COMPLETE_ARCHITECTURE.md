# Complete Architecture — AbhyasCore

**Last Updated:** 2026-12-29

## 1. Layering & Module Boundaries

```mermaid
flowchart TD
    APP[":app (Compose UI, Navigation, ViewModels, AppContainer, WorkManager)"]
    DS[":core:designsystem (Material 3 Theme, Tokens, Reusable Components)"]
    CONTENT[":core:content (Pack Reader, SHA-256 & Signature Verifier, Atomic Installer, AI Interface)"]
    DB[":core:database (Room 2.7.2, Content vs Student Tables, Backup Exporter)"]
    ENG[":domain:engines (Pure Kotlin/JVM: Exam, Question, Mastery, Revision, Mistake, Gate, Manifest, Search)"]
    COM[":core:common (Pure Kotlin/JVM: IDs, Models, Errors, Clock, Language)"]

    APP --> DS
    APP --> CONTENT
    APP --> DB
    APP --> ENG
    APP --> COM
    CONTENT --> DB
    CONTENT --> ENG
    CONTENT --> COM
    DB --> COM
    ENG --> COM
```

### Strict Dependency Rules
1. `:core:common` and `:domain:engines` have **zero Android dependencies** — enabling fast, deterministic JVM unit tests.
2. UI composables never touch Room DAOs, files, or network clients directly.
3. Student-owned data tables are logically and structurally isolated from content pack tables; content updates never `DELETE` or `REPLACE` student progress.
4. Content packs carry **data only** (JSON/SQLite/compressed diagrams). Zero DEX/JAR/native libraries/scripts are loaded from packs.
5. External AI providers sit behind `ContentDraftProvider` in `:core:content` and are never invoked during core offline learning.

## 2. Package & Data Flow

- **Base APK (`in.abhyascore.app`)**: Contains the app shell, theme, engines, exam registry, and one small bundled vertical-slice **draft** pack (`assets/packs/ssc-cgl-tier1-demo-pack/`) so a fresh offline install immediately works end-to-end.
- **Large Optional Packs (1 GB+ aggregate architecture)**: Stored in app-specific external/internal files directory (`filesDir/packs/<pack_id>/<version>/`), installed atomically via staging directory → SHA-256 & manifest signature check → schema check → database upsert inside a transaction → atomic marker flip → previous version retained for rollback until verified.
- **Preferences**: Jetpack DataStore (`abhyas_prefs`) stores selected language, active exam ID, theme mode, text scale, Wi-Fi-only download preference, and onboarding completion flag.
- **Active Test Persistence**: Every answer selection, mark-for-review, current section, and elapsed timer tick persists transactionally in Room (`test_sessions` + `test_questions`), enabling recovery after rotation, process kill, or device restart.

## 3. Navigation Architecture

Single-activity `MainActivity` hosting type-safe / route-based Navigation Compose with bottom navigation (`Home`, `Learn`, `Practice`, `Revise`, `More`) plus focused full-screen flows (Onboarding, Concept Reader, Micro-Quiz, Practice Session, Explanation, Mock Simulator, Result Analysis, Search, Analytics, Weakness Dashboard, Mistakes, Flashcards, Formulas, Downloads/Pack Manager, Update Centre, Bookmarks, Notes, History, Error Report, Backup/Restore, Settings).
