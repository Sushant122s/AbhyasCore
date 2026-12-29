package `in`.abhyascore.domain.engines

import `in`.abhyascore.core.common.ClockProvider
import `in`.abhyascore.core.common.ConfidenceLevel
import kotlinx.serialization.Serializable
import kotlin.math.min
import kotlin.math.round

@Serializable
data class AttemptSignal(
    val isCorrect: Boolean,
    val archetype: String,
    val difficultyLevel: Int,
    val isUnseen: Boolean,
    val attemptedAtMillis: Long,
    val confidenceLevel: ConfidenceLevel = ConfidenceLevel.NOT_PROVIDED
)

@Serializable
data class MasteryEstimate(
    val score: Double,
    val level: String,
    val totalAttempts: Int,
    val distinctDays: Int,
    val distinctArchetypes: Int,
    val unseenAccuracyPct: Double,
    val delayedRecall7dPct: Double,
    val delayedRecall30dPct: Double,
    val repeatedMistakeCount: Int,
    val factors: Map<String, Double>,
    val explanation: String,
    val isHeuristicNotice: String = "Estimate uses configurable product heuristics, NOT a scientifically proven probability of exam success."
)

/**
 * Explainable mastery model. Refuses to declare mastery after a single lucky correct answer.
 */
object MasteryEngine {

    private const val MIN_ATTEMPTS_FOR_MASTERED = 6
    private const val MIN_DAYS_FOR_MASTERED = 2
    private const val MIN_ARCHETYPES_FOR_MASTERED = 2

    fun evaluate(
        attempts: List<AttemptSignal>,
        nowMillis: Long,
        targetArchetypeCount: Int = 3
    ): MasteryEstimate {
        if (attempts.isEmpty()) {
            return MasteryEstimate(
                score = 0.0,
                level = "NOT_STARTED",
                totalAttempts = 0,
                distinctDays = 0,
                distinctArchetypes = 0,
                unseenAccuracyPct = 0.0,
                delayedRecall7dPct = 0.0,
                delayedRecall30dPct = 0.0,
                repeatedMistakeCount = 0,
                factors = emptyMap(),
                explanation = "No attempts recorded yet."
            )
        }

        val correctCount = attempts.count { it.isCorrect }
        val overallAcc = correctCount.toDouble() / attempts.size
        val distinctDays = attempts.map { it.attemptedAtMillis / ClockProvider.MILLIS_PER_DAY }.distinct().size
        val distinctArchetypes = attempts.map { it.archetype }.distinct().size

        val unseen = attempts.filter { it.isUnseen }
        val unseenAcc = if (unseen.isNotEmpty()) unseen.count { it.isCorrect }.toDouble() / unseen.size else overallAcc

        val last7 = attempts.filter { nowMillis - it.attemptedAtMillis <= 7L * ClockProvider.MILLIS_PER_DAY }
        val last7Acc = if (last7.isNotEmpty()) last7.count { it.isCorrect }.toDouble() / last7.size else 0.0

        val last30 = attempts.filter { nowMillis - it.attemptedAtMillis <= 30L * ClockProvider.MILLIS_PER_DAY }
        val last30Acc = if (last30.isNotEmpty()) last30.count { it.isCorrect }.toDouble() / last30.size else 0.0

        val avgDiff = attempts.map { it.difficultyLevel }.average().coerceIn(1.0, 6.0)
        val sorted = attempts.sortedBy { it.attemptedAtMillis }
        var repeatedMistakes = 0
        for (i in 1 until sorted.size) {
            if (!sorted[i].isCorrect && !sorted[i - 1].isCorrect) {
                repeatedMistakes++
            }
        }
        val wrongRatio = (attempts.size - correctCount).toDouble() / attempts.size

        // Explainable weighted factors totaling up to 100 points
        val accuracyPts = overallAcc * 25.0
        val unseenPts = unseenAcc * 20.0
        val archetypePts = min(1.0, distinctArchetypes.toDouble() / targetArchetypeCount.coerceAtLeast(1)) * 15.0
        val spacingPts = min(1.0, distinctDays.toDouble() / 3.0) * 15.0
        val difficultyPts = (avgDiff / 6.0) * 10.0
        val volumePts = min(1.0, attempts.size.toDouble() / 8.0) * 10.0
        val stabilityPts = (1.0 - wrongRatio).coerceIn(0.0, 1.0) * 5.0
        val penalty = min(15.0, repeatedMistakes * 5.0)

        val rawScore = (accuracyPts + unseenPts + archetypePts + spacingPts + difficultyPts + volumePts + stabilityPts - penalty)
            .coerceIn(0.0, 100.0)

        val level = when {
            attempts.size < 3 -> "EARLY_EXPOSURE"
            rawScore >= 82.0 &&
                attempts.size >= MIN_ATTEMPTS_FOR_MASTERED &&
                distinctDays >= MIN_DAYS_FOR_MASTERED &&
                distinctArchetypes >= MIN_ARCHETYPES_FOR_MASTERED &&
                unseenAcc >= 0.7 -> "CONSISTENT_MASTERY"
            rawScore >= 65.0 -> "DEVELOPING"
            rawScore >= 40.0 -> "FRAGILE"
            else -> "NEEDS_FOUNDATION"
        }

        val capNote = if (attempts.size < MIN_ATTEMPTS_FOR_MASTERED || distinctDays < MIN_DAYS_FOR_MASTERED) {
            " More spaced multi-day attempts needed before consistent mastery."
        } else ""

        val factors = linkedMapOf(
            "Accuracy (max 25)" to round1(accuracyPts),
            "Unseen Accuracy (max 20)" to round1(unseenPts),
            "Archetype Variety (max 15)" to round1(archetypePts),
            "Multi-Day Spacing (max 15)" to round1(spacingPts),
            "Difficulty Exposure (max 10)" to round1(difficultyPts),
            "Evidence Volume (max 10)" to round1(volumePts),
            "Stability (max 5)" to round1(stabilityPts),
            "Repeated Mistake Penalty" to -round1(penalty)
        )

        return MasteryEstimate(
            score = round1(rawScore),
            level = level,
            totalAttempts = attempts.size,
            distinctDays = distinctDays,
            distinctArchetypes = distinctArchetypes,
            unseenAccuracyPct = round1(unseenAcc * 100.0),
            delayedRecall7dPct = round1(last7Acc * 100.0),
            delayedRecall30dPct = round1(last30Acc * 100.0),
            repeatedMistakeCount = repeatedMistakes,
            factors = factors,
            explanation = "Based on ${attempts.size} attempt(s) across $distinctDays day(s) and $distinctArchetypes archetype(s).$capNote"
        )
    }

    private fun round1(v: Double): Double = round(v * 10.0) / 10.0
}
