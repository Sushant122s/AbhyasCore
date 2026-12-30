# ABHYASCORE MASTER DEEP AUDIT

**Audit Date:** 2026-12-30  
**Repository:** `https://github.com/Sushant122s/AbhyasCore` (**`PUBLIC`**)  
**Audited Branch / HEAD Commit:** `main` @ `b7ba663bad456e8b38c6698825691b6b5ec4bba1` (`b7ba663`)  
**Backup Branch:** `backup/pre-ui-redesign` @ `0371ac4`  
**Live GitHub Pre-Release:** `v0.1.0-alpha-debug` (targets commit `4435da5`, debug-signed testing APK — behind current `HEAD` by 2 commits: `0ed8ab7`, `b7ba663`)  
**Latest Verified CI Run:** `52507074664` (`SUCCESS`, commit `b7ba663`)  
**Audit Scope:** Full source-level inspection of all 128 tracked files across 6 Gradle modules, 24 navigation routes, 2 content packs/registries, 3 Python tools, 2 GitHub Actions workflows, 7 test files + Python suite, security/API-level compatibility, and documentation drift. *(Not a README audit — no `README.md` exists in this repo.)*

---

## 1. Executive Summary & Honest Readiness Verdict

| Dimension | Verdict | Summary |
| :--- | :--- | :--- |
| **Core Architecture & Build Health** | **STRONG (CI-Verified)** | 6 cohesive modules (`7,616` main LOC, `830` test LOC), clean dependency graph, green GitHub Actions CI (`35/35` automated tests passing, `0` lint errors, `52` warnings). |
| **API 24/25 Compatibility (`minSdk = 24`)** | **DEFECT FOUND (CRITICAL)** | Uses `java.util.Base64`, `java.time.LocalDate`, and `java.time.Instant` (all **API 26+**) with **no** `coreLibraryDesugaring` configured. Will crash on Android 7.0/7.1 (API 24–25) devices. |
| **OTA Content Update Pipeline** | **DEFECT FOUND (CRITICAL)** | `RemoteContentManifestClient.verifyCatalogJson()` verifies the ECDSA signature over raw JSON **including** the `signatureBase64` field itself (impossible to validly sign without canonicalization). `PackDownloadWorker` is never enqueued, creates a duplicate DB instance, and stops at `STAGED_VERIFIED` without promoting/importing into Room. Live remote URLs & public key are empty (fails closed). |
| **Local Backup & Restore** | **PARTIAL / DATA LOSS BUG (HIGH)** | Exports/restores only `attempts`, `bookmarks`, and `notes`. Computes counts for `mistakes`, `revision_schedules`, and `content_disputes` without serializing or restoring them (or `revision_history`, `concept_progress`, `test_sessions`, `test_questions`, `test_results`). Contradicts `BACKUP_AND_RECOVERY_PLAN.md`. |
| **Exam Simulator (CBT / OMR)** | **PARTIAL (MEDIUM)** | `CbtSectionLockBar` and `OmrBubbleSheetCard` UI components exist and pass unit tests, but sections are hardcoded for `ssc_cgl_t1`, switching sections does not filter questions or enforce 15-min per-section timers, `timeSpentMs` is always `0L`, scoring always uses `rules.firstOrNull()`, and `analysisJson` stores a plain text disclaimer instead of structured JSON. |
| **Content Packs & Approval Governance** | **DRAFT ONLY (BLOCKED)** | `ssc-cgl-vertical-slice` (`24` concepts, `160` questions, `96` cards, `14` terms) is byte-for-byte mirrored into `app/src/main/assets/` with `0` checksum mismatches, **but** all `185` items are `DRAFT` / `PENDING` expert review, `0` questions have Hindi/Hinglish stems/options, `0` are marked `isHighRisk`, and `19/21` exams in `exams.json` are `NEEDS_VERIFICATION` stubs with zero content. |
| **Release / Signing / Physical Device** | **NOT READY (BLOCKED)** | `0` GitHub Actions secrets, no permanent `.jks` keystore, `release` build has `isMinifyEnabled = false`, `release.yml` never publishes a GitHub Release despite `contents: write`, and **zero physical Android device testing** has been performed. |

**Overall Production Readiness:** **NOT PRODUCTION-READY** — suitable today strictly as an **engineering alpha / internal debug prototype** with strong offline-first domain foundations and clear, fixable defects documented below.

---

## 2. Repository Hygiene & Missing Standard Files

- **Tracked files:** `128` (`git ls-files`), clean working tree on `main` @ `b7ba663`.
- **Commits:** `8` total (`b6630a5` → `0371ac4` → `b67d2f3` → `2c14ffc` → `4435da5` → `8c30bb5` → `0ed8ab7` → `b7ba663`).
- **CI History (8 runs):** `6` `SUCCESS`, `2` `FAILURE` (both fixed transparently: `52469581349` missing `LocalContext` import; `52469991436` `ProfileHubScreen` Robolectric viewport scroll).
- **Secrets Scan (re-run 2026-12-30):** `BAD_FILES=0`, `SECRET_HITS=0` (checked `.jks`, `.keystore`, `.p12`, `.pem`, `.key`, `.pk8`, `signing.properties`, `secrets.properties`, `local.properties`, `.env`, `google-services.json`, plus AWS/Google/GitHub/OpenAI/Slack/private-key regexes).
- **Missing Repository Files Identified:**
  - `README.md` — **Missing** (especially notable since repo is now `PUBLIC`).
  - `LICENSE` — **Missing** (public repo has no declared license/all-rights-reserved notice).
  - `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` — **Missing** (only `gradle/wrapper/gradle-wrapper.properties` exists; CI works only because `gradle/actions/setup-gradle@v4` downloads Gradle `8.11.1`).
  - `core/database/schemas/` — **Missing** (`AbhyasDatabase.kt` sets `exportSchema = true` and `core/database/build.gradle.kts:28` sets `schemaDirectory("$projectDir/schemas")`, yet no generated `1.json` schema snapshot is committed in Git to support future Room migration tests).

---

## 3. Module-by-Module Deep Audit

### Module Inventory & Code Volume

| Module | Main Files | Main LOC | Test Files | Test LOC | Runtime Type |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `:core:common` | `4` | `582` | `0` | `0` | Pure Kotlin/JVM |
| `:domain:engines` | `9` | `1,008` | `3` | `335` | Pure Kotlin/JVM |
| `:core:database` | `5` | `984` | `0` | `0` | Android Library (Room `2.7.2` + KSP) |
| `:core:content` | `4` | `716` | `2` | `155` | Android Library |
| `:core:designsystem` | `2` | `631` | `0` | `0` | Android Library (Compose Material 3) |
| `:app` | `11` | `3,695` | `2` | `340` | Android Application |
| **Total** | **`35`** | **`7,616`** | **`7`** | **`830`** | 6 modules (no circular deps) |

---

### 3.1 `:core:common` (4 files, 582 LOC, 0 unit tests)
- `Enums.kt`, `CoreContracts.kt`, `AppStrings.kt`, `PackModels.kt`
- **Working:** Clean serializable domain enums (`LanguageCode` supporting EN/HI/Hinglish + 10 regional languages, 9-state `ApprovalStatus`, `LicenseStatus`, `VerificationStatus`, `ExamFormatType`, `ExamCategory`, 18 `QuestionArchetype`s, 6 `DifficultyLevel`s, 12 `MistakeCategory`s, `RecallRating`, `ConfidenceLevel`, `TestSessionStatus`, 13 `PracticeMode`s, 8 `DisputeIssueType`s), `AppResult` sealed hierarchy, injectable `ClockProvider`, honest `localizedText()` fallback helper.
- **Gaps / Findings:**
  - `AppStrings.forLanguage()` only has translations for `EN`, `HI`, `HINGLISH` (the 10 regional `LanguageCode` values silently fall through to `else -> EN`), and only covers ~17 top-level strings — most screen labels remain hardcoded in English inside `:app`.
  - `0` dedicated unit tests for `LanguageCode.fromCode()`, `DifficultyLevel.fromRank()`, `ApprovalStatus.isProductionPublishable()`, or `localizedText()`.

### 3.2 `:domain:engines` (9 files, 1,008 LOC, 3 test files / 15 tests)
- **Files:** `ExamEngine.kt`, `MasteryEngine.kt`, `RevisionEngine.kt`, `MistakeClassifier.kt`, `QuestionEngine.kt`, `AdaptiveRecommendationEngine.kt`, `PackManifestValidator.kt`, `ContentQualityGate.kt`, `SearchNormalizer.kt`.
- **Working:** Pure Kotlin/JVM with zero Android imports; clean, deterministic, explainable algorithms.
- **Defects & Unwired Code:**
  - **[CRITICAL — API 24/25 Crash]** `ExamEngine.kt:6-7` uses `java.time.LocalDate` and `DateTimeParseException` (**API 26+**).
  - **[CRITICAL — API 24/25 Crash]** `PackManifestValidator.kt:4` uses `java.time.Instant` (**API 26+**).
  - **[UNWIRED]** `ContentQualityGate` is only invoked in unit tests (`DomainEnginesTest.kt:172`), never during runtime pack import (`BundledContentLoader.kt`).
  - **[UNWIRED]** `ExamEngine.isRuleStale()` is only invoked in unit tests (`DomainEnginesTest.kt:67-68`), never shown as a UI staleness warning.
  - **[UNWIRED]** `ExamEngine.canNavigateToSection()` is only invoked in unit tests (`DomainEnginesTest.kt:43`), never called in `MockSimulatorScreen`.
  - **[UNWIRED]** `QuestionEngine.missingArchetypes()` is only invoked in unit tests (`QuestionEngineTest.kt:71`).
  - **[DUPLICATED]** `QuestionEngine.selectQuestions()` is bypassed by `StudyRepository.buildPracticeSession()`, which duplicates the exact filtering/sorting logic inline (`StudyRepository.kt:335-349`).
  - **[DEAD / UNTESTED]** `RevisionEngine.deduplicateQueue()` has **0 references** in the entire repository (neither app nor tests).
  - **[BEHAVIOR GAP]** `ExamEngine.scoreAttempt()` assigns `maxMarks = sectionItems.size * rule.marksCorrect` accurately per section, **but** `MistakeClassifier.diagnose()` never detects `TERMINOLOGY_CONFUSION`, `CONCEPTUAL_MISUNDERSTANDING`, or `CARELESS_MISTAKE` automatically unless self-reported — and the UI has no self-report mistake category picker.
  - **[BEHAVIOR GAP]** `AdaptiveRecommendationEngine.kt:139` supports prerequisite-first review, **but** `AbhyasRootApp.kt:125-138` never populates `prerequisiteIds` in `AdaptiveConceptSnapshot`, making that branch dead in production!

### 3.3 `:core:database` (5 files, 984 LOC, 0 module tests; 2 Robolectric tests in `:app`)
- **Files:** `AbhyasDatabase.kt`, `LocalBackupManager.kt`, `dao/Daos.kt`, `entities/ContentEntities.kt`, `entities/StudentEntities.kt`.
- **Working:** Strict two-zone separation (`13` Zone-1 content/registry tables vs `14` Zone-2 student-owned tables = `27` Room entities), `fallbackToDestructiveMigration()` intentionally omitted, append-only `attempts` and `revision_history` (`OnConflictStrategy.IGNORE`).
- **Defects & Gaps:**
  - **[HIGH — DATA LOSS IN BACKUP]** `LocalBackupManager.kt:78-145`:
    - Computes counts for `mistakes`, `revisionSchedules`, and `contentDisputes`, **but does NOT serialize or restore** `mistakes`, `revision_schedules`, `revision_history`, `concept_progress`, `test_sessions`, `test_questions`, `test_results`, or `content_disputes`!
    - Only `attempts`, `bookmarks`, and `notes` are actually exported & restored.
    - Directly contradicts `BACKUP_AND_RECOVERY_PLAN.md`, which claims all 12 student-owned tables are exported.
  - **[HIGH — MISSING SCHEMA SNAPSHOT]** `AbhyasDatabase` specifies `exportSchema = true` and `core/database/build.gradle.kts:28` points to `$projectDir/schemas`, yet `core/database/schemas/` does not exist in Git. Without `1.json`, future automated Room `MigrationTestHelper` verification is blocked.
  - **[MEDIUM — SCALE LIMITATION FOR 1 GB+ PACKS]** `ContentDao.getAllConcepts()` and `getAllQuestions()` load **entire tables into memory** for `StudyRepository.searchAll()` (`StudyRepository.kt:475-478`). For large 1 GB+ content packs, SQLite FTS4/FTS5 or paginated `LIKE` queries will be required to avoid OOM on low-RAM phones.
  - **[MEDIUM — NO MIGRATION TESTS]** Only `version = 1` exists; `Migration` code and migration tests are `NOT IMPLEMENTED`.

### 3.4 `:core:content` (4 files, 716 LOC, 2 test files / 7 tests)
- **Files:** `BundledContentLoader.kt`, `ContentDraftProvider.kt`, `RemoteOtaClients.kt`, `SafePackUnpacker.kt`.
- **Working:** Clean `ContentDraftProvider` boundary with `DisabledOfflineDraftProvider` default, Zip Slip path-traversal guard, forbidden executable extension blocklist (`.dex`, `.jar`, `.so`, `.apk`, `.sh`, `.bat`, `.exe`, `.py`, `.js`, `.php`, `.class`), `2.2×` storage safety multiplier, HTTPS-only `SecureUrlPolicy`, fail-closed `PinnedEcdsaSignatureVerifier`.
- **Defects & Gaps:**
  - **[CRITICAL — CRYPTOGRAPHIC SIGNATURE BUG]** `RemoteOtaClients.kt:107-111`:
    ```kotlin
    val sigOk = signatureVerifier.verify(
        manifestCanonicalBytes = rawJson.toByteArray(Charsets.UTF_8),
        keyId = catalog.signatureKeyId,
        signatureBase64 = catalog.signatureBase64
    )
    ```
    Passing the **entire raw JSON including `signatureBase64` itself** makes real ECDSA signing/verification mathematically impossible unless the signature fields are removed/canonicalized into a separate signing payload (e.g., signing `manifest.json` bytes or detached `catalog.sig`) before verification! *(Note: `RemoteOtaClientsTest.kt:39` passed only because the test used a fake lambda verifier ignoring `manifestCanonicalBytes`!)*
  - **[CRITICAL — API 24/25 Crash]** `SafePackUnpacker.kt:16` imports `java.util.Base64` (**API 26+**). Crashes on Android 7.0/7.1 (`minSdk = 24`). Use `android.util.Base64` or enable core library desugaring.
  - **[MEDIUM — BLANK SHA-256 BYPASS]** `ResumableFileDownloader.kt:190`: `if (expectedSha256.isNotBlank() && !actualHash.equals(...))` skips SHA-256 verification when `expectedSha256` is empty. Remote downloads should fail closed on missing/non-64-hex SHA-256.
  - **[MEDIUM — BUNDLED PACK UPGRADE BLINDNESS]** `BundledContentLoader.kt:30-33` checks `if (installed == null || contentDao.countConcepts() == 0)` and never checks whether a newer bundled `versionCode` exists. Existing installs will never receive updated bundled demo content on app upgrade.
  - **[MEDIUM — `ContentDraftProvider` UNWIRED]** `AppContainer.kt:37` instantiates `DisabledOfflineDraftProvider`, never referenced elsewhere.
  - **[MEDIUM — `BundledContentLoader` HASH SCOPE]** `BundledContentLoader.kt:187` hashes only `manifestRaw` bytes for `InstalledPackEntity.sha256` and never verifies `checksums.json` against the other bundled asset files.
  - **[LOW — `ResumableFileDownloader` UNTESTED]** No unit/mock-server test covers HTTP `Range` resume, `200` fallback reset, corrupt SHA-256 deletion, cancellation, or insufficient-storage failure.
  - **[LOW — `SafePackUnpacker.promoteAtomically()` UNTESTED]** Atomic rename, backup creation, and rollback on failure have zero automated tests.

### 3.5 `:core:designsystem` (2 files, 631 LOC, 0 unit tests)
- **Files:** `AbhyasTheme.kt`, `Components.kt`.
- **Working:** Cohesive "Calm Academic Studio" light/dark tokens (`AbhyasSpacing`, `AbhyasRadius`), subject accents (Quant Teal, Polity Indigo, General Sage), `680.dp` responsive width cap (`AbhyasResponsiveColumn`), Devanagari-balanced line heights, `48dp` minimum touch targets on key buttons/rows, `GentleDraftNotice` replacing loud warning banners.
- **Findings:**
  - `DraftContentBanner` and `EmptyStateCard` are thin legacy alias wrappers delegating to `GentleDraftNotice` and `GuidedEmptyState`.
  - No Compose snapshot/accessibility tests exist directly inside `:core:designsystem`.
  - Some hardcoded dark-contrast pairings on `AbhyasWarningBg` (`#FFF6E6`), `AbhyasSuccessBg` (`#E6F5EC`), and `AbhyasErrorBg` (`#FDECEC`) are static light colors — when `darkTheme = true`, surfaces using `AbhyasWarningBg` / `AbhyasSuccessBg` / `AbhyasErrorBg` (e.g., `HomeScreen` due-revision banner, `ConceptDetailScreen` mistakes box, `CleanInlineQuestionCard` answer tint, `OfflineReadyChip`) render **bright pastel light cards inside a dark screen** instead of dark-mode semantic container colors! *(Real dark-theme visual defect!)*

### 3.6 `:app` (11 main files / 3,695 LOC, 2 test files / 8 tests)
- **Files:** `AbhyasCoreApp.kt`, `AppContainer.kt`, `MainActivity.kt`, `data/PreferencesStore.kt`, `data/StudyRepository.kt`, `data/PackDownloadWorker.kt`, `ui/AbhyasRootApp.kt`, `ui/PrimaryScreens.kt`, `ui/RevisionAndExamScreens.kt`, `ui/UtilityScreens.kt`, `ui/ExamModeComponents.kt`.
- **Build / Dependency Bloat & Config Issues:**
  - `androidx.navigation:navigation-compose:2.8.9` is declared (`app/build.gradle.kts:88`) and **never imported or used** (custom `backStack` list in `AbhyasRootApp.kt` is used instead).
  - `androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0` is declared (`app/build.gradle.kts:85`) — **zero `ViewModel` classes** exist; all state sits inside the 565-line `AbhyasRootApp` composable.
  - `app/build.gradle.kts:39-40`: Release build sets `isMinifyEnabled = false` and `isShrinkResources = false` (R8/ProGuard hardening disabled; `proguard-rules.pro` inactive).
  - `AndroidManifest.xml:29-37`: `FileProvider` is declared pointing to `backups/` and `updates/`, **never used** anywhere in Kotlin code (Backup UI currently exposes raw JSON text in an `OutlinedTextField` rather than Android SAF document picker / share sheet).
  - `AndroidManifest.xml:10`: `android:allowBackup="false"` triggers Android Lint warning `DataExtractionRules` on Android 12+ (`@xml/data_extraction_rules` missing).
- **Real Runtime & UX Bugs in `:app`:**
  1. **[HIGH — System Back Button Exits App]** No `BackHandler` in `AbhyasRootApp.kt`. Pressing Android's hardware/gesture back button from `ConceptDetail`, `PracticeSession`, or `MockSimulator` exits the app instead of popping `backStack`.
  2. **[HIGH — Cold-Start Onboarding Flash]** `MainActivity.kt:18` calls `preferencesFlow.collectAsState(initial = UserPreferences())` where `onboardingComplete` defaults to `false`. Returning users briefly see `OnboardingScreen` before DataStore emits.
  3. **[HIGH — `PackDownloadWorker` Unwired & Incomplete]** `PackDownloadWorker.enqueue()` has **0 callers**. `doWork()` calls `AbhyasDatabase.create(applicationContext)` directly (separate instance from `AppContainer.database`), never verifies manifest signature inside the worker, never calls `SafePackUnpacker.promoteAtomically()`, never imports unpacked JSON into Room Zone 1, and deletes `finalZip` right after staging.
  4. **[HIGH — `MockSimulatorScreen` Incomplete Exam Logic]**
     - `StudyRepository.kt:381` puts all questions in `sectionIndex = 0`; `submitMockSession()` (`StudyRepository.kt:417`) scores every question using `rules.firstOrNull()` instead of mapping `subjectId` → `sectionId`.
     - `StudyRepository.kt:429`: `timeSpentMs` is always `0L`.
     - `RevisionAndExamScreens.kt:372`: `CbtSectionLockBar` hardcodes `listOf("Reasoning", "Awareness", "Quant", "English")` for `ssc_cgl_t1`, does **not** filter questions per section, does **not** enforce 15-min per-section timers, and does **not** call `ExamEngine.canNavigateToSection()`.
     - `RevisionAndExamScreens.kt:308`: countdown timer does not periodically persist `remainingSeconds` (only saves on option tap/flag), so force-killing without tapping resets the clock.
     - `StudyRepository.kt:445`: stores `scoreRes.limitationNotice` plain text in `TestResultEntity.analysisJson` instead of real topic/archetype/difficulty/mistake JSON breakdown.
  5. **[MEDIUM — `HomeScreen` Fabricated Study Minutes & Dead Params]**
     - `PrimaryScreens.kt:57-61`: `todayMinutesDone = (count * 2).coerceAtMost(plan.dailyTargetMinutes)` estimates `2 min` per attempt instead of summing real `responseTimeMs` or reading time.
     - `PrimaryScreens.kt:67`: `onOpenMistakes` and `onOpenPracticeMode` are unused dead parameters (1 occurrence each — declaration only).
  6. **[MEDIUM — `AbhyasRootApp` Missing `prerequisiteIds` & Stale Clock]**
     - `AbhyasRootApp.kt:125-138` omits `prerequisiteIds` when constructing `AdaptiveConceptSnapshot`, disabling prerequisite-first study planning.
     - `AbhyasRootApp.kt:115` caches `nowMillis` with `remember(schedules.size, attempts.size)` — does not refresh as clock advances across days.
     - `RevisionAndExamScreens.kt:44` calls `System.currentTimeMillis()` directly during composition.
  7. **[MEDIUM — Hardcoded Version / Dispute / Trust Flags]**
     - `AbhyasRootApp.kt:464`: `hasTrustedKey = false` hardcoded (should inspect keyring).
     - `AbhyasRootApp.kt:471, 483`: `appVersionCode = 1` hardcoded (should use `BuildConfig.VERSION_CODE`).
     - `UtilityScreens.kt:364`: `"v0.1.0-alpha (build 1)"` hardcoded (should use `BuildConfig.VERSION_NAME` / `VERSION_CODE`).
     - `StudyRepository.kt:309`: `submitDispute` hardcodes `contentVersion = "0.1.0-draft"`.
  8. **[MEDIUM — `ConceptDetailScreen` TTS Leak & Missing Mistake Self-Tag]**
     - `PrimaryScreens.kt:507`: Tapping `Listen` repeatedly creates a new `TextToSpeech` instance without calling `shutdown()` on the prior instance.
     - No UI control in `PracticeSessionScreen` lets a student self-tag `MistakeCategory` after an incorrect answer.
  9. **[MEDIUM — Regressions Introduced in UI v2 Redesign]**
     - `ExamSelectorScreen` (`UtilityScreens.kt`) dropped `verificationStatus`, `lastVerifiedAt`, and `validUntil` metadata display (verified absent by source scan).
     - `PackManagerScreen` (`UtilityScreens.kt`) dropped `signatureStatus` and `sha256` display (verified absent by source scan).
  10. **[MEDIUM — Incomplete Hindi/Hinglish Localization]**
      - `AbhyasRootApp.kt:540-564`: `screenTitle()` is almost entirely hardcoded English.
      - `PrimaryScreens.kt` (`CleanInlineQuestionCard`, `PracticeSessionScreen`) renders `q.bodyEn` / `opt.textEn` ignoring selected `hi` / `hinglish` language.
      - Most buttons, section headings, empty states, dialogs, and snackbars in `PrimaryScreens.kt`, `RevisionAndExamScreens.kt`, and `UtilityScreens.kt` are hardcoded English.

---

## 4. Complete Screen-by-Screen Audit (All 24 Routes + Onboarding)

| # | Route / Screen | File | Real Data Wired? | Main Gap / Status |
| :---: | :--- | :--- | :---: | :--- |
| 0 | `OnboardingScreen` | `UtilityScreens.kt` | Yes (DataStore) | Flashes briefly on cold start for returning users (`MainActivity.kt:18`). |
| 1 | `Screen.Home` | `PrimaryScreens.kt` | Yes | Clean v2 layout; **Compose-tested**; fabricated `count * 2` minutes, dark-theme pastel due card, 2 unused params. |
| 2 | `Screen.Learn` | `PrimaryScreens.kt` | Yes | Subject cards with real counts; **Compose-tested**; hardcoded English labels. |
| 3 | `Screen.SubjectDetail` | `PrimaryScreens.kt` | Yes | Real chapter progress & est. time; no Compose UI test yet. |
| 4 | `Screen.ChapterDetail` | `PrimaryScreens.kt` | Yes | Ordered concept list + chapter practice CTA; no Compose UI test yet. |
| 5 | `Screen.ConceptDetail` | `PrimaryScreens.kt` | Yes | Rich teaching flow + 5 adaptive chips + notes/bookmark/TTS; TTS leak on repeat tap; dark-theme pastel warning card; **no** separate Diagram Learning full view; **no** Compose UI test. |
| 6 | `Screen.Practice` | `PrimaryScreens.kt` | Yes | 6 intent cards + modal Chapter Picker; **Compose-tested**; `ADAPTIVE`/`TIMED`/`EXAM_PATTERN`/`MIXED_TOPIC`/`CUSTOM` modes exist in enum & repo but aren't directly reachable from the 6 cards. |
| 7 | `Screen.PracticeSession` | `PrimaryScreens.kt` | Yes | Real scoring, confidence, option breakdown, diagnosis, bookmark, report; hardcoded English options (`opt.textEn`), no self-report mistake picker, no Compose UI test. |
| 8 | `Screen.Revise` | `RevisionAndExamScreens.kt` | Yes | Due today vs Upcoming queue + recall ratings; `System.currentTimeMillis()` in composition; dark-theme pastel card; no Compose UI test. |
| 9 | `Screen.MockSimulator` | `RevisionAndExamScreens.kt` | Partial | Palette + submit dialog + `CbtSectionLockBar` + `OmrBubbleSheetCard` (**components Compose-tested**); sections hardcoded, no per-section filter/timer, timer not persisted on tick, no `isRuleStale` warning, `timeSpentMs=0`. |
| 10 | `Screen.Profile` | `UtilityScreens.kt` | Yes | 4 grouped sections + daily target selector; **Compose-tested**. |
| 11 | `Screen.ExamSelector` | `UtilityScreens.kt` | Yes | 21 exams; **regression:** dropped `verificationStatus` / `lastVerifiedAt` / `validUntil` metadata. |
| 12 | `Screen.Search` | `UtilityScreens.kt` | Yes | Unicode + Hinglish aliases + glossary; loads full tables into RAM (`getAllConcepts()`/`getAllQuestions()`). |
| 13 | `Screen.Analytics` | `UtilityScreens.kt` | Yes | Unseen vs overall accuracy, subject bars, mastery avg; no archetype/difficulty/7d/30d recall charts despite Room storing those columns. |
| 14 | `Screen.Mistakes` | `UtilityScreens.kt` | Yes | Grouped counts + replay button; does not let users mark a mistake `resolved` or inspect remediation hints (`MistakeCategory.remediationHint`). |
| 15 | `Screen.Weakness` | `UtilityScreens.kt` | Yes | Sorted concepts `< 65` mastery estimate; works offline. |
| 16 | `Screen.Vault` | `UtilityScreens.kt` | Yes | `96` cards (`FLASHCARD`/`FORMULA`/`TRAP`/`EXCEPTION`), filterable & flippable. |
| 17 | `Screen.Packs` | `UtilityScreens.kt` | Yes | Shows installed draft pack; **regression:** dropped `sha256` & `signatureStatus`; no pack delete/rollback/storage UI. |
| 18 | `Screen.Updates` | `UtilityScreens.kt` | Partial | Wired to real HTTPS clients & `downloadTasks`/`updateHistory` tables; remote URLs/key empty, hardcoded `"v0.1.0-alpha (build 1)"` & `hasTrustedKey = false`. |
| 19 | `Screen.Bookmarks` | `UtilityScreens.kt` | Yes | Shows concept & question bookmarks; tapping a **question** bookmark is disabled (`enabled = b.targetType == "CONCEPT"`). |
| 20 | `Screen.Notes` | `UtilityScreens.kt` | Yes | List + delete offline notes; no inline edit or concept deep-link. |
| 21 | `Screen.History` | `UtilityScreens.kt` | Yes | Past mock scores + recent 30 attempts; tapping a mock result does not open detailed result analysis. |
| 22 | `Screen.Dispute` | `UtilityScreens.kt` | Yes | Offline queue; `contentVersion` hardcoded to `"0.1.0-draft"`. |
| 23 | `Screen.Backup` | `UtilityScreens.kt` | Partial | Raw JSON textbox (no Android SAF file picker/share); **data-loss bug** omits 8 of 11 student data tables. |
| 24 | `Screen.Settings` | `UtilityScreens.kt` | Yes | Language, daily target, dark mode, Wi-Fi-only, text scale, quiz size, clear all data dialog. |

---

## 5. Content Packs, Registry & Validator Audit

### 5.1 Mirror & Integrity Verification (Verified 2026-12-30)
- `content-packs/exam-registry/exams.json` ↔ `app/src/main/assets/exam-registry/exams.json`: **SHA-256 MATCH** (`19,483` B).
- `content-packs/ssc-cgl-vertical-slice/` ↔ `app/src/main/assets/packs/ssc-cgl-vertical-slice/`: **ALL 7 files SHA-256 MATCH**:
  - `manifest.json` (`790` B), `concepts.json` (`77,686` B), `questions.json` (`276,615` B), `cards.json` (`29,626` B), `terminology.json` (`4,041` B), `sources.json` (`855` B), `checksums.json` (`533` B).
- `checksums.json` verification: **`6` entries checked, `0` mismatches**.
- `manifest.sizeBytes` (`388,823`) **matches exact sum** of the 5 data JSON files (`388,823`).

### 5.2 Exam Registry (`exams.json`)
- **Total exams:** `21` (`SSC: 4`, `BANKING: 4`, `ENGINEERING: 2`, `UNIVERSITY: 2`, `RAILWAY: 2`, `DEFENCE: 2`, `TEACHING: 2`, `STATE_PSC: 2`, `MEDICAL: 1`).
- **Formats:** `CBT: 13`, `OMR: 7`, `HYBRID: 1`.
- **Verification status:** `VERIFIED_OFFICIAL: 2` (`ssc_cgl_t1`, `neet_ug`), **`NEEDS_VERIFICATION: 19`** (empty sections & dates).
- **Content populated:** **`1/21`** (`ssc_cgl_t1` only; `20/21` have `0` content).
- **Honesty observation:** Notice `ssc_cgl_t1` and `neet_ug` carry `"verificationStatus": "VERIFIED_OFFICIAL"` based on web search summaries on `2026-12-29`, without storing an archived official PDF notice checksum — these should still be re-verified directly against the official SSC/NTA PDFs before public launch.

### 5.3 SSC CGL Vertical Slice Pack (`ssc_cgl_t1_vertical_slice_draft`)
- **Hierarchy:** `2` subjects (`sub_quant`, `sub_polity`), `6` chapters, `6` topics, **`24` concepts** (`19` with prerequisites, `24` with ASCII diagram specs, `24` with table specs), **`160` questions** (`112` Quant / `48` Polity), **`96` cards** (`24` each: `FLASHCARD`, `FORMULA`, `TRAP`, `EXCEPTION`), **`14` bilingual terms**, **`2` sources**.
- **Quality checks verified:**
  - `0` missing `commonTrap` fields; `0` missing `incorrectExplanation` fields; `0` duplicate fingerprints.
  - `79/160` questions include deterministic `verificationExpr` arithmetic checks — **all `79` pass**.
  - Min `2`, max `6` distinct archetypes per concept; `0` orphan concepts.
- **Content Quality & Coverage Gaps Found:**
  - **Approval status:** `24/24` concepts, `160/160` questions, `14/14` terms = **`DRAFT`** (`expertReviewStatus = PENDING`). Production gate **correctly blocks all `185` items** (`exit 1`).
  - **Hindi / Hinglish gap:** `titleHi` and `titleHinglish` exist on `24/24` concepts, **but `bodyHi = 0/160`, `bodyHinglish = 0/160`, `optHi = 0/160`**, and `96/96` cards are `en` only.
  - **Answer key skew:** `A: 49` (30.6%), `B: 45` (28.1%), `C: 42` (26.3%), **`D: 24` (15.0%)** — option `D` is significantly under-used.
  - **Difficulty gap:** `{1: 18, 2: 60, 3: 58, 4: 22, 5: 2}` — **`0` Level 6 (`ADVANCED_MIXED`)** questions and only `2` Level 5 (`EXAM_TRAP`) questions.
  - **Unused archetypes (6/18):** `ASSERTION_REASON`, `CORRECT_STATEMENT`, `DATA_INTERPRETATION`, `DIAGRAM_BASED`, `MULTI_CONCEPT`, `TABLE_BASED` have `0` items.
  - **`isHighRisk` gap:** **`0/160`** questions are tagged `isHighRisk = true`, including statutory/constitutional Polity items.

### 5.4 Python Tooling Audit (`tools/`)
- `tools/content_validator.py` (`280` lines): Zero external deps; checks forbidden extensions, manifest fields, sources, concepts, prerequisites, options/explanations, duplicates, math `verificationExpr`, and `--production` gate.
  - **Gaps:** Does **NOT** verify an existing `checksums.json` (only writes it with `--write-checksums`); does **NOT** check `difficultyLevel` range (`1..6`), `exams.json` `sections` fields (`questionCount`, `marksCorrect`, `marksIncorrect`), or `content-packs/` ↔ `app/src/main/assets/` byte parity!
- `tools/build_vertical_slice.py`: Clean deterministic generator (verified exact mirror).
- `tools/build_ota_manifest.py`: Properly blocks draft packs in `content-catalog` mode (`exit 1`) and enforces HTTPS URLs. **Note:** Produces raw JSON with empty `signatureKeyId`/`signatureBase64` — needs canonical detached signing aligned with the `RemoteContentManifestClient` fix!

---

## 6. Test Suite & CI/CD Audit

### 6.1 Exact Test Inventory & Verified Outcomes (`35/35 PASSED` in CI `52507074664` / Local)

| Suite / File | Tests | Failures | Status | What Is Actually Tested |
| :--- | :---: | :---: | :--- | :--- |
| `domain/engines/.../DomainEnginesTest.kt` | `8` | `0` | **CI-Verified** | `ExamEngine` scoring & staleness, `MasteryEngine`, `RevisionEngine`, `MistakeClassifier`, `PackManifestValidator`, `ContentQualityGate`, `SearchNormalizer` |
| `domain/engines/.../AdaptiveRecommendationEngineTest.kt` | `4` | `0` | **CI-Verified** | Due revision & prereq priority, raising difficulty, empty list, `tooHard` feedback |
| `domain/engines/.../QuestionEngineTest.kt` | `3` | `0` | **CI-Verified** | Option-order-independent fingerprint, selection modes/chapter filter, `missingArchetypes` |
| `core/content/.../SafePackUnpackerTest.kt` | `3` | `0` | **CI-Verified** | Zip Slip rejection, safe JSON extract + SHA-256 length, fail-closed unknown key |
| `core/content/.../RemoteOtaClientsTest.kt` | `4` | `0` | **CI-Verified** | HTTPS URL policy, unsigned/untrusted fail-closed, accepted mock verifier + downgrade block, `AppReleaseManifest` SHA & version check *(uses fake lambda verifier — does NOT catch raw-JSON signature bug!)* |
| `app/.../UiRedesignComposeTest.kt` | `6` | `0` | **CI-Verified** | Home compact light, Home large Hindi dark, LearnHub subjects, PracticeHub intents + chapter picker, ProfileHub 4 groups + `45m`, CBT lock + OMR bubble `B` |
| `app/.../LocalBackupAndDatabaseTest.kt` | `2` | `0` | **CI-Verified** | Zone 1 upsert preserves Zone 2 attempts/notes; backup export/checksum/tamper-reject/restore/dedupe *(does NOT test the missing 8 tables!)* |
| `tools/test_content_validator.py` | `5` | `0` | **Local + CI Verified** | Valid draft, draft blocked in prod, wrong math caught, `.dex` blocked, duplicate detected |
| **Total** | **`35`** | **`0`** | **100% PASS** | `:app` = `8/8` (`12.715s`), `:core:content` = `7/7` (`0.231s`), `:domain:engines` = `15/15` (`0.215s`), Python = `5/5` (`0.229s`) |

### 6.2 Significant Untested Areas
- **0 tests** in `:core:common`, `:core:database`, `:core:designsystem`.
- **No Room migration tests** (and no exported `1.json` schema).
- **No tests** for `StudyRepository` (`recordAttempt`, `markConceptRead`, `recordRevisionReview`, `createOrResumeMockSession`, `submitMockSession`), `PreferencesStore`, `BundledContentLoader`, `PackDownloadWorker`, `ResumableFileDownloader`, `SafePackUnpacker.promoteAtomically()`, or real ECDSA P-256 signing/verification round-trip!
- **No Compose UI tests** for `18+` screens (Onboarding, SubjectDetail, ChapterDetail, ConceptDetail, PracticeSession, Revise, Vault, Mistakes, Weakness, MockSimulator end-to-end, Analytics, Search, ExamSelector, Packs, Updates, Bookmarks, Notes, History, Dispute, Backup, Settings).
- **No `BackHandler`, process-death recovery, Airplane Mode, TalkBack, or physical-device tests.**

### 6.3 Android Lint (`lint-results-debug.xml` from Run `52507074664`)
- **Errors / Fatal:** **`0`** (`abortOnError = true`).
- **Warnings:** **`52`** total:
  - `GradleDependency`: `45` (newer library versions available)
  - `AndroidGradlePluginVersion`: `6` (newer AGP available)
  - `DataExtractionRules`: `1` (`AndroidManifest.xml` uses deprecated `android:allowBackup` without `android:dataExtractionRules` for Android 12+)

### 6.4 CI/CD Workflow Audit (`.github/workflows/`)
- **`ci.yml`:** Solid core pipeline, **gaps:** no check for `content-packs/` ↔ `app/src/main/assets/` drift; secret scan only checks `*.jks`/`*.keystore`/`signing.properties` (misses `.p12`/`.pem`/`.key`/`.env`/regexes); deprecated `setup-java@v4` / Node 20 action warnings; relies on network-fetched Gradle `8.11.1` (no `gradlew`).
- **`release.yml`:**
  - Declares `permissions: contents: write`, **but contains no step that creates a GitHub Release** (only calls `actions/upload-artifact@v4`).
  - `production-signed` mode skips unit tests & lint before assembling the release APK.
  - `debug-prerelease` hardcodes `--version-code 1` and `--min-supported 1`.

---

## 7. Documentation Drift Audit

| Document | Drift / Issue Found |
| :--- | :--- |
| `BACKUP_AND_RECOVERY_PLAN.md` | Claims 12 student-owned tables are exported; actual `LocalBackupManager` exports only **3** (`attempts`, `bookmarks`, `notes`). |
| `DATABASE_SCHEMA.md` | Claims schema is exported in `:core:database/schemas/`; directory is **missing** from Git. |
| `docs/PROJECT_EXECUTION_STATUS.md` | Stale (still references `b6630a5` / `0371ac4` / run `52460521502`, predates UI v2, OTA, CBT/OMR). |
| `docs/GITHUB_ACCESS_AND_BUILD_STATUS.md` | Stale (points to `4435da5` / run `52470401361`, predates `0ed8ab7` & `b7ba663`). |
| `UI_REDESIGN_COMPLETION_REPORT.md` / `UI_TEST_REPORT.md` / `SCREEN_COVERAGE_MATRIX.md` | Pre-date `0ed8ab7` & `b7ba663`; `UI_TEST_REPORT` still says `25/25` tests instead of `35/35`. |
| `CHANGELOG.md` | Not updated for UI v2 (`b67d2f3`–`4435da5`), OTA (`0ed8ab7`), or CBT/OMR (`b7ba663`). |
| `docs/REMAINING_WORK_AND_BLOCKERS.md` | Lists items already partially done (`QuestionEngineTest`, `LocalBackupAndDatabaseTest`, OMR/CBT UI components) without reflecting remaining real bugs. |
| `README.md` / `LICENSE` | **Completely missing** in a `PUBLIC` repository. |

---

## 8. Prioritized Remediation Plan (Actionable Engineering Backlog)

### P0 — Critical Bugs (Fix Before Any External Beta / Android 7 Testing)
1. **Fix API 24/25 crashes:** Enable `coreLibraryDesugaring` OR replace `java.util.Base64` (`SafePackUnpacker.kt:16`), `java.time.LocalDate` (`ExamEngine.kt:6`), and `java.time.Instant` (`PackManifestValidator.kt:4`) with API-24-safe implementations.
2. **Fix OTA signature canonicalization:** Separate the signed payload from the signature envelope (detached `.sig` or canonical stripped JSON) in both `RemoteOtaClients.kt:107-111` and `tools/build_ota_manifest.py`, and add a **real** ECDSA P-256 generate→sign→verify unit test.
3. **Fix `LocalBackupManager` data loss:** Serialize & restore all student-owned tables (`mistakes`, `revision_schedules`, `revision_history`, `concept_progress`, `test_sessions`, `test_questions`, `test_results`, `content_disputes`) inside `withTransaction`, and expand `LocalBackupAndDatabaseTest`.
4. **Enforce non-blank SHA-256 in `ResumableFileDownloader.kt:190`** (fail closed if hash missing or not 64 hex chars).

### P1 — High-Priority Functional & UX Fixes
5. **Add `BackHandler`** in `AbhyasRootApp.kt` + hold splash until DataStore emits real `UserPreferences` (eliminate onboarding flash).
6. **Complete `PackDownloadWorker`:** Reuse `AppContainer.database` (or singleton DB), verify manifest signature, call `SafePackUnpacker.promoteAtomically()`, import unpacked JSON into Zone 1 tables, and wire enqueue/cancel/retry buttons inside `UpdateCentreScreen` & `PackManagerScreen`.
7. **Complete real Exam Simulator rules:** Read section list/locks from `ExamRuleEntity` (not hardcoded strings), map questions to sections, run real per-section timers + `ExamEngine.canNavigateToSection()`, persist `remainingSeconds` & `timeSpentMs`, save real structured JSON in `TestResultEntity.analysisJson`, and show `ExamEngine.isRuleStale()` warnings.
8. **Fix dark-mode pastel surfaces:** Add dark-mode semantic container tokens for Warning/Success/Error cards in `AbhyasTheme.kt`.
9. **Wire `prerequisiteIds`** into `AdaptiveConceptSnapshot` (`AbhyasRootApp.kt:125`), fix `HomeScreen` `todayMinutesDone` to use real `responseTimeMs` (or label honestly), remove dead params, fix `ConceptDetailScreen` TTS shutdown leak, and restore v1 `verificationStatus`/`lastVerifiedAt`/`validUntil` (`ExamSelectorScreen`) and `sha256`/`signatureStatus` (`PackManagerScreen`).
10. **Enable `BuildConfig` values** in `AbhyasRootApp.kt`, `UtilityScreens.kt`, and `StudyRepository.submitDispute()`.
11. **Commit `core/database/schemas/1.json`**, fix `BundledContentLoader` `versionCode` upgrade check, and add `content_validator.py` checks for existing `checksums.json`, `difficultyLevel`, `exams.json` rule fields, and `content-packs/` ↔ `assets/` parity.

### P2 — Polish, Hardening & Scale
12. Add `README.md`, `LICENSE`, `gradlew` wrapper, and Android 12+ `data_extraction_rules.xml`.
13. Fix `release.yml` (add unit tests + lint gate, read version from Gradle, add actual GitHub Release publish step) and expand `ci.yml` secret scan + asset-drift check.
14. Enable R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) on `release` after testing keep rules in CI; remove unused `navigation-compose` / `lifecycle-viewmodel-compose` deps (or adopt them properly!).
15. Add SQLite FTS4/FTS5 search before scaling beyond small packs (1 GB+ readiness).
16. Reconcile all stale status docs (`PROJECT_EXECUTION_STATUS.md`, `GITHUB_ACCESS_AND_BUILD_STATUS.md`, `CHANGELOG.md`, UI reports).
17. External founder blockers: offline `.jks` keystore, offline ECDSA P-256 OTA keypair + static HTTPS URL, qualified subject-expert review of `185` draft items, full Hindi/Hinglish prose translations, balanced option `D` & Level 5–6 questions, legal/DPDP review, and physical Android device testing.

---

## 9. Verification Evidence Summary (2026-12-30)

- **Source inspection:** Direct reads of Gradle configs, manifest, security XMLs, workflows, `:core:common`, `:domain:engines`, `:core:database`, `:core:content`, `:core:designsystem`, `:app` UI/data, and `tools/`.
- **Local Python verification (exact run 2026-12-30):**
  - `tools/test_content_validator.py`: **`Ran 5 tests in 0.229s — OK`**
  - `tools/content_validator.py` (draft): **`VALIDATION PASSED` (`DRAFT_EXIT=0`)**
  - `tools/content_validator.py --production`: **`VALIDATION FAILED (185 error(s))`** (draft gate working)
  - `deep_audit.py`: verified `7/7` asset mirror SHA-256 matches, `6/6` `checksums.json` matches, exact `sizeBytes = 388,823`, module LOC, registry/pack stats, and lint XML (`0` errors, `52` warnings).
  - Secret scan: **`BAD_FILES=0 SECRET_HITS=0`**.
- **Latest Cloud CI (`52507074664`, commit `b7ba663`):** `SUCCESS` — `35/35` tests passed, `0` lint errors (`52` warnings), Debug APK SHA-256 `3d1ed7dffbc51f865e4ec6ab9d6ad636113c87cd9a9698c4e2e6268a5cb9f903`, Unsigned Release APK SHA-256 `9c24fa2b019f9ebb3a3ccf1f277db497013951adbd8389822518217a6b35cc63`.
- **Not run in this audit:** Local Gradle build (4 GB RAM host, no `ANDROID_HOME`), physical Android device testing, live remote OTA fetch (no URL/key provisioned).
