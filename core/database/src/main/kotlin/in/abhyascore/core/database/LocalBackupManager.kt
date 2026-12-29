package `in`.abhyascore.core.database

import androidx.room.withTransaction
import `in`.abhyascore.core.common.AppError
import `in`.abhyascore.core.common.AppResult
import `in`.abhyascore.core.database.entities.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest

@Serializable
data class BackupPayload(
    val profileId: String,
    val attemptCount: Int,
    val bookmarkCount: Int,
    val noteCount: Int,
    val mistakeCount: Int,
    val revisionScheduleCount: Int,
    val disputeCount: Int,
    val attemptsJson: String,
    val bookmarksJson: String,
    val notesJson: String
)

@Serializable
data class BackupEnvelope(
    val backupSchemaVersion: Int,
    val exportedAtMillis: Long,
    val sha256: String,
    val payload: BackupPayload
)

@Serializable
private data class SimpleAttemptDto(
    val attemptId: String, val profileId: String, val questionId: String,
    val questionVersion: String, val conceptId: String, val examId: String,
    val archetype: String, val difficultyLevel: Int, val mode: String,
    val selectedOptionId: String?, val correctOptionId: String, val isCorrect: Boolean,
    val responseTimeMs: Long, val confidenceLevel: String, val mistakeCategory: String?,
    val isUnseen: Boolean, val sessionId: String?, val attemptedAt: Long
)

@Serializable
private data class SimpleBookmarkDto(
    val bookmarkId: String, val profileId: String, val targetType: String,
    val targetId: String, val createdAt: Long
)

@Serializable
private data class SimpleNoteDto(
    val noteId: String, val profileId: String, val conceptId: String,
    val body: String, val highlightText: String, val createdAt: Long, val updatedAt: Long
)

/**
 * Local, account-free student backup export, integrity validation, preview, and transactional restore.
 */
class LocalBackupManager(private val database: AbhyasDatabase) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun exportBackupJson(profileId: String, nowMillis: Long): AppResult<String> = runCatching {
        val dao = database.studentDao()
        val attempts = dao.getAllAttempts(profileId).map {
            SimpleAttemptDto(
                it.attemptId, it.profileId, it.questionId, it.questionVersion, it.conceptId,
                it.examId, it.archetype, it.difficultyLevel, it.mode, it.selectedOptionId,
                it.correctOptionId, it.isCorrect, it.responseTimeMs, it.confidenceLevel,
                it.mistakeCategory, it.isUnseen, it.sessionId, it.attemptedAt
            )
        }
        val bookmarks = dao.getAllBookmarks(profileId).map {
            SimpleBookmarkDto(it.bookmarkId, it.profileId, it.targetType, it.targetId, it.createdAt)
        }
        val notes = dao.getAllNotes(profileId).map {
            SimpleNoteDto(it.noteId, it.profileId, it.conceptId, it.body, it.highlightText, it.createdAt, it.updatedAt)
        }
        val mistakes = dao.getAllMistakes(profileId)
        val schedules = dao.getAllRevisionSchedules(profileId)
        val disputes = dao.getAllDisputes(profileId)

        val payload = BackupPayload(
            profileId = profileId,
            attemptCount = attempts.size,
            bookmarkCount = bookmarks.size,
            noteCount = notes.size,
            mistakeCount = mistakes.size,
            revisionScheduleCount = schedules.size,
            disputeCount = disputes.size,
            attemptsJson = json.encodeToString(attempts),
            bookmarksJson = json.encodeToString(bookmarks),
            notesJson = json.encodeToString(notes)
        )
        val digest = sha256(json.encodeToString(payload))
        json.encodeToString(
            BackupEnvelope(
                backupSchemaVersion = 1,
                exportedAtMillis = nowMillis,
                sha256 = digest,
                payload = payload
            )
        )
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Failure(AppError.Database("Backup export failed: ${it.message}", it)) }
    )

    fun validateBackup(rawJson: String): AppResult<BackupEnvelope> = runCatching {
        val env = json.decodeFromString<BackupEnvelope>(rawJson)
        require(env.backupSchemaVersion == 1) { "Unsupported backup schema version: ${env.backupSchemaVersion}" }
        val actual = sha256(json.encodeToString(env.payload))
        require(actual == env.sha256) { "Backup integrity checksum mismatch" }
        env
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Failure(AppError.Validation("Invalid backup file: ${it.message}")) }
    )

    suspend fun restoreSafely(rawJson: String): AppResult<BackupPayload> {
        val validated = when (val res = validateBackup(rawJson)) {
            is AppResult.Success -> res.data
            is AppResult.Failure -> return res
        }
        return runCatching {
            val attempts = json.decodeFromString<List<SimpleAttemptDto>>(validated.payload.attemptsJson)
            val bookmarks = json.decodeFromString<List<SimpleBookmarkDto>>(validated.payload.bookmarksJson)
            val notes = json.decodeFromString<List<SimpleNoteDto>>(validated.payload.notesJson)
            val dao = database.studentDao()
            database.withTransaction {
                attempts.forEach {
                    dao.insertAttempt(
                        AttemptEntity(
                            it.attemptId, it.profileId, it.questionId, it.questionVersion,
                            it.conceptId, it.examId, it.archetype, it.difficultyLevel, it.mode,
                            it.selectedOptionId, it.correctOptionId, it.isCorrect, it.responseTimeMs,
                            it.confidenceLevel, it.mistakeCategory, it.isUnseen, it.sessionId, it.attemptedAt
                        )
                    )
                }
                bookmarks.forEach {
                    dao.upsertBookmark(
                        BookmarkEntity(it.bookmarkId, it.profileId, it.targetType, it.targetId, it.createdAt)
                    )
                }
                notes.forEach {
                    dao.upsertNote(
                        NoteEntity(it.noteId, it.profileId, it.conceptId, it.body, it.highlightText, it.createdAt, it.updatedAt)
                    )
                }
            }
            validated.payload
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { AppResult.Failure(AppError.Database("Restore rolled back safely: ${it.message}", it)) }
        )
    }

    private fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
