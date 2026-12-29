package `in`.abhyascore.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import `in`.abhyascore.core.common.LanguageCode
import `in`.abhyascore.domain.engines.AdaptiveFeedbackState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.abhyasPrefs: DataStore<Preferences> by preferencesDataStore(name = "abhyas_prefs")

data class UserPreferences(
    val onboardingComplete: Boolean = false,
    val language: LanguageCode = LanguageCode.EN,
    val activeExamId: String = "ssc_cgl_t1",
    val darkMode: Boolean = false,
    val wifiOnlyDownloads: Boolean = true,
    val readingTextScalePct: Int = 100,
    val microQuizSize: Int = 3,
    val dailyStudyMinutes: Int = 30,
    val lastOpenedConceptId: String? = null,
    val adaptiveFeedback: AdaptiveFeedbackState = AdaptiveFeedbackState()
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val LANGUAGE = stringPreferencesKey("language_code")
        val ACTIVE_EXAM_ID = stringPreferencesKey("active_exam_id")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
        val TEXT_SCALE_PCT = intPreferencesKey("reading_text_scale_pct")
        val MICRO_QUIZ_SIZE = intPreferencesKey("micro_quiz_size")
        val DAILY_STUDY_MINUTES = intPreferencesKey("daily_study_minutes")
        val LAST_OPENED_CONCEPT_ID = stringPreferencesKey("last_opened_concept_id")
        val CONFUSING_IDS = stringSetPreferencesKey("fb_confusing_ids")
        val SIMPLER_IDS = stringSetPreferencesKey("fb_simpler_ids")
        val MORE_EXAMPLES_IDS = stringSetPreferencesKey("fb_more_examples_ids")
        val TOO_HARD_IDS = stringSetPreferencesKey("fb_too_hard_ids")
        val TOO_EASY_IDS = stringSetPreferencesKey("fb_too_easy_ids")
    }

    val preferencesFlow: Flow<UserPreferences> = context.abhyasPrefs.data.map { prefs ->
        UserPreferences(
            onboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: false,
            language = LanguageCode.fromCode(prefs[Keys.LANGUAGE] ?: "en"),
            activeExamId = prefs[Keys.ACTIVE_EXAM_ID] ?: "ssc_cgl_t1",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: true,
            readingTextScalePct = (prefs[Keys.TEXT_SCALE_PCT] ?: 100).coerceIn(85, 140),
            microQuizSize = (prefs[Keys.MICRO_QUIZ_SIZE] ?: 3).coerceIn(3, 5),
            dailyStudyMinutes = (prefs[Keys.DAILY_STUDY_MINUTES] ?: 30).coerceIn(15, 120),
            lastOpenedConceptId = prefs[Keys.LAST_OPENED_CONCEPT_ID]?.takeIf { it.isNotBlank() },
            adaptiveFeedback = AdaptiveFeedbackState(
                confusingConceptIds = prefs[Keys.CONFUSING_IDS] ?: emptySet(),
                simplerExplanationConceptIds = prefs[Keys.SIMPLER_IDS] ?: emptySet(),
                moreExamplesConceptIds = prefs[Keys.MORE_EXAMPLES_IDS] ?: emptySet(),
                tooHardConceptIds = prefs[Keys.TOO_HARD_IDS] ?: emptySet(),
                tooEasyConceptIds = prefs[Keys.TOO_EASY_IDS] ?: emptySet()
            )
        )
    }

    suspend fun completeOnboarding(language: LanguageCode, examId: String, dailyMinutes: Int = 30) {
        context.abhyasPrefs.edit {
            it[Keys.ONBOARDING_COMPLETE] = true
            it[Keys.LANGUAGE] = language.code
            it[Keys.ACTIVE_EXAM_ID] = examId
            it[Keys.DAILY_STUDY_MINUTES] = dailyMinutes.coerceIn(15, 120)
        }
    }

    suspend fun setLanguage(language: LanguageCode) {
        context.abhyasPrefs.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setActiveExam(examId: String) {
        context.abhyasPrefs.edit { it[Keys.ACTIVE_EXAM_ID] = examId }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.abhyasPrefs.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setWifiOnlyDownloads(enabled: Boolean) {
        context.abhyasPrefs.edit { it[Keys.WIFI_ONLY] = enabled }
    }

    suspend fun setTextScalePct(pct: Int) {
        context.abhyasPrefs.edit { it[Keys.TEXT_SCALE_PCT] = pct.coerceIn(85, 140) }
    }

    suspend fun setMicroQuizSize(size: Int) {
        context.abhyasPrefs.edit { it[Keys.MICRO_QUIZ_SIZE] = size.coerceIn(3, 5) }
    }

    suspend fun setDailyStudyMinutes(minutes: Int) {
        context.abhyasPrefs.edit { it[Keys.DAILY_STUDY_MINUTES] = minutes.coerceIn(15, 120) }
    }

    suspend fun setLastOpenedConcept(conceptId: String) {
        context.abhyasPrefs.edit { it[Keys.LAST_OPENED_CONCEPT_ID] = conceptId }
    }

    suspend fun toggleConceptFeedback(conceptId: String, kind: String) {
        context.abhyasPrefs.edit { prefs ->
            val key = when (kind) {
                "CONFUSING" -> Keys.CONFUSING_IDS
                "SIMPLER" -> Keys.SIMPLER_IDS
                "MORE_EXAMPLES" -> Keys.MORE_EXAMPLES_IDS
                "TOO_HARD" -> Keys.TOO_HARD_IDS
                "TOO_EASY" -> Keys.TOO_EASY_IDS
                else -> return@edit
            }
            val current = (prefs[key] ?: emptySet()).toMutableSet()
            if (!current.add(conceptId)) current.remove(conceptId)
            prefs[key] = current

            // Mutual exclusivity between too hard and too easy
            if (kind == "TOO_HARD" && conceptId in current) {
                prefs[Keys.TOO_EASY_IDS] = (prefs[Keys.TOO_EASY_IDS] ?: emptySet()) - conceptId
            } else if (kind == "TOO_EASY" && conceptId in current) {
                prefs[Keys.TOO_HARD_IDS] = (prefs[Keys.TOO_HARD_IDS] ?: emptySet()) - conceptId
                prefs[Keys.CONFUSING_IDS] = (prefs[Keys.CONFUSING_IDS] ?: emptySet()) - conceptId
            }
        }
    }
}
