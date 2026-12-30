package `in`.abhyascore.app.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import `in`.abhyascore.app.data.UserPreferences
import `in`.abhyascore.core.common.AppStrings
import `in`.abhyascore.core.common.LanguageCode
import `in`.abhyascore.core.database.entities.*
import `in`.abhyascore.core.designsystem.AbhyasTheme
import `in`.abhyascore.domain.engines.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class UiRedesignComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleExam = ExamEntity(
        examId = "ssc_cgl_t1",
        officialName = "SSC CGL Tier-I",
        category = "SSC",
        formatType = "CBT",
        description = "Demo",
        applicableYear = "2026",
        syllabusVersion = "v1",
        configVersion = "1",
        sourceTitle = "",
        sourceUrl = "",
        sourceDate = "2026-12-29",
        validFrom = "2026-01-01",
        validUntil = "2027-06-30",
        lastVerifiedAt = "2026-12-29",
        verificationStatus = "VERIFIED_OFFICIAL",
        staleStatus = "CURRENT",
        availableLanguagesJson = "[\"en\",\"hi\"]",
        contentAvailable = true
    )

    private val samplePlan = AdaptivePlanResult(
        continueConcept = AdaptiveConceptSnapshot("c1", "Fraction Basics", "sub_quant", "ch_pct", 1, 5, false, 0.0, 0, 0.0, false),
        continueReason = "Pick up where you left off.",
        todayTasks = listOf(
            StudyPlanTask("t1", "Revise 2 due items", "Quick recall", "Revising on time strengthens retention.", 5, StudyPlanActionType.REVISE_DUE, "revision"),
            StudyPlanTask("t2", "Learn: Fraction Basics", "Core + check", "Next unread concept.", 5, StudyPlanActionType.CONTINUE_CONCEPT, "c1")
        ),
        recommendedNext = StudyPlanTask("r1", "Try fresh unseen questions", "Transfer check", "Tests genuine readiness.", 10, StudyPlanActionType.PRACTICE_UNSEEN, "unseen"),
        difficultyGuidance = DifficultyGuidance(2, "HOLD", "Staying at your comfortable pace."),
        estimatedPlanMinutes = 10,
        dailyTargetMinutes = 30
    )

    @Test
    @Config(qualifiers = "w360dp-h640dp-mdpi")
    fun homeScreenShowsClearDailyFocusAndOneTapContinueOnCompactPhone() {
        var openedConceptId: String? = null
        composeRule.setContent {
            AbhyasTheme(darkTheme = false) {
                HomeScreen(
                    strings = AppStrings.forLanguage(LanguageCode.EN),
                    activeExam = sampleExam,
                    plan = samplePlan,
                    conceptsCount = 24,
                    completedConceptsCount = 4,
                    dueRevisionsCount = 2,
                    attempts = emptyList(),
                    onOpenExamSelector = {},
                    onOpenSearch = {},
                    onOpenConcept = { openedConceptId = it },
                    onOpenLearn = {},
                    onOpenRevision = {},
                    onPlanTaskClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Welcome back").assertIsDisplayed()
        composeRule.onNodeWithText("Today's study target").assertIsDisplayed()
        composeRule.onNodeWithText("Fraction Basics").assertIsDisplayed()
        composeRule.onNodeWithText("Continue").assertHasClickAction().performClick()
        assertEquals("c1", openedConceptId)
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp-mdpi")
    fun homeScreenRendersHindiDarkThemeOnLargeScreen() {
        composeRule.setContent {
            AbhyasTheme(darkTheme = true) {
                HomeScreen(
                    strings = AppStrings.forLanguage(LanguageCode.HI),
                    activeExam = sampleExam,
                    plan = samplePlan,
                    conceptsCount = 24,
                    completedConceptsCount = 6,
                    dueRevisionsCount = 1,
                    attempts = emptyList(),
                    onOpenExamSelector = {},
                    onOpenSearch = {},
                    onOpenConcept = {},
                    onOpenLearn = {},
                    onOpenRevision = {},
                    onPlanTaskClick = {}
                )
            }
        }
        composeRule.onNodeWithText("नमस्ते! आज की पढ़ाई शुरू करें").assertIsDisplayed()
        composeRule.onNodeWithText("आज का अध्ययन लक्ष्य").assertIsDisplayed()
    }

    @Test
    fun learnHubShowsSubjectCardsAndProgress() {
        var clickedSubject: String? = null
        val subjects = listOf(
            SubjectEntity("sub_quant", "ssc_cgl_t1", "Quantitative Aptitude", "संख्यात्मक", "Quant", 0),
            SubjectEntity("sub_polity", "ssc_cgl_t1", "Indian Polity", "राजव्यवस्था", "Polity", 1)
        )
        val chapters = listOf(
            ChapterEntity("ch_pct", "sub_quant", "Percentage", "प्रतिशत", "Pratishat", 0, "Q1")
        )
        val concepts = listOf(
            ConceptEntity("c1", "t1", "ch_pct", "sub_quant", "ssc_cgl_t1", "Fractions", "", "", "Obj", 1, "B", "D", "", "[]", "", "", "", "", "", "", "", "fractions", "1", "DRAFT", "NOT_AUDITED", "PENDING", "s1", "ORIGINAL_AUTHORED")
        )
        composeRule.setContent {
            AbhyasTheme {
                LearnHubScreen(
                    strings = AppStrings.forLanguage(LanguageCode.EN),
                    language = LanguageCode.EN,
                    activeExam = sampleExam,
                    subjects = subjects,
                    chapters = chapters,
                    concepts = concepts,
                    progressById = emptyMap(),
                    onOpenSubject = { clickedSubject = it },
                    onOpenExams = {},
                    onOpenSearch = {}
                )
            }
        }
        composeRule.onNodeWithText("Quantitative Aptitude").assertIsDisplayed().performClick()
        assertEquals("sub_quant", clickedSubject)
        composeRule.onNodeWithText("Indian Polity").assertIsDisplayed()
    }

    @Test
    fun practiceHubGroupsSixStudentIntentsAndOpensChapterPicker() {
        composeRule.setContent {
            AbhyasTheme {
                PracticeHubScreen(
                    strings = AppStrings.forLanguage(LanguageCode.EN),
                    questionsCount = 160,
                    chapters = listOf(ChapterEntity("ch_pct", "sub_quant", "Percentage", "", "", 0, "Q1")),
                    language = LanguageCode.EN,
                    bookmarksCount = 0,
                    mistakesCount = 3,
                    difficultyGuidance = DifficultyGuidance(2, "HOLD", "Balanced pace."),
                    onSelectMode = { _, _ -> },
                    onOpenMock = {},
                    onOpenExams = {}
                )
            }
        }
        composeRule.onNodeWithText("Learn through questions").assertIsDisplayed()
        composeRule.onNodeWithText("Practise a chapter").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Choose a chapter").assertIsDisplayed()
        composeRule.onNodeWithText("Percentage").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-mdpi")
    fun profileHubShowsFourGroupedToolCategoriesAndDailyTargetAdjuster() {
        var newTarget = 0
        composeRule.setContent {
            AbhyasTheme {
                ProfileHubScreen(
                    strings = AppStrings.forLanguage(LanguageCode.EN),
                    activeExam = sampleExam,
                    prefs = UserPreferences(dailyStudyMinutes = 30),
                    onDailyMinutes = { newTarget = it },
                    onNavigate = {}
                )
            }
        }
        composeRule.onNodeWithText("Progress & Insights").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Study Vault"))
        composeRule.onNodeWithText("Study Vault").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Exam & Content"))
        composeRule.onNodeWithText("Exam & Content").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("App & Data"))
        composeRule.onNodeWithText("App & Data").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("45m"))
        composeRule.onNodeWithText("45m").performClick()
        assertEquals(45, newTarget)
        assertTrue(newTarget == 45)
    }

    @Test
    fun omrBubbleSheetMarksSelectionAndCbtSectionBarRespectsLocks() {
        var marked: String? = null
        var switchedTo = -1
        composeRule.setContent {
            AbhyasTheme {
                androidx.compose.foundation.layout.Column {
                    CbtSectionLockBar(
                        sectionNames = listOf("Reasoning", "Quant"),
                        activeSectionIndex = 1,
                        lockedSectionIndices = setOf(0),
                        onSelectSection = { switchedTo = it }
                    )
                    OmrBubbleSheetCard(
                        questionNumber = 1,
                        optionIds = listOf("A", "B", "C", "D"),
                        selectedOptionId = null,
                        onSelectOption = { marked = it }
                    )
                }
            }
        }
        composeRule.onNodeWithText("Reasoning").performClick()
        assertEquals(-1, switchedTo) // locked section must ignore click
        composeRule.onNodeWithContentDescription("OMR bubble B").performClick()
        assertEquals("B", marked)
    }

    @Test
    fun examSelectorAndPackManagerRestoreHonestMetadataAndDarkSemanticColors() {
        var darkWarningBgHex = ""
        val samplePack = InstalledPackEntity(
            packId = "ssc_cgl_t1_vertical_slice_draft",
            examId = "ssc_cgl_t1",
            subjectId = "mixed",
            title = "SSC CGL Vertical Slice Draft",
            version = "0.1.0",
            versionCode = 1,
            schemaVersion = 1,
            language = "en",
            sizeBytes = 388823L,
            sha256 = "abcdef1234567890abcdef1234567890abcdef1234567890abcdef1234567890",
            signatureStatus = "BUNDLED_DRAFT_UNSIGNED",
            approvalStatus = "DRAFT",
            expertReviewStatus = "PENDING",
            conceptCount = 24,
            questionCount = 160,
            previousVersion = null,
            installedAt = 100L,
            status = "INSTALLED_BUNDLED_DEMO"
        )
        composeRule.setContent {
            AbhyasTheme(darkTheme = true) {
                val c = AbhyasTheme.colors.warningBg
                darkWarningBgHex = "%02X%02X%02X".format((c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
                androidx.compose.foundation.layout.Column {
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier.weight(1f)
                    ) {
                        ExamSelectorScreen(exams = listOf(sampleExam), activeExamId = "ssc_cgl_t1", onSelect = {})
                    }
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier.weight(1f)
                    ) {
                        PackManagerScreen(packs = listOf(samplePack))
                    }
                }
            }
        }
        composeRule.onNodeWithText("VERIFIED OFFICIAL · Checked 2026-12-29 · Valid until 2027-06-30").assertIsDisplayed()
        composeRule.onNodeWithText("Signature: BUNDLED_DRAFT_UNSIGNED · SHA-256: abcdef123456…").assertIsDisplayed()
        assertEquals("332510", darkWarningBgHex)
    }
}
