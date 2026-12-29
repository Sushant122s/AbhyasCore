package `in`.abhyascore.domain.engines

import `in`.abhyascore.core.common.ClockProvider
import `in`.abhyascore.core.common.RecallRating

data class RevisionState(
    val stageIndex: Int,
    val intervalDays: Int,
    val dueAtMillis: Long,
    val lastReviewedAtMillis: Long,
    val status: String
)

/**
 * Adaptive spaced revision scheduler using configurable starting heuristic intervals:
 * Day 1 -> Day 3 -> Day 7 -> Day 14 -> Day 30.
 */
object RevisionEngine {

    val DEFAULT_INTERVALS_DAYS: List<Int> = listOf(1, 3, 7, 14, 30)

    fun scheduleInitial(
        nowMillis: Long,
        intervals: List<Int> = DEFAULT_INTERVALS_DAYS
    ): RevisionState {
        val firstInterval = intervals.firstOrNull() ?: 1
        return RevisionState(
            stageIndex = 0,
            intervalDays = firstInterval,
            dueAtMillis = nowMillis + firstInterval * ClockProvider.MILLIS_PER_DAY,
            lastReviewedAtMillis = nowMillis,
            status = "ACTIVE"
        )
    }

    fun nextSchedule(
        currentStageIndex: Int,
        rating: RecallRating,
        nowMillis: Long,
        intervals: List<Int> = DEFAULT_INTERVALS_DAYS
    ): RevisionState {
        val safeIntervals = if (intervals.isEmpty()) DEFAULT_INTERVALS_DAYS else intervals
        val nextStage = when (rating) {
            RecallRating.REMEMBERED -> (currentStageIndex + 1).coerceAtMost(safeIntervals.lastIndex)
            RecallRating.PARTIALLY_REMEMBERED -> currentStageIndex.coerceIn(0, safeIntervals.lastIndex)
            RecallRating.FORGOTTEN -> 0
        }
        val intervalDays = safeIntervals[nextStage]
        return RevisionState(
            stageIndex = nextStage,
            intervalDays = intervalDays,
            dueAtMillis = nowMillis + intervalDays * ClockProvider.MILLIS_PER_DAY,
            lastReviewedAtMillis = nowMillis,
            status = if (rating == RecallRating.REMEMBERED && nextStage == safeIntervals.lastIndex) "MATURE" else "ACTIVE"
        )
    }

    fun isDue(dueAtMillis: Long, nowMillis: Long): Boolean = dueAtMillis <= nowMillis

    /**
     * Prevents duplicate queue items when multiple records point at the same target key.
     */
    fun <T> deduplicateQueue(items: List<T>, keySelector: (T) -> String): List<T> =
        items.distinctBy(keySelector)
}
