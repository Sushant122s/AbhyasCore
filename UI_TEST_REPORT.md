# UI & Automated Test Report — AbhyasCore v2

**Date:** 2026-12-29  
**Commit SHA:** `4435da582716c9a25edfd7832c0c4040c7da7851` (`4435da5`)  
**CI Run:** `https://github.com/Sushant122s/AbhyasCore/actions/runs/52470401361`

## 1. Automated Test Outcomes (Exact CI Evidence)

| Test Suite | Runner | Tests | Failures | Ignored | Duration | Status |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| `UiRedesignComposeTest` (`:app`) | Robolectric `4.14.1` (SDK `35`) + Compose `ui-test-junit4` | `5` | `0` | `0` | `10.323s` | **PASSED** |
| `DomainEnginesTest` + `AdaptiveRecommendationEngineTest` (`:domain:engines`) | JUnit 4 (JVM) | `12` | `0` | `0` | `0.146s` | **PASSED** |
| `SafePackUnpackerTest` (`:core:content`) | JUnit 4 (JVM) | `3` | `0` | `0` | `0.068s` | **PASSED** |
| `test_content_validator.py` (`tools/`) | Python `unittest` | `5` | `0` | `0` | `0.329s` | **PASSED** |
| **Total** | — | **`25`** | **`0`** | **`0`** | — | **100% PASSED** |

## 2. Compose UI Journeys Verified (`UiRedesignComposeTest.kt`)

1. **`homeScreenShowsClearDailyFocusAndOneTapContinueOnCompactPhone`** (`w360dp-h640dp-mdpi`, light theme):
   - Verified greeting, daily target, `Fraction Basics` hero card visible above the fold.
   - Verified **`Continue`** button has click action and opens concept `c1` in **1 tap**.
2. **`homeScreenRendersHindiDarkThemeOnLargeScreen`** (`w840dp-h900dp-mdpi`, dark theme, Hindi):
   - Verified Hindi greeting (`नमस्ते! आज की पढ़ाई शुरू करें`) and daily target (`आज का अध्ययन लक्ष्य`) render cleanly.
3. **`learnHubShowsSubjectCardsAndProgress`**:
   - Verified `Quantitative Aptitude` and `Indian Polity` subject cards render and tapping opens `sub_quant`.
4. **`practiceHubGroupsSixStudentIntentsAndOpensChapterPicker`**:
   - Verified student-intent grouping (`Learn through questions`, `Practise a chapter`) and chapter picker dialog opens displaying `Percentage`.
5. **`profileHubShowsFourGroupedToolCategoriesAndDailyTargetAdjuster`** (`w412dp-h915dp-mdpi`):
   - Verified `LazyColumn` scrolls cleanly through all 4 groups (`Progress & Insights`, `Study Vault`, `Exam & Content`, `App & Data`) and tapping `45m` updates daily target.

## 3. Earlier CI Failure Caught & Fixed (Audit Trail)

- **Run `52469581349` (`b67d2f3`):** Caught missing `LocalContext` import in `PrimaryScreens.kt` → fixed in `2c14ffc`.
- **Run `52469991436` (`2c14ffc`):** Caught `ProfileHubScreen` Robolectric default-small-viewport scroll assertion (`Study Vault` below initial fold) → fixed in `4435da5` using `performScrollToNode(...)` + `w412dp-h915dp-mdpi`.
- **Run `52470401361` (`4435da5`):** **All 25/25 tests passed, Lint 0 errors, Debug + Unsigned Release APKs built cleanly.**

## 4. What Was NOT Measured Yet

- Real human student usability timing (seconds-to-find tasks, first-time comprehension, TalkBack screen-reader flow) has **not** been tested with live learners yet — only automated Robolectric layout/interaction checks were run.
- Physical Android phone screenshots, rotation/kill recovery, and Airplane Mode testing remain pending founder install of `abhyascore-debug-apk`.
