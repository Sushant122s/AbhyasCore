package `in`.abhyascore.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// ============================================================================
// ZONE 2: STUDENT-OWNED PROGRESS, HISTORY & SETTINGS TABLES
// Strictly preserved across content pack updates and rollbacks.
// ============================================================================

@Entity(tableName = "local_profiles")
data class LocalProfileEntity(
    @PrimaryKey @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "preferred_language") val preferredLanguage: String,
    @ColumnInfo(name = "active_exam_id") val activeExamId: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(
    tableName = "attempts",
    indices = [
        Index(value = ["profile_id", "concept_id", "attempted_at"]),
        Index(value = ["profile_id", "question_id"])
    ]
)
data class AttemptEntity(
    @PrimaryKey @ColumnInfo(name = "attempt_id") val attemptId: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "question_id") val questionId: String,
    @ColumnInfo(name = "question_version") val questionVersion: String,
    @ColumnInfo(name = "concept_id") val conceptId: String,
    @ColumnInfo(name = "exam_id") val examId: String,
    val archetype: String,
    @ColumnInfo(name = "difficulty_level") val difficultyLevel: Int,
    val mode: String,
    @ColumnInfo(name = "selected_option_id") val selectedOptionId: String?,
    @ColumnInfo(name = "correct_option_id") val correctOptionId: String,
    @ColumnInfo(name = "is_correct") val isCorrect: Boolean,
    @ColumnInfo(name = "response_time_ms") val responseTimeMs: Long,
    @ColumnInfo(name = "confidence_level") val confidenceLevel: String,
    @ColumnInfo(name = "mistake_category") val mistakeCategory: String?,
    @ColumnInfo(name = "is_unseen") val isUnseen: Boolean,
    @ColumnInfo(name = "session_id") val sessionId: String?,
    @ColumnInfo(name = "attempted_at") val attemptedAt: Long
)

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["profile_id", "target_type", "target_id"], unique = true)]
)
data class BookmarkEntity(
    @PrimaryKey @ColumnInfo(name = "bookmark_id") val bookmarkId: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "target_type") val targetType: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

@Entity(tableName = "notes", indices = [Index(value = ["profile_id", "concept_id"])])
data class NoteEntity(
    @PrimaryKey @ColumnInfo(name = "note_id") val noteId: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "concept_id") val conceptId: String,
    val body: String,
    @ColumnInfo(name = "highlight_text") val highlightText: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(tableName = "mistakes", indices = [Index(value = ["profile_id", "concept_id", "resolved"])])
data class MistakeEntity(
    @PrimaryKey @ColumnInfo(name = "mistake_id") val mistakeId: String,
    @ColumnInfo(name = "attempt_id") val attemptId: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "question_id") val questionId: String,
    @ColumnInfo(name = "concept_id") val conceptId: String,
    val category: String,
    val resolved: Boolean,
    @ColumnInfo(name = "recorded_at") val recordedAt: Long,
    @ColumnInfo(name = "resolved_at") val resolvedAt: Long?
)

@Entity(
    tableName = "concept_progress",
    primaryKeys = ["profile_id", "concept_id"]
)
data class ConceptProgressEntity(
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "concept_id") val conceptId: String,
    @ColumnInfo(name = "is_read") val isRead: Boolean,
    @ColumnInfo(name = "read_progress_pct") val readProgressPct: Int,
    @ColumnInfo(name = "mastery_score") val masteryScore: Double,
    @ColumnInfo(name = "mastery_level") val masteryLevel: String,
    @ColumnInfo(name = "factor_breakdown_json") val factorBreakdownJson: String,
    @ColumnInfo(name = "archetypes_attempted_json") val archetypesAttemptedJson: String,
    @ColumnInfo(name = "distinct_days_count") val distinctDaysCount: Int,
    @ColumnInfo(name = "unseen_accuracy_pct") val unseenAccuracyPct: Double,
    @ColumnInfo(name = "last_7d_recall_pct") val last7dRecallPct: Double,
    @ColumnInfo(name = "last_30d_recall_pct") val last30dRecallPct: Double,
    @ColumnInfo(name = "repeated_mistake_count") val repeatedMistakeCount: Int,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(
    tableName = "revision_schedules",
    indices = [
        Index(value = ["profile_id", "target_type", "target_id"], unique = true),
        Index(value = ["profile_id", "status", "due_at"])
    ]
)
data class RevisionScheduleEntity(
    @PrimaryKey @ColumnInfo(name = "schedule_id") val scheduleId: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "target_type") val targetType: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    @ColumnInfo(name = "concept_id") val conceptId: String,
    @ColumnInfo(name = "interval_days") val intervalDays: Int,
    @ColumnInfo(name = "stage_index") val stageIndex: Int,
    @ColumnInfo(name = "due_at") val dueAt: Long,
    @ColumnInfo(name = "last_reviewed_at") val lastReviewedAt: Long,
    @ColumnInfo(name = "last_recall_rating") val lastRecallRating: String,
    val status: String
)

@Entity(tableName = "revision_history", indices = [Index("schedule_id")])
data class RevisionHistoryEntity(
    @PrimaryKey @ColumnInfo(name = "history_id") val historyId: String,
    @ColumnInfo(name = "schedule_id") val scheduleId: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    @ColumnInfo(name = "recall_rating") val recallRating: String,
    @ColumnInfo(name = "previous_interval_days") val previousIntervalDays: Int,
    @ColumnInfo(name = "next_interval_days") val nextIntervalDays: Int,
    @ColumnInfo(name = "reviewed_at") val reviewedAt: Long
)

@Entity(tableName = "test_sessions", indices = [Index(value = ["profile_id", "status", "updated_at"])])
data class TestSessionEntity(
    @PrimaryKey @ColumnInfo(name = "session_id") val sessionId: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "exam_id") val examId: String,
    @ColumnInfo(name = "test_type") val testType: String,
    val status: String,
    @ColumnInfo(name = "current_section_index") val currentSectionIndex: Int,
    @ColumnInfo(name = "current_question_index") val currentQuestionIndex: Int,
    @ColumnInfo(name = "remaining_seconds") val remainingSeconds: Long,
    @ColumnInfo(name = "section_remaining_seconds_json") val sectionRemainingSecondsJson: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "completed_at") val completedAt: Long?
)

@Entity(tableName = "test_questions", primaryKeys = ["session_id", "question_id"])
data class TestQuestionEntity(
    @ColumnInfo(name = "session_id") val sessionId: String,
    @ColumnInfo(name = "question_id") val questionId: String,
    @ColumnInfo(name = "question_version") val questionVersion: String,
    @ColumnInfo(name = "section_index") val sectionIndex: Int,
    @ColumnInfo(name = "order_index") val orderIndex: Int,
    @ColumnInfo(name = "selected_option_id") val selectedOptionId: String?,
    @ColumnInfo(name = "marked_for_review") val markedForReview: Boolean,
    val visited: Boolean,
    @ColumnInfo(name = "time_spent_ms") val timeSpentMs: Long
)

@Entity(tableName = "test_results")
data class TestResultEntity(
    @PrimaryKey @ColumnInfo(name = "session_id") val sessionId: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "exam_id") val examId: String,
    val score: Double,
    @ColumnInfo(name = "max_marks") val maxMarks: Double,
    @ColumnInfo(name = "correct_count") val correctCount: Int,
    @ColumnInfo(name = "incorrect_count") val incorrectCount: Int,
    @ColumnInfo(name = "unattempted_count") val unattemptedCount: Int,
    @ColumnInfo(name = "accuracy_pct") val accuracyPct: Double,
    @ColumnInfo(name = "attempt_rate_pct") val attemptRatePct: Double,
    @ColumnInfo(name = "analysis_json") val analysisJson: String,
    @ColumnInfo(name = "completed_at") val completedAt: Long
)

@Entity(tableName = "download_tasks")
data class DownloadTaskEntity(
    @PrimaryKey @ColumnInfo(name = "task_id") val taskId: String,
    @ColumnInfo(name = "pack_id") val packId: String,
    val version: String,
    val url: String,
    @ColumnInfo(name = "target_path") val targetPath: String,
    @ColumnInfo(name = "total_bytes") val totalBytes: Long,
    @ColumnInfo(name = "downloaded_bytes") val downloadedBytes: Long,
    @ColumnInfo(name = "sha256_expected") val sha256Expected: String,
    val status: String,
    @ColumnInfo(name = "retry_count") val retryCount: Int,
    @ColumnInfo(name = "error_message") val errorMessage: String?,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(tableName = "update_history")
data class UpdateHistoryEntity(
    @PrimaryKey @ColumnInfo(name = "history_id") val historyId: String,
    @ColumnInfo(name = "update_type") val updateType: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    @ColumnInfo(name = "from_version") val fromVersion: String?,
    @ColumnInfo(name = "to_version") val toVersion: String,
    val outcome: String,
    val details: String,
    @ColumnInfo(name = "occurred_at") val occurredAt: Long
)

@Entity(tableName = "content_disputes")
data class ContentDisputeEntity(
    @PrimaryKey @ColumnInfo(name = "dispute_id") val disputeId: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "target_type") val targetType: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    @ColumnInfo(name = "content_version") val contentVersion: String,
    @ColumnInfo(name = "issue_type") val issueType: String,
    val description: String,
    val status: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)
