package `in`.abhyascore.domain.engines

import kotlinx.serialization.Serializable

enum class StudyPlanActionType {
    CONTINUE_CONCEPT,
    REVISE_DUE,
    REVIEW_MISTAKES,
    PRACTICE_WEAK,
    PRACTICE_UNSEEN,
    START_FOUNDATION
}

@Serializable
data class AdaptiveConceptSnapshot(
    val conceptId: String,
    val title: String,
    val subjectId: String,
    val chapterId: String,
    val difficultyLevel: Int,
    val estimatedMinutes: Int,
    val isRead: Boolean,
    val masteryScore: Double,
    val repeatedMistakeCount: Int,
    val unseenAccuracyPct: Double,
    val hasAttempts: Boolean,
    val prerequisiteIds: List<String> = emptyList()
)

@Serializable
data class AdaptiveFeedbackState(
    val confusingConceptIds: Set<String> = emptySet(),
    val simplerExplanationConceptIds: Set<String> = emptySet(),
    val moreExamplesConceptIds: Set<String> = emptySet(),
    val tooHardConceptIds: Set<String> = emptySet(),
    val tooEasyConceptIds: Set<String> = emptySet()
)

@Serializable
data class StudyPlanTask(
    val id: String,
    val title: String,
    val subtitle: String,
    val reason: String,
    val estimatedMinutes: Int,
    val actionType: StudyPlanActionType,
    val targetId: String
)

@Serializable
data class DifficultyGuidance(
    val targetDifficulty: Int,
    val direction: String, // "LOWER", "HOLD", "RAISE"
    val reason: String
)

@Serializable
data class AdaptivePlanResult(
    val continueConcept: AdaptiveConceptSnapshot?,
    val continueReason: String,
    val todayTasks: List<StudyPlanTask>,
    val recommendedNext: StudyPlanTask?,
    val difficultyGuidance: DifficultyGuidance,
    val estimatedPlanMinutes: Int,
    val dailyTargetMinutes: Int
)

/**
 * Deterministic, offline-first adaptive learning planner.
 * Explains every recommendation using real local progress and student feedback signals.
 * Never silently modifies the student's exam goal or daily time target.
 */
object AdaptiveRecommendationEngine {

    fun buildDailyPlan(
        concepts: List<AdaptiveConceptSnapshot>,
        dueRevisionCount: Int,
        unresolvedMistakeCount: Int,
        lastOpenedConceptId: String?,
        dailyTargetMinutes: Int,
        feedback: AdaptiveFeedbackState = AdaptiveFeedbackState()
    ): AdaptivePlanResult {
        val safeTarget = dailyTargetMinutes.coerceIn(10, 180)
        if (concepts.isEmpty()) {
            return AdaptivePlanResult(
                continueConcept = null,
                continueReason = "No concepts available for the selected exam yet.",
                todayTasks = emptyList(),
                recommendedNext = null,
                difficultyGuidance = DifficultyGuidance(1, "HOLD", "Add a content pack to begin adapting difficulty."),
                estimatedPlanMinutes = 0,
                dailyTargetMinutes = safeTarget
            )
        }

        val conceptById = concepts.associateBy { it.conceptId }
        val lastOpened = lastOpenedConceptId?.let { conceptById[it] }
        val firstUnread = concepts.firstOrNull { !it.isRead }
        val weakest = concepts
            .filter { it.hasAttempts && it.masteryScore < 65.0 }
            .minByOrNull { it.masteryScore }

        val (continueTarget, continueReason) = when {
            lastOpened != null && !lastOpened.isRead ->
                lastOpened to "Pick up where you left off."
            weakest != null && weakest.conceptId in feedback.confusingConceptIds ->
                weakest to "Marked confusing — review step-by-step core idea."
            firstUnread != null ->
                firstUnread to "Next unread concept in your study order."
            weakest != null ->
                weakest to "Needs reinforcement based on recent accuracy."
            else ->
                (lastOpened ?: concepts.first()) to "Refresh this concept or test yourself with unseen questions."
        }

        val tasks = mutableListOf<StudyPlanTask>()
        var usedMinutes = 0

        fun tryAdd(task: StudyPlanTask) {
            if (tasks.size >= 3) return
            if (tasks.isEmpty() || usedMinutes + task.estimatedMinutes <= safeTarget + 5) {
                tasks += task
                usedMinutes += task.estimatedMinutes
            }
        }

        // Priority 1: Due spaced revisions
        if (dueRevisionCount > 0) {
            val revMin = (dueRevisionCount * 2).coerceIn(5, 15)
            tryAdd(
                StudyPlanTask(
                    id = "plan_revision",
                    title = "Revise $dueRevisionCount due item${if (dueRevisionCount == 1) "" else "s"}",
                    subtitle = "Quick memory recall check",
                    reason = "Revising on time strengthens long-term retention.",
                    estimatedMinutes = revMin,
                    actionType = StudyPlanActionType.REVISE_DUE,
                    targetId = "revision"
                )
            )
        }

        // Priority 2: Confusing / repeated-mistake concepts → foundational review
        val confusingTarget = concepts.firstOrNull {
            it.conceptId in feedback.confusingConceptIds ||
                it.conceptId in feedback.tooHardConceptIds ||
                it.repeatedMistakeCount >= 2
        }
        if (confusingTarget != null) {
            val prereq = confusingTarget.prerequisiteIds.firstOrNull()?.let { conceptById[it] }
            val chosen = if (prereq != null && !prereq.isRead) prereq else confusingTarget
            val reason = when {
                chosen.conceptId != confusingTarget.conceptId ->
                    "Start with prerequisite before revisiting ${confusingTarget.title}."
                confusingTarget.conceptId in feedback.confusingConceptIds ->
                    "You marked this explanation confusing — simpler view ready."
                confusingTarget.conceptId in feedback.tooHardConceptIds ->
                    "You marked this too hard — stepping back to basics."
                else ->
                    "You had ${confusingTarget.repeatedMistakeCount} repeated misses here."
            }
            tryAdd(
                StudyPlanTask(
                    id = "plan_foundation_${chosen.conceptId}",
                    title = "Review: ${chosen.title}",
                    subtitle = "Focused foundational explanation",
                    reason = reason,
                    estimatedMinutes = chosen.estimatedMinutes.coerceIn(5, 15),
                    actionType = StudyPlanActionType.START_FOUNDATION,
                    targetId = chosen.conceptId
                )
            )
        }

        // Priority 3: Continue next concept
        if (tasks.none { it.targetId == continueTarget.conceptId }) {
            tryAdd(
                StudyPlanTask(
                    id = "plan_continue_${continueTarget.conceptId}",
                    title = "Learn: ${continueTarget.title}",
                    subtitle = "Concept + quick recall check",
                    reason = continueReason,
                    estimatedMinutes = continueTarget.estimatedMinutes.coerceIn(5, 15),
                    actionType = StudyPlanActionType.CONTINUE_CONCEPT,
                    targetId = continueTarget.conceptId
                )
            )
        }

        // Priority 4: Unresolved mistakes or weak practice
        if (unresolvedMistakeCount > 0) {
            tryAdd(
                StudyPlanTask(
                    id = "plan_mistakes",
                    title = "Review $unresolvedMistakeCount mistake${if (unresolvedMistakeCount == 1) "" else "s"}",
                    subtitle = "Re-try missed questions calmly",
                    reason = "Fixing past mistakes raises unseen-question accuracy fastest.",
                    estimatedMinutes = 8,
                    actionType = StudyPlanActionType.REVIEW_MISTAKES,
                    targetId = "mistakes"
                )
            )
        } else if (weakest != null) {
            tryAdd(
                StudyPlanTask(
                    id = "plan_weak_${weakest.conceptId}",
                    title = "Practise weak area: ${weakest.title}",
                    subtitle = "Targeted pattern practice",
                    reason = "Current mastery estimate is ${weakest.masteryScore.toInt()}/100.",
                    estimatedMinutes = 10,
                    actionType = StudyPlanActionType.PRACTICE_WEAK,
                    targetId = weakest.conceptId
                )
            )
        }

        val recommendedNext = when {
            tasks.none { it.actionType == StudyPlanActionType.PRACTICE_UNSEEN } &&
                concepts.any { it.isRead } -> StudyPlanTask(
                id = "rec_unseen",
                title = "Try fresh unseen questions",
                subtitle = "Test true transfer beyond memorisation",
                reason = "Unseen accuracy shows genuine exam readiness better than repeats.",
                estimatedMinutes = 10,
                actionType = StudyPlanActionType.PRACTICE_UNSEEN,
                targetId = "unseen"
            )
            unresolvedMistakeCount > 0 -> StudyPlanTask(
                id = "rec_mistakes",
                title = "Clear your mistake list",
                subtitle = "$unresolvedMistakeCount item${if (unresolvedMistakeCount == 1) "" else "s"} waiting",
                reason = "Re-attempt missed questions to confirm the trap is gone.",
                estimatedMinutes = 8,
                actionType = StudyPlanActionType.REVIEW_MISTAKES,
                targetId = "mistakes"
            )
            else -> null
        }

        val guidance = computeDifficultyGuidance(concepts, feedback)

        return AdaptivePlanResult(
            continueConcept = continueTarget,
            continueReason = continueReason,
            todayTasks = tasks,
            recommendedNext = recommendedNext,
            difficultyGuidance = guidance,
            estimatedPlanMinutes = usedMinutes,
            dailyTargetMinutes = safeTarget
        )
    }

    fun computeDifficultyGuidance(
        concepts: List<AdaptiveConceptSnapshot>,
        feedback: AdaptiveFeedbackState
    ): DifficultyGuidance {
        val attempted = concepts.filter { it.hasAttempts }
        val avgDiff = if (attempted.isNotEmpty()) attempted.map { it.difficultyLevel }.average() else 2.0
        val avgUnseen = if (attempted.isNotEmpty()) attempted.map { it.unseenAccuracyPct }.average() else 0.0
        val repeatedTotal = attempted.sumOf { it.repeatedMistakeCount }

        return when {
            feedback.tooHardConceptIds.isNotEmpty() || feedback.confusingConceptIds.isNotEmpty() ->
                DifficultyGuidance(
                    targetDifficulty = (avgDiff.toInt() - 1).coerceAtLeast(1),
                    direction = "LOWER",
                    reason = "Stepping down gently based on your feedback so fundamentals feel clear."
                )
            attempted.isNotEmpty() && (avgUnseen < 50.0 || repeatedTotal >= 3) ->
                DifficultyGuidance(
                    targetDifficulty = (avgDiff.toInt() - 1).coerceAtLeast(1),
                    direction = "LOWER",
                    reason = "Recent misses suggest strengthening foundation before harder patterns."
                )
            feedback.tooEasyConceptIds.size >= 2 || (attempted.size >= 3 && avgUnseen >= 80.0) ->
                DifficultyGuidance(
                    targetDifficulty = (avgDiff.toInt() + 1).coerceAtMost(6),
                    direction = "RAISE",
                    reason = "Strong performance on unseen items — ready for slightly tougher exam traps."
                )
            else ->
                DifficultyGuidance(
                    targetDifficulty = avgDiff.toInt().coerceIn(1, 6),
                    direction = "HOLD",
                    reason = "Staying at your current comfortable pace while building consistency."
                )
        }
    }

    fun estimateConceptMinutes(detailedTextLength: Int, difficultyLevel: Int): Int {
        val reading = (detailedTextLength / 180).coerceIn(3, 8)
        val extra = if (difficultyLevel >= 4) 2 else 1
        return reading + extra
    }
}
