package `in`.abhyascore.domain.engines

import `in`.abhyascore.core.common.*
import org.junit.Assert.*
import org.junit.Test

class QuestionEngineTest {

    private fun q(
        id: String,
        cid: String,
        ch: String,
        arch: QuestionArchetype,
        diff: Int,
        body: String = "Question $id?"
    ) = PackQuestion(
        questionId = id, conceptId = cid, examId = "ssc_cgl_t1",
        subjectId = "sub_quant", chapterId = ch, topicId = "t1",
        archetype = arch, difficultyLevel = diff, bodyEn = body,
        options = listOf(
            PackQuestionOption("A", "Alpha"),
            PackQuestionOption("B", "Beta", incorrectExplanation = "Not Beta")
        ),
        correctOptionId = "A", correctExplanation = "Alpha is right",
        sourceId = "src1"
    )

    @Test
    fun duplicateFingerprintIsOrderIndependentForOptions() {
        val fp1 = QuestionEngine.duplicateFingerprint("What is 25% of 80?", listOf("20", "15", "25", "30"))
        val fp2 = QuestionEngine.duplicateFingerprint("  what is 25% of 80  ", listOf("30", "20", "25", "15"))
        assertEquals(fp1, fp2)
        val fp3 = QuestionEngine.duplicateFingerprint("What is 20% of 80?", listOf("20", "15", "25", "30"))
        assertNotEquals(fp1, fp3)
    }

    @Test
    fun selectQuestionsRespectsModesAndChapterFilter() {
        val pool = listOf(
            q("q1", "c_strong", "ch1", QuestionArchetype.DIRECT_FACTUAL, 1),
            q("q2", "c_weak", "ch1", QuestionArchetype.CONCEPTUAL, 2),
            q("q3", "c_strong", "ch2", QuestionArchetype.APPLICATION, 3),
            q("q4", "c_weak", "ch2", QuestionArchetype.NUMERICAL, 4)
        )
        val history = mapOf(
            "q1" to QuestionAttemptSummary("q1", attempts = 2, incorrectCount = 0, lastAttemptedAtMillis = 100L),
            "q3" to QuestionAttemptSummary("q3", attempts = 1, incorrectCount = 1, lastAttemptedAtMillis = 200L)
        )

        val unseen = QuestionEngine.selectQuestions(pool, PracticeMode.UNSEEN_ONLY, 5, history, emptySet(), emptySet())
        assertEquals(listOf("q2", "q4"), unseen.map { it.questionId })

        val replay = QuestionEngine.selectQuestions(pool, PracticeMode.INCORRECT_REPLAY, 5, history, emptySet(), emptySet())
        assertEquals(listOf("q3"), replay.map { it.questionId })

        val bookmarked = QuestionEngine.selectQuestions(pool, PracticeMode.BOOKMARKED, 5, history, setOf("q4"), emptySet())
        assertEquals(listOf("q4"), bookmarked.map { it.questionId })

        val adaptive = QuestionEngine.selectQuestions(pool, PracticeMode.ADAPTIVE, 4, history, emptySet(), setOf("c_weak"))
        assertEquals("q2", adaptive.first().questionId)
        assertEquals("q4", adaptive[1].questionId)

        val chFiltered = QuestionEngine.selectQuestions(pool, PracticeMode.RANDOMIZED, 5, history, emptySet(), emptySet(), chapterIdFilter = "ch1")
        assertTrue(chFiltered.all { it.chapterId == "ch1" })
        assertEquals(2, chFiltered.size)
    }

    @Test
    fun missingArchetypesFlagsGapsHonestly() {
        val qs = listOf(q("q1", "c1", "ch1", QuestionArchetype.CONCEPTUAL, 2))
        val missing = QuestionEngine.missingArchetypes(qs)
        assertEquals(setOf(QuestionArchetype.APPLICATION, QuestionArchetype.STATEMENT_BASED), missing)
    }
}
