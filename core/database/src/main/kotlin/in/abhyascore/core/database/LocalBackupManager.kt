package `in`.abhyascore.core.database

import androidx.room.withTransaction
import `in`.abhyascore.core.common.Api24Compat
import `in`.abhyascore.core.common.AppError
import `in`.abhyascore.core.common.AppResult
import `in`.abhyascore.core.database.entities.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest

/**
 * Full student-owned backup payload (schema v2).
 * Includes all 12 student learning/record tables. Transient device-local tables
 * (`download_tasks` and `update_history`) are intentionally excluded.
 * Default values allow seamless decoding of legacy schema v1 backups.
 */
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
    val notesJson: String,
    // Schema v2 additions (defaulted for backward compatibility with v1 backups)
    val hasProfile: Boolean = false,
    val conceptProgressCount: Int = 0,
    val revisionHistoryCount: Int = 0,
    val testSessionCount: Int = 0,
    val testQuestionCount: Int = 0,
    val testResultCount: Int = 0,
    val profileJson: String = "",
    val mistakesJson: String = "[]",
    val conceptProgressJson: String = "[]",
    val revisionSchedulesJson: String = "[]",
    val revisionHistoryJson: String = "[]",
    val testSessionsJson: String = "[]",
    val testQuestionsJson: String = "[]",
    val testResultsJson: String = "[]",
    val disputesJson: String = "[]"
)

/**
 * Legacy schema v1 payload shape kept solely to verify exact SHA-256 checksums
 * of pre-v2 backups without injecting v2 default fields.
 */
@Serializable
private data class BackupPayloadV1(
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
private data class BackupEnvelopeV1(
    val backupSchemaVersion: Int,
    val exportedAtMillis: Long,
    val sha256: String,
    val payload: BackupPayloadV1
)

@Serializable
data class BackupEnvelope(
    val backupSchemaVersion: Int,
    val exportedAtMillis: Long,
    val sha256: String,
    val payload: BackupPayload
)

@Serializable
private data class BackupProfileDto(
    val profileId: String,
    val displayName: String,
    val preferredLanguage: String,
    val activeExamId: String,
    val createdAt: Long,
    val updatedAt: Long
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

@Serializable
private data class BackupMistakeDto(
    val mistakeId: String,
    val attemptId: String,
    val profileId: String,
    val questionId: String,
    val conceptId: String,
    val category: String,
    val resolved: Boolean,
    val recordedAt: Long,
    val resolvedAt: Long?
)

@Serializable
private data class BackupConceptProgressDto(
    val profileId: String,
    val conceptId: String,
    val isRead: Boolean,
    val readProgressPct: Int,
    val masteryScore: Double,
    val masteryLevel: String,
    val factorBreakdownJson: String,
    val archetypesAttemptedJson: String,
    val distinctDaysCount: Int,
    val unseenAccuracyPct: Double,
    val last7dRecallPct: Double,
    val last30dRecallPct: Double,
    val repeatedMistakeCount: Int,
    val updatedAt: Long
)

@Serializable
private data class BackupRevisionScheduleDto(
    val scheduleId: String,
    val profileId: String,
    val targetType: String,
    val targetId: String,
    val conceptId: String,
    val intervalDays: Int,
    val stageIndex: Int,
    val dueAt: Long,
    val lastReviewedAt: Long,
    val lastRecallRating: String,
    val status: String
)

@Serializable
private data class BackupRevisionHistoryDto(
    val historyId: String,
    val scheduleId: String,
    val profileId: String,
    val targetId: String,
    val recallRating: String,
    val previousIntervalDays: Int,
    val nextIntervalDays: Int,
    val reviewedAt: Long
)

@Serializable
private data class BackupTestSessionDto(
    val sessionId: String,
    val profileId: String,
    val examId: String,
    val testType: String,
    val status: String,
    val currentSectionIndex: Int,
    val currentQuestionIndex: Int,
    val remainingSeconds: Long,
    val sectionRemainingSecondsJson: String,
    val startedAt: Long,
    val updatedAt: Long,
    val completedAt: Long?
)

@Serializable
private data class BackupTestQuestionDto(
    val sessionId: String,
    val questionId: String,
    val questionVersion: String,
    val sectionIndex: Int,
    val orderIndex: Int,
    val selectedOptionId: String?,
    val markedForReview: Boolean,
    val visited: Boolean,
    val timeSpentMs: Long
)

@Serializable
private data class BackupTestResultDto(
    val sessionId: String,
    val profileId: String,
    val examId: String,
    val score: Double,
    val maxMarks: Double,
    val correctCount: Int,
    val incorrectCount: Int,
    val unattemptedCount: Int,
    val accuracyPct: Double,
    val attemptRatePct: Double,
    val analysisJson: String,
    val completedAt: Long
)

@Serializable
private data class BackupDisputeDto(
    val disputeId: String,
    val profileId: String,
    val targetType: String,
    val targetId: String,
    val contentVersion: String,
    val issueType: String,
    val description: String,
    val status: String,
    val createdAt: Long
)

@Serializable
private data class EnvelopeVersionProbe(
    val backupSchemaVersion: Int
)

/**
 * Local, account-free student backup export, integrity validation, preview, and transactional restore.
 *
 * Schema v2 covers all 12 student-owned tables:
 * `local_profiles`, `attempts`, `bookmarks`, `notes`, `mistakes`, `concept_progress`,
 * `revision_schedules`, `revision_history`, `test_sessions`, `test_questions`,
 * `test_results`, and `content_disputes`.
 *
 * Backward-compatible with legacy schema v1 (3-table) backups.
 */
class LocalBackupManager(private val database: AbhyasDatabase) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun exportBackupJson(profileId: String, nowMillis: Long): AppResult<String> = runCatching {
        val dao = database.studentDao()
        val profile = dao.getProfile(profileId)?.let {
            BackupProfileDto(
                profileId = it.profileId,
                displayName = it.displayName,
                preferredLanguage = it.preferredLanguage,
                activeExamId = it.activeExamId,
                createdAt = it.createdAt,
                updatedAt = it.updatedAt
            )
        }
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
        val mistakes = dao.getAllMistakes(profileId).map {
            BackupMistakeDto(
                it.mistakeId, it.attemptId, it.profileId, it.questionId, it.conceptId,
                it.category, it.resolved, it.recordedAt, it.resolvedAt
            )
        }
        val conceptProgress = dao.getAllConceptProgress(profileId).map {
            BackupConceptProgressDto(
                it.profileId, it.conceptId, it.isRead, it.readProgressPct, it.masteryScore,
                it.masteryLevel, it.factorBreakdownJson, it.archetypesAttemptedJson,
                it.distinctDaysCount, it.unseenAccuracyPct, it.last7dRecallPct,
                it.last30dRecallPct, it.repeatedMistakeCount, it.updatedAt
            )
        }
        val schedules = dao.getAllRevisionSchedules(profileId).map {
            BackupRevisionScheduleDto(
                it.scheduleId, it.profileId, it.targetType, it.targetId, it.conceptId,
                it.intervalDays, it.stageIndex, it.dueAt, it.lastReviewedAt,
                it.lastRecallRating, it.status
            )
        }
        val revisionHistory = dao.getAllRevisionHistory(profileId).map {
            BackupRevisionHistoryDto(
                it.historyId, it.scheduleId, it.profileId, it.targetId, it.recallRating,
                it.previousIntervalDays, it.nextIntervalDays, it.reviewedAt
            )
        }
        val testSessions = dao.getAllTestSessions(profileId).map {
            BackupTestSessionDto(
                it.sessionId, it.profileId, it.examId, it.testType, it.status,
                it.currentSectionIndex, it.currentQuestionIndex, it.remainingSeconds,
                it.sectionRemainingSecondsJson, it.startedAt, it.updatedAt, it.completedAt
            )
        }
        val testQuestions = dao.getAllTestQuestionsForProfile(profileId).map {
            BackupTestQuestionDto(
                it.sessionId, it.questionId, it.questionVersion, it.sectionIndex,
                it.orderIndex, it.selectedOptionId, it.markedForReview, it.visited, it.timeSpentMs
            )
        }
        val testResults = dao.getAllTestResults(profileId).map {
            BackupTestResultDto(
                it.sessionId, it.profileId, it.examId, it.score, it.maxMarks,
                it.correctCount, it.incorrectCount, it.unattemptedCount,
                it.accuracyPct, it.attemptRatePct, it.analysisJson, it.completedAt
            )
        }
        val disputes = dao.getAllDisputes(profileId).map {
            BackupDisputeDto(
                it.disputeId, it.profileId, it.targetType, it.targetId, it.contentVersion,
                it.issueType, it.description, it.status, it.createdAt
            )
        }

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
            notesJson = json.encodeToString(notes),
            hasProfile = profile != null,
            conceptProgressCount = conceptProgress.size,
            revisionHistoryCount = revisionHistory.size,
            testSessionCount = testSessions.size,
            testQuestionCount = testQuestions.size,
            testResultCount = testResults.size,
            profileJson = profile?.let { json.encodeToString(it) } ?: "",
            mistakesJson = json.encodeToString(mistakes),
            conceptProgressJson = json.encodeToString(conceptProgress),
            revisionSchedulesJson = json.encodeToString(schedules),
            revisionHistoryJson = json.encodeToString(revisionHistory),
            testSessionsJson = json.encodeToString(testSessions),
            testQuestionsJson = json.encodeToString(testQuestions),
            testResultsJson = json.encodeToString(testResults),
            disputesJson = json.encodeToString(disputes)
        )
        val digest = sha256(json.encodeToString(payload))
        json.encodeToString(
            BackupEnvelope(
                backupSchemaVersion = CURRENT_BACKUP_SCHEMA_VERSION,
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
        val probe = json.decodeFromString<EnvelopeVersionProbe>(rawJson)
        when (probe.backupSchemaVersion) {
            1 -> {
                val envV1 = json.decodeFromString<BackupEnvelopeV1>(rawJson)
                val expectedHash = Api24Compat.normalizeSha256Hex(envV1.sha256)
                    ?: throw IllegalArgumentException("Backup SHA-256 is missing or malformed")
                val actual = sha256(json.encodeToString(envV1.payload))
                require(actual.equals(expectedHash, ignoreCase = true)) { "Backup integrity checksum mismatch" }
                val p = envV1.payload
                BackupEnvelope(
                    backupSchemaVersion = 1,
                    exportedAtMillis = envV1.exportedAtMillis,
                    sha256 = expectedHash,
                    payload = BackupPayload(
                        profileId = p.profileId,
                        attemptCount = p.attemptCount,
                        bookmarkCount = p.bookmarkCount,
                        noteCount = p.noteCount,
                        mistakeCount = p.mistakeCount,
                        revisionScheduleCount = p.revisionScheduleCount,
                        disputeCount = p.disputeCount,
                        attemptsJson = p.attemptsJson,
                        bookmarksJson = p.bookmarksJson,
                        notesJson = p.notesJson
                    )
                )
            }
            CURRENT_BACKUP_SCHEMA_VERSION -> {
                val env = json.decodeFromString<BackupEnvelope>(rawJson)
                val expectedHash = Api24Compat.normalizeSha256Hex(env.sha256)
                    ?: throw IllegalArgumentException("Backup SHA-256 is missing or malformed")
                val actual = sha256(json.encodeToString(env.payload))
                require(actual.equals(expectedHash, ignoreCase = true)) { "Backup integrity checksum mismatch" }
                env.copy(sha256 = expectedHash)
            }
            else -> throw IllegalArgumentException("Unsupported backup schema version: ${probe.backupSchemaVersion}")
        }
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
            val payload = validated.payload
            val isV2 = validated.backupSchemaVersion >= CURRENT_BACKUP_SCHEMA_VERSION

            // Parse & validate ALL tables BEFORE opening the database write transaction.
            val profile = if (isV2 && payload.profileJson.isNotBlank()) {
                json.decodeFromString<BackupProfileDto>(payload.profileJson)
            } else {
                null
            }
            val attempts = json.decodeFromString<List<SimpleAttemptDto>>(payload.attemptsJson)
            val bookmarks = json.decodeFromString<List<SimpleBookmarkDto>>(payload.bookmarksJson)
            val notes = json.decodeFromString<List<SimpleNoteDto>>(payload.notesJson)
            val mistakes = if (isV2) json.decodeFromString<List<BackupMistakeDto>>(payload.mistakesJson) else emptyList()
            val conceptProgress = if (isV2) json.decodeFromString<List<BackupConceptProgressDto>>(payload.conceptProgressJson) else emptyList()
            val schedules = if (isV2) json.decodeFromString<List<BackupRevisionScheduleDto>>(payload.revisionSchedulesJson) else emptyList()
            val revisionHistory = if (isV2) json.decodeFromString<List<BackupRevisionHistoryDto>>(payload.revisionHistoryJson) else emptyList()
            val testSessions = if (isV2) json.decodeFromString<List<BackupTestSessionDto>>(payload.testSessionsJson) else emptyList()
            val testQuestions = if (isV2) json.decodeFromString<List<BackupTestQuestionDto>>(payload.testQuestionsJson) else emptyList()
            val testResults = if (isV2) json.decodeFromString<List<BackupTestResultDto>>(payload.testResultsJson) else emptyList()
            val disputes = if (isV2) json.decodeFromString<List<BackupDisputeDto>>(payload.disputesJson) else emptyList()

            val sessionIds = testSessions.map { it.sessionId }.toSet()
            require(testQuestions.all { it.sessionId in sessionIds }) {
                "Backup contains orphaned test_questions referencing missing test_sessions"
            }

            val dao = database.studentDao()
            database.withTransaction {
                if (profile != null) {
                    dao.upsertProfile(
                        LocalProfileEntity(
                            profileId = profile.profileId,
                            displayName = profile.displayName,
                            preferredLanguage = profile.preferredLanguage,
                            activeExamId = profile.activeExamId,
                            createdAt = profile.createdAt,
                            updatedAt = profile.updatedAt
                        )
                    )
                }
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
                mistakes.forEach {
                    dao.upsertMistake(
                        MistakeEntity(
                            it.mistakeId, it.attemptId, it.profileId, it.questionId,
                            it.conceptId, it.category, it.resolved, it.recordedAt, it.resolvedAt
                        )
                    )
                }
                conceptProgress.forEach {
                    dao.upsertConceptProgress(
                        ConceptProgressEntity(
                            it.profileId, it.conceptId, it.isRead, it.readProgressPct,
                            it.masteryScore, it.masteryLevel, it.factorBreakdownJson,
                            it.archetypesAttemptedJson, it.distinctDaysCount, it.unseenAccuracyPct,
                            it.last7dRecallPct, it.last30dRecallPct, it.repeatedMistakeCount, it.updatedAt
                        )
                    )
                }
                schedules.forEach {
                    dao.upsertRevisionSchedule(
                        RevisionScheduleEntity(
                            it.scheduleId, it.profileId, it.targetType, it.targetId,
                            it.conceptId, it.intervalDays, it.stageIndex, it.dueAt,
                            it.lastReviewedAt, it.lastRecallRating, it.status
                        )
                    )
                }
                revisionHistory.forEach {
                    dao.insertRevisionHistory(
                        RevisionHistoryEntity(
                            it.historyId, it.scheduleId, it.profileId, it.targetId,
                            it.recallRating, it.previousIntervalDays, it.nextIntervalDays, it.reviewedAt
                        )
                    )
                }
                testSessions.forEach {
                    dao.upsertTestSession(
                        TestSessionEntity(
                            it.sessionId, it.profileId, it.examId, it.testType, it.status,
                            it.currentSectionIndex, it.currentQuestionIndex, it.remainingSeconds,
                            it.sectionRemainingSecondsJson, it.startedAt, it.updatedAt, it.completedAt
                        )
                    )
                }
                if (testQuestions.isNotEmpty()) {
                    dao.upsertTestQuestions(
                        testQuestions.map {
                            TestQuestionEntity(
                                it.sessionId, it.questionId, it.questionVersion, it.sectionIndex,
                                it.orderIndex, it.selectedOptionId, it.markedForReview, it.visited, it.timeSpentMs
                            )
                        }
                    )
                }
                testResults.forEach {
                    dao.upsertTestResult(
                        TestResultEntity(
                            it.sessionId, it.profileId, it.examId, it.score, it.maxMarks,
                            it.correctCount, it.incorrectCount, it.unattemptedCount,
                            it.accuracyPct, it.attemptRatePct, it.analysisJson, it.completedAt
                        )
                    )
                }
                disputes.forEach {
                    dao.upsertDispute(
                        ContentDisputeEntity(
                            it.disputeId, it.profileId, it.targetType, it.targetId,
                            it.contentVersion, it.issueType, it.description, it.status, it.createdAt
                        )
                    )
                }
            }
            payload
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { AppResult.Failure(AppError.Database("Restore rolled back safely: ${it.message}", it)) }
        )
    }

    private fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    companion object {
        const val CURRENT_BACKUP_SCHEMA_VERSION = 2
    }
}
