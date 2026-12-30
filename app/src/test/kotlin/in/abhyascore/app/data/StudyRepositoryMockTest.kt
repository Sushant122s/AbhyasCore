package `in`.abhyascore.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import `in`.abhyascore.core.database.AbhyasDatabase
import `in`.abhyascore.core.database.LocalBackupManager
import `in`.abhyascore.core.database.entities.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class StudyRepositoryMockTest {

    private lateinit var db: AbhyasDatabase
    private lateinit var repo: StudyRepository
    private val json = Json { ignoreUnknownKeys = true }

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AbhyasDatabase::class.java
        ).allowMainThreadQueries().build()
        repo = StudyRepository(db, LocalBackupManager(db))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun mockSessionMapsSectionsTracksTimeAndStoresStructuredAnalysisJson() = runTest {
        repo.ensureDefaultProfile()
        db.contentDao().upsertExamRules(
            listOf(
                ExamRuleEntity("r1", "ssc_cgl_t1", "sec_ga", "General Awareness", 25, 50.0, 15, 2.0, -0.5, 0.0, true, true, 0),
                ExamRuleEntity("r2", "ssc_cgl_t1", "sec_quant", "Quantitative Aptitude", 25, 50.0, 15, 2.0, -0.5, 0.0, true, true, 1)
            )
        )
        db.contentDao().upsertQuestions(
            listOf(
                QuestionEntity(
                    "q_ga", "c_pol", "ssc_cgl_t1", "sub_polity", "ch1", "t1", "FACTUAL", 1, "en",
                    "Article 14?", "", "", "A", "Equality", "", null, "fp1", "0.1.0",
                    "DRAFT", "NOT_AUDITED", "PENDING", null, null, "s1", "ORIGINAL_AUTHORED", false, "art14"
                ),
                QuestionEntity(
                    "q_qt", "c_pct", "ssc_cgl_t1", "sub_quant", "ch2", "t2", "NUMERICAL", 2, "en",
                    "25% of 40?", "", "", "B", "10", "", "10", "fp2", "0.1.0",
                    "DRAFT", "NOT_AUDITED", "PENDING", null, null, "s1", "ORIGINAL_AUTHORED", false, "pct"
                )
            )
        )
        db.contentDao().upsertQuestionOptions(
            listOf(
                QuestionOptionEntity("q_ga", "A", 0, "Equality", "", "", ""),
                QuestionOptionEntity("q_ga", "B", 1, "Speech", "", "", "Art 19"),
                QuestionOptionEntity("q_qt", "A", 0, "8", "", "", "20%"),
                QuestionOptionEntity("q_qt", "B", 1, "10", "", "", "")
            )
        )

        val pair = repo.createOrResumeMockSession("ssc_cgl_t1", "SECTIONAL_PRACTICE", 10)
        assertNotNull(pair)
        val (session, _) = pair!!

        // Verify subject-to-section mapping persisted correctly
        val tqs = db.studentDao().getTestQuestions(session.sessionId).associateBy { it.questionId }
        assertEquals(0, tqs["q_ga"]?.sectionIndex)
        assertEquals(1, tqs["q_qt"]?.sectionIndex)

        // Persist answers with tracked time spent and timer checkpoint
        repo.persistMockSelection(session, "q_ga", "A", false, remainingSeconds = 500L, timeSpentDeltaMs = 15_000L)
        repo.persistMockSelection(session, "q_qt", "A", true, remainingSeconds = 480L, timeSpentDeltaMs = 45_000L)
        repo.persistMockTimerTick(session, remainingSeconds = 465L, activeQuestionId = "q_qt", elapsedDeltaMs = 15_000L)

        val updatedSession = db.studentDao().getTestSession(session.sessionId)!!
        assertEquals(465L, updatedSession.remainingSeconds)

        val result = repo.submitMockSession(updatedSession)
        assertEquals(1.5, result.score, 0.001) // +2.0 - 0.5
        assertEquals(4.0, result.maxMarks, 0.001)
        assertEquals(1, result.correctCount)
        assertEquals(1, result.incorrectCount)

        val parsed = json.decodeFromString<MockResultAnalysisDto>(result.analysisJson)
        assertEquals(75_000L, parsed.totalTimeMs)
        assertEquals(2, parsed.sectionBreakdown.size)
        assertEquals(1, parsed.topicWeaknessCounts["c_pct"])
        assertTrue(parsed.limitationNotice.contains("NOT a guaranteed rank"))
    }

    @Test
    fun getAllPrerequisitesMapLoadsDependencyLinksInSingleQuery() = runTest {
        db.contentDao().upsertPrerequisites(
            listOf(
                ConceptPrerequisiteEntity("c2", "c1"),
                ConceptPrerequisiteEntity("c3", "c1"),
                ConceptPrerequisiteEntity("c3", "c2")
            )
        )
        val map = repo.getAllPrerequisitesMap()
        assertEquals(listOf("c1"), map["c2"])
        assertEquals(setOf("c1", "c2"), map["c3"]?.toSet())
    }
}
