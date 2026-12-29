package `in`.abhyascore.domain.engines

import `in`.abhyascore.core.common.PackQuestion
import `in`.abhyascore.core.common.PracticeMode
import `in`.abhyascore.core.common.QuestionArchetype
import java.security.MessageDigest

data class QuestionAttemptSummary(
    val questionId: String,
    val attempts: Int,
    val incorrectCount: Int,
    val lastAttemptedAtMillis: Long
)

object QuestionEngine {

    /**
     * Generates deterministic normalized duplicate fingerprint independent of option ordering.
     */
    fun duplicateFingerprint(body: String, optionTexts: List<String>): String {
        val normBody = SearchNormalizer.normalize(body)
        val normOpts = optionTexts.map { SearchNormalizer.normalize(it) }.sorted().joinToString("|")
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$normBody::$normOpts".toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }

    fun selectQuestions(
        pool: List<PackQuestion>,
        mode: PracticeMode,
        count: Int,
        attemptHistory: Map<String, QuestionAttemptSummary>,
        bookmarkedIds: Set<String>,
        weakConceptIds: Set<String>,
        chapterIdFilter: String? = null,
        topicIdFilter: String? = null
    ): List<PackQuestion> {
        val filtered = pool.filter { q ->
            (chapterIdFilter == null || q.chapterId == chapterIdFilter) &&
                (topicIdFilter == null || q.topicId == topicIdFilter)
        }

        val candidates = when (mode) {
            PracticeMode.BOOKMARKED -> filtered.filter { it.questionId in bookmarkedIds }
            PracticeMode.INCORRECT_REPLAY -> filtered.filter {
                (attemptHistory[it.questionId]?.incorrectCount ?: 0) > 0
            }
            PracticeMode.UNSEEN_ONLY -> filtered.filter {
                (attemptHistory[it.questionId]?.attempts ?: 0) == 0
            }
            PracticeMode.WEAK_CONCEPT -> filtered.filter { it.conceptId in weakConceptIds }
                .ifEmpty { filtered }
            PracticeMode.ADAPTIVE -> filtered.sortedWith(
                compareByDescending<PackQuestion> { it.conceptId in weakConceptIds }
                    .thenBy { attemptHistory[it.questionId]?.attempts ?: 0 }
                    .thenByDescending { attemptHistory[it.questionId]?.incorrectCount ?: 0 }
                    .thenBy { it.difficultyLevel }
            )
            PracticeMode.RANDOMIZED -> filtered.shuffled()
            else -> filtered.sortedBy { it.difficultyLevel }
        }

        return candidates.take(count.coerceAtLeast(1))
    }

    fun missingArchetypes(
        questionsForConcept: List<PackQuestion>,
        recommended: Set<QuestionArchetype> = setOf(
            QuestionArchetype.CONCEPTUAL,
            QuestionArchetype.APPLICATION,
            QuestionArchetype.STATEMENT_BASED
        )
    ): Set<QuestionArchetype> {
        val present = questionsForConcept.map { it.archetype }.toSet()
        return recommended - present
    }
}
