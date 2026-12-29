package `in`.abhyascore.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import `in`.abhyascore.core.common.LanguageCode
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
    val microQuizSize: Int = 3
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
    }

    val preferencesFlow: Flow<UserPreferences> = context.abhyasPrefs.data.map { prefs ->
        UserPreferences(
            onboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: false,
            language = LanguageCode.fromCode(prefs[Keys.LANGUAGE] ?: "en"),
            activeExamId = prefs[Keys.ACTIVE_EXAM_ID] ?: "ssc_cgl_t1",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: true,
            readingTextScalePct = (prefs[Keys.TEXT_SCALE_PCT] ?: 100).coerceIn(85, 140),
            microQuizSize = (prefs[Keys.MICRO_QUIZ_SIZE] ?: 3).coerceIn(3, 5)
        )
    }

    suspend fun completeOnboarding(language: LanguageCode, examId: String) {
        context.abhyasPrefs.edit {
            it[Keys.ONBOARDING_COMPLETE] = true
            it[Keys.LANGUAGE] = language.code
            it[Keys.ACTIVE_EXAM_ID] = examId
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
}
