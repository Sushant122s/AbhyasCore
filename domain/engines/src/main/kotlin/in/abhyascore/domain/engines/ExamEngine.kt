package `in`.abhyascore.domain.engines

import `in`.abhyascore.core.common.ExamRegistryEntry
import `in`.abhyascore.core.common.ExamSectionRule
import `in`.abhyascore.core.common.VerificationStatus
import java.time.LocalDate
import java.time.format.DateTimeParseException

data class GradedItemInput(
    val questionId: String,
    val sectionId: String,
    val conceptId: String,
    val archetype: String,
    val difficultyLevel: Int,
    val selectedOptionId: String?,
    val correctOptionId: String,
    val timeSpentMs: Long,
    val mistakeCategory: String? = null
)

data class SectionScoreBreakdown(
    val sectionId: String,
    val sectionName: String,
    val totalQuestions: Int,
    val correct: Int,
    val incorrect: Int,
    val unattempted: Int,
    val score: Double,
    val maxMarks: Double
)

data class ExamScoreResult(
    val totalScore: Double,
    val maxMarks: Double,
    val correctCount: Int,
    val incorrectCount: Int,
    val unattemptedCount: Int,
    val accuracyPct: Double,
    val attemptRatePct: Double,
    val totalTimeMs: Long,
    val sectionBreakdown: List<SectionScoreBreakdown>,
    val topicWeaknessCounts: Map<String, Int>,
    val archetypeMistakeCounts: Map<String, Int>,
    val difficultyMistakeCounts: Map<Int, Int>,
    val mistakeCategoryCounts: Map<String, Int>,
    val limitationNotice: String
)

/**
 * Versioned examination rule engine. Never hardcodes a single exam format.
 */
object ExamEngine {

    fun isRuleStale(entry: ExamRegistryEntry, todayIso: String): Boolean {
        if (entry.verificationStatus == VerificationStatus.STALE ||
            entry.verificationStatus == VerificationStatus.EXPIRED ||
            entry.verificationStatus == VerificationStatus.NEEDS_VERIFICATION
        ) return true
        val validUntil = parseDate(entry.validUntil) ?: return true
        val today = parseDate(todayIso) ?: return false
        return today.isAfter(validUntil)
    }

    fun scoreAttempt(
        sections: List<ExamSectionRule>,
        items: List<GradedItemInput>
    ): ExamScoreResult {
        val ruleBySection = sections.associateBy { it.sectionId }
        val fallbackRule = sections.firstOrNull() ?: ExamSectionRule(
            sectionId = "default",
            sectionName = "General",
            questionCount = items.size,
            maxMarks = items.size * 2.0,
            durationMinutes = 30,
            marksCorrect = 2.0,
            marksIncorrect = -0.5,
            marksUnattempted = 0.0
        )

        var correctTotal = 0
        var incorrectTotal = 0
        var unattemptedTotal = 0
        var totalScore = 0.0
        var maxMarksTotal = 0.0
        var totalTimeMs = 0L

        val topicMisses = mutableMapOf<String, Int>()
        val archetypeMisses = mutableMapOf<String, Int>()
        val difficultyMisses = mutableMapOf<Int, Int>()
        val mistakeCounts = mutableMapOf<String, Int>()

        val grouped = items.groupBy { it.sectionId }
        val breakdowns = grouped.map { (sectionId, sectionItems) ->
            val rule = ruleBySection[sectionId] ?: fallbackRule
            var c = 0
            var w = 0
            var u = 0
            var secScore = 0.0
            for (item in sectionItems) {
                totalTimeMs += item.timeSpentMs.coerceAtLeast(0L)
                when {
                    item.selectedOptionId.isNullOrBlank() -> {
                        u++
                        secScore += rule.marksUnattempted
                    }
                    item.selectedOptionId == item.correctOptionId -> {
                        c++
                        secScore += rule.marksCorrect
                    }
                    else -> {
                        w++
                        secScore += rule.marksIncorrect
                        topicMisses[item.conceptId] = (topicMisses[item.conceptId] ?: 0) + 1
                        archetypeMisses[item.archetype] = (archetypeMisses[item.archetype] ?: 0) + 1
                        difficultyMisses[item.difficultyLevel] = (difficultyMisses[item.difficultyLevel] ?: 0) + 1
                        val cat = item.mistakeCategory ?: "UNKNOWN"
                        mistakeCounts[cat] = (mistakeCounts[cat] ?: 0) + 1
                    }
                }
            }
            val secMax = sectionItems.size * rule.marksCorrect
            correctTotal += c
            incorrectTotal += w
            unattemptedTotal += u
            totalScore += secScore
            maxMarksTotal += secMax
            SectionScoreBreakdown(
                sectionId = sectionId,
                sectionName = rule.sectionName,
                totalQuestions = sectionItems.size,
                correct = c,
                incorrect = w,
                unattempted = u,
                score = round2(secScore),
                maxMarks = round2(secMax)
            )
        }

        val attempted = correctTotal + incorrectTotal
        val accuracy = if (attempted > 0) (correctTotal * 100.0 / attempted) else 0.0
        val attemptRate = if (items.isNotEmpty()) (attempted * 100.0 / items.size) else 0.0

        return ExamScoreResult(
            totalScore = round2(totalScore),
            maxMarks = round2(maxMarksTotal),
            correctCount = correctTotal,
            incorrectCount = incorrectTotal,
            unattemptedCount = unattemptedTotal,
            accuracyPct = round2(accuracy),
            attemptRatePct = round2(attemptRate),
            totalTimeMs = totalTimeMs,
            sectionBreakdown = breakdowns,
            topicWeaknessCounts = topicMisses,
            archetypeMistakeCounts = archetypeMisses,
            difficultyMistakeCounts = difficultyMisses,
            mistakeCategoryCounts = mistakeCounts,
            limitationNotice = "Score reflects this practice session only. It is NOT a guaranteed rank or selection prediction."
        )
    }

    fun canNavigateToSection(
        sectionRule: ExamSectionRule,
        currentSectionIndex: Int,
        targetSectionIndex: Int
    ): Boolean {
        if (currentSectionIndex == targetSectionIndex) return true
        return !sectionRule.sectionalTimingLocked
    }

    private fun parseDate(iso: String): LocalDate? = try {
        if (iso.isBlank()) null else LocalDate.parse(iso)
    } catch (_: DateTimeParseException) {
        null
    }

    private fun round2(v: Double): Double = kotlin.math.round(v * 100.0) / 100.0
}
