package `in`.abhyascore.domain.engines

import `in`.abhyascore.core.common.ConfidenceLevel
import `in`.abhyascore.core.common.MistakeCategory
import `in`.abhyascore.core.common.QuestionArchetype

data class MistakeDiagnosisInput(
    val isCorrect: Boolean,
    val questionBody: String,
    val archetype: QuestionArchetype,
    val responseTimeMs: Long,
    val confidenceLevel: ConfidenceLevel,
    val selfReportedCategory: MistakeCategory? = null
)

/**
 * Explainable mistake diagnosis. Never pretends certainty when evidence is insufficient;
 * falls back honestly to MistakeCategory.UNKNOWN.
 */
object MistakeClassifier {

    private val negationRegex = Regex("\\b(not|except|incorrect|false|cannot|never|neither)\\b", RegexOption.IGNORE_CASE)

    fun diagnose(input: MistakeDiagnosisInput): MistakeCategory? {
        if (input.isCorrect) return null
        if (input.selfReportedCategory != null) return input.selfReportedCategory

        return when {
            input.confidenceLevel == ConfidenceLevel.LOW && input.responseTimeMs < 8_000L ->
                MistakeCategory.GUESSING
            input.responseTimeMs < 4_500L ->
                MistakeCategory.TIME_PRESSURE
            input.archetype == QuestionArchetype.INCORRECT_STATEMENT ||
                (negationRegex.containsMatchIn(input.questionBody) && input.confidenceLevel == ConfidenceLevel.HIGH) ->
                MistakeCategory.MISREAD_NEGATION
            input.archetype == QuestionArchetype.EXAM_SPECIFIC ->
                MistakeCategory.EXAM_TRAP
            input.archetype == QuestionArchetype.FORMULA_BASED && input.confidenceLevel == ConfidenceLevel.MEDIUM ->
                MistakeCategory.FORMULA_SELECTION_ERROR
            input.archetype == QuestionArchetype.NUMERICAL ->
                MistakeCategory.CALCULATION_ERROR
            input.archetype == QuestionArchetype.COMPARISON ||
                input.archetype == QuestionArchetype.MATCH_FOLLOWING ->
                MistakeCategory.SIMILAR_CONCEPT_CONFUSION
            else -> MistakeCategory.UNKNOWN
        }
    }
}
