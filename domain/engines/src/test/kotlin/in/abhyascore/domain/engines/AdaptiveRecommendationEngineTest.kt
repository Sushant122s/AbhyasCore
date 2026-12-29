package `in`.abhyascore.domain.engines

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveRecommendationEngineTest {

    private val sampleConcepts = listOf(
        AdaptiveConceptSnapshot("c1", "Fraction Basics", "s1", "ch1", 1, 5, isRead = false, masteryScore = 0.0, repeatedMistakeCount = 0, unseenAccuracyPct = 0.0, hasAttempts = false),
        AdaptiveConceptSnapshot("c2", "Percent Change", "s1", "ch1", 2, 7, isRead = true, masteryScore = 42.0, repeatedMistakeCount = 2, unseenAccuracyPct = 35.0, hasAttempts = true, prerequisiteIds = listOf("c1")),
        AdaptiveConceptSnapshot("c3", "Successive Change", "s1", "ch1", 3, 8, isRead = false, masteryScore = 0.0, repeatedMistakeCount = 0, unseenAccuracyPct = 0.0, hasAttempts = false)
    )

    @Test
    fun prioritizesDueRevisionAndPrerequisiteFoundation() {
        val plan = AdaptiveRecommendationEngine.buildDailyPlan(
            concepts = sampleConcepts,
            dueRevisionCount = 3,
            unresolvedMistakeCount = 2,
            lastOpenedConceptId = "c3",
            dailyTargetMinutes = 30,
            feedback = AdaptiveFeedbackState(confusingConceptIds = setOf("c2"))
        )
        assertEquals("c3", plan.continueConcept?.conceptId)
        assertEquals(StudyPlanActionType.REVISE_DUE, plan.todayTasks.first().actionType)
        assertTrue(plan.todayTasks.any { it.actionType == StudyPlanActionType.START_FOUNDATION && it.targetId == "c1" })
        assertEquals("LOWER", plan.difficultyGuidance.direction)
        assertTrue(plan.todayTasks.all { it.reason.isNotBlank() })
    }

    @Test
    fun raisesDifficultyWhenUnseenAccuracyIsStrong() {
        val strong = listOf(
            AdaptiveConceptSnapshot("c1", "A", "s1", "ch1", 2, 5, true, 88.0, 0, 90.0, true),
            AdaptiveConceptSnapshot("c2", "B", "s1", "ch1", 2, 5, true, 85.0, 0, 85.0, true),
            AdaptiveConceptSnapshot("c3", "C", "s1", "ch1", 2, 5, true, 92.0, 0, 88.0, true)
        )
        val plan = AdaptiveRecommendationEngine.buildDailyPlan(
            concepts = strong,
            dueRevisionCount = 0,
            unresolvedMistakeCount = 0,
            lastOpenedConceptId = null,
            dailyTargetMinutes = 20
        )
        assertEquals("RAISE", plan.difficultyGuidance.direction)
        assertNotNull(plan.recommendedNext)
        assertEquals(StudyPlanActionType.PRACTICE_UNSEEN, plan.recommendedNext?.actionType)
    }

    @Test
    fun handlesEmptyConceptsGracefully() {
        val plan = AdaptiveRecommendationEngine.buildDailyPlan(
            concepts = emptyList(),
            dueRevisionCount = 0,
            unresolvedMistakeCount = 0,
            lastOpenedConceptId = null,
            dailyTargetMinutes = 30
        )
        assertTrue(plan.todayTasks.isEmpty())
        assertEquals("HOLD", plan.difficultyGuidance.direction)
    }

    @Test
    fun respectsTooHardFeedbackWithoutSilentlyChangingDailyTarget() {
        val plan = AdaptiveRecommendationEngine.buildDailyPlan(
            concepts = sampleConcepts,
            dueRevisionCount = 0,
            unresolvedMistakeCount = 0,
            lastOpenedConceptId = "c2",
            dailyTargetMinutes = 45,
            feedback = AdaptiveFeedbackState(tooHardConceptIds = setOf("c2"))
        )
        assertEquals(45, plan.dailyTargetMinutes)
        assertEquals("LOWER", plan.difficultyGuidance.direction)
    }
}
