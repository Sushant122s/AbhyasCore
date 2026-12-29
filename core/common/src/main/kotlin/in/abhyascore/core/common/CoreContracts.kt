package `in`.abhyascore.core.common

/**
 * Explicit result wrapper avoiding swallowed exceptions in repositories & installers.
 */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

sealed interface AppError {
    val message: String

    data class NotFound(override val message: String) : AppError
    data class Validation(override val message: String) : AppError
    data class Security(override val message: String) : AppError
    data class Storage(override val message: String) : AppError
    data class Compatibility(override val message: String) : AppError
    data class Database(override val message: String, val cause: Throwable? = null) : AppError
    data class Offline(override val message: String) : AppError
    data class Unknown(override val message: String, val cause: Throwable? = null) : AppError
}

/**
 * Injectable clock for deterministic spaced revision, staleness, and mastery tests.
 */
fun interface ClockProvider {
    fun nowEpochMillis(): Long

    companion object {
        val System: ClockProvider = ClockProvider { java.lang.System.currentTimeMillis() }
        const val MILLIS_PER_DAY: Long = 86_400_000L
    }
}

/**
 * Helper to select localized copy with honest English fallback when translation is absent.
 */
fun localizedText(
    language: LanguageCode,
    en: String,
    hi: String? = null,
    hinglish: String? = null
): Pair<String, Boolean> {
    return when (language) {
        LanguageCode.HI -> if (!hi.isNullOrBlank()) hi to false else en to true
        LanguageCode.HINGLISH -> if (!hinglish.isNullOrBlank()) hinglish to false else en to true
        else -> en to (language != LanguageCode.EN)
    }
}
