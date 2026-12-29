package `in`.abhyascore.core.content

import `in`.abhyascore.core.common.AppResult
import `in`.abhyascore.core.common.PackConcept
import `in`.abhyascore.core.common.PackQuestion

/**
 * Provider-independent AI drafting boundary.
 * Core offline student learning NEVER depends on any implementation of this interface.
 * No API keys may be embedded in the Android APK.
 */
interface ContentDraftProvider {
    val providerName: String
    suspend fun draftConceptOutline(examId: String, topicTitle: String): AppResult<PackConcept>
    suspend fun draftQuestionVariations(conceptId: String, count: Int): AppResult<List<PackQuestion>>
}

/**
 * Default offline-only provider keeping the Android runtime strictly AI-independent.
 */
object DisabledOfflineDraftProvider : ContentDraftProvider {
    override val providerName: String = "DISABLED_OFFLINE_ONLY"

    override suspend fun draftConceptOutline(examId: String, topicTitle: String): AppResult<PackConcept> =
        AppResult.Failure(`in`.abhyascore.core.common.AppError.Offline("AI drafting is strictly offline-authoring only and disabled inside the student app."))

    override suspend fun draftQuestionVariations(conceptId: String, count: Int): AppResult<List<PackQuestion>> =
        AppResult.Failure(`in`.abhyascore.core.common.AppError.Offline("AI drafting is strictly offline-authoring only and disabled inside the student app."))
}
