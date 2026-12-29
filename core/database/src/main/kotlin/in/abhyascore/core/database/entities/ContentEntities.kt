package `in`.abhyascore.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// ============================================================================
// ZONE 1: EXAM REGISTRY & PUBLISHED CONTENT TABLES
// Updated idempotently from verified packs. NEVER holds student-owned history.
// ============================================================================

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey @ColumnInfo(name = "exam_id") val examId: String,
    @ColumnInfo(name = "official_name") val officialName: String,
    val category: String,
    @ColumnInfo(name = "format_type") val formatType: String,
    val description: String,
    @ColumnInfo(name = "applicable_year") val applicableYear: String,
    @ColumnInfo(name = "syllabus_version") val syllabusVersion: String,
    @ColumnInfo(name = "config_version") val configVersion: String,
    @ColumnInfo(name = "source_title") val sourceTitle: String,
    @ColumnInfo(name = "source_url") val sourceUrl: String,
    @ColumnInfo(name = "source_date") val sourceDate: String,
    @ColumnInfo(name = "valid_from") val validFrom: String,
    @ColumnInfo(name = "valid_until") val validUntil: String,
    @ColumnInfo(name = "last_verified_at") val lastVerifiedAt: String,
    @ColumnInfo(name = "verification_status") val verificationStatus: String,
    @ColumnInfo(name = "stale_status") val staleStatus: String,
    @ColumnInfo(name = "available_languages_json") val availableLanguagesJson: String,
    @ColumnInfo(name = "content_available") val contentAvailable: Boolean
)

@Entity(
    tableName = "exam_rules",
    indices = [Index("exam_id")]
)
data class ExamRuleEntity(
    @PrimaryKey @ColumnInfo(name = "rule_id") val ruleId: String,
    @ColumnInfo(name = "exam_id") val examId: String,
    @ColumnInfo(name = "section_id") val sectionId: String,
    @ColumnInfo(name = "section_name") val sectionName: String,
    @ColumnInfo(name = "question_count") val questionCount: Int,
    @ColumnInfo(name = "max_marks") val maxMarks: Double,
    @ColumnInfo(name = "duration_minutes") val durationMinutes: Int,
    @ColumnInfo(name = "marks_correct") val marksCorrect: Double,
    @ColumnInfo(name = "marks_incorrect") val marksIncorrect: Double,
    @ColumnInfo(name = "marks_unattempted") val marksUnattempted: Double,
    @ColumnInfo(name = "sectional_timing_locked") val sectionalTimingLocked: Boolean,
    @ColumnInfo(name = "allow_back_navigation") val allowBackNavigation: Boolean,
    @ColumnInfo(name = "display_order") val displayOrder: Int
)

@Entity(tableName = "subjects", indices = [Index("exam_id")])
data class SubjectEntity(
    @PrimaryKey @ColumnInfo(name = "subject_id") val subjectId: String,
    @ColumnInfo(name = "exam_id") val examId: String,
    @ColumnInfo(name = "name_en") val nameEn: String,
    @ColumnInfo(name = "name_hi") val nameHi: String,
    @ColumnInfo(name = "name_hinglish") val nameHinglish: String,
    @ColumnInfo(name = "display_order") val displayOrder: Int
)

@Entity(tableName = "chapters", indices = [Index("subject_id")])
data class ChapterEntity(
    @PrimaryKey @ColumnInfo(name = "chapter_id") val chapterId: String,
    @ColumnInfo(name = "subject_id") val subjectId: String,
    @ColumnInfo(name = "name_en") val nameEn: String,
    @ColumnInfo(name = "name_hi") val nameHi: String,
    @ColumnInfo(name = "name_hinglish") val nameHinglish: String,
    @ColumnInfo(name = "display_order") val displayOrder: Int,
    @ColumnInfo(name = "syllabus_ref") val syllabusRef: String
)

@Entity(tableName = "topics", indices = [Index("chapter_id")])
data class TopicEntity(
    @PrimaryKey @ColumnInfo(name = "topic_id") val topicId: String,
    @ColumnInfo(name = "chapter_id") val chapterId: String,
    @ColumnInfo(name = "name_en") val nameEn: String,
    @ColumnInfo(name = "name_hi") val nameHi: String,
    @ColumnInfo(name = "name_hinglish") val nameHinglish: String,
    @ColumnInfo(name = "display_order") val displayOrder: Int
)

@Entity(
    tableName = "concepts",
    indices = [Index(value = ["exam_id", "subject_id", "chapter_id"])]
)
data class ConceptEntity(
    @PrimaryKey @ColumnInfo(name = "concept_id") val conceptId: String,
    @ColumnInfo(name = "topic_id") val topicId: String,
    @ColumnInfo(name = "chapter_id") val chapterId: String,
    @ColumnInfo(name = "subject_id") val subjectId: String,
    @ColumnInfo(name = "exam_id") val examId: String,
    @ColumnInfo(name = "title_en") val titleEn: String,
    @ColumnInfo(name = "title_hi") val titleHi: String,
    @ColumnInfo(name = "title_hinglish") val titleHinglish: String,
    @ColumnInfo(name = "learning_objective") val learningObjective: String,
    @ColumnInfo(name = "difficulty_level") val difficultyLevel: Int,
    @ColumnInfo(name = "basic_explanation") val basicExplanation: String,
    @ColumnInfo(name = "detailed_explanation") val detailedExplanation: String,
    val analogy: String,
    @ColumnInfo(name = "important_facts_json") val importantFactsJson: String,
    @ColumnInfo(name = "common_confusion") val commonConfusion: String,
    @ColumnInfo(name = "examiner_traps") val examinerTraps: String,
    val exceptions: String,
    @ColumnInfo(name = "quick_recap") val quickRecap: String,
    @ColumnInfo(name = "formula_summary") val formulaSummary: String,
    @ColumnInfo(name = "diagram_spec_json") val diagramSpecJson: String,
    @ColumnInfo(name = "table_spec_json") val tableSpecJson: String,
    @ColumnInfo(name = "search_text") val searchText: String,
    @ColumnInfo(name = "content_version") val contentVersion: String,
    @ColumnInfo(name = "approval_status") val approvalStatus: String,
    @ColumnInfo(name = "ai_audit_status") val aiAuditStatus: String,
    @ColumnInfo(name = "expert_review_status") val expertReviewStatus: String,
    @ColumnInfo(name = "source_id") val sourceId: String,
    @ColumnInfo(name = "license_status") val licenseStatus: String
)

@Entity(
    tableName = "concept_prerequisites",
    primaryKeys = ["concept_id", "prerequisite_concept_id"]
)
data class ConceptPrerequisiteEntity(
    @ColumnInfo(name = "concept_id") val conceptId: String,
    @ColumnInfo(name = "prerequisite_concept_id") val prerequisiteConceptId: String
)

@Entity(
    tableName = "questions",
    indices = [
        Index(value = ["concept_id", "archetype", "difficulty_level"]),
        Index("duplicate_fingerprint"),
        Index("exam_id")
    ]
)
data class QuestionEntity(
    @PrimaryKey @ColumnInfo(name = "question_id") val questionId: String,
    @ColumnInfo(name = "concept_id") val conceptId: String,
    @ColumnInfo(name = "exam_id") val examId: String,
    @ColumnInfo(name = "subject_id") val subjectId: String,
    @ColumnInfo(name = "chapter_id") val chapterId: String,
    @ColumnInfo(name = "topic_id") val topicId: String,
    val archetype: String,
    @ColumnInfo(name = "difficulty_level") val difficultyLevel: Int,
    val language: String,
    @ColumnInfo(name = "body_en") val bodyEn: String,
    @ColumnInfo(name = "body_hi") val bodyHi: String,
    @ColumnInfo(name = "body_hinglish") val bodyHinglish: String,
    @ColumnInfo(name = "correct_option_id") val correctOptionId: String,
    @ColumnInfo(name = "correct_explanation") val correctExplanation: String,
    @ColumnInfo(name = "common_trap") val commonTrap: String,
    @ColumnInfo(name = "numeric_answer") val numericAnswer: String?,
    @ColumnInfo(name = "duplicate_fingerprint") val duplicateFingerprint: String,
    @ColumnInfo(name = "content_version") val contentVersion: String,
    @ColumnInfo(name = "approval_status") val approvalStatus: String,
    @ColumnInfo(name = "ai_audit_status") val aiAuditStatus: String,
    @ColumnInfo(name = "expert_review_status") val expertReviewStatus: String,
    @ColumnInfo(name = "reviewer_id") val reviewerId: String?,
    @ColumnInfo(name = "reviewed_at") val reviewedAt: String?,
    @ColumnInfo(name = "source_id") val sourceId: String,
    @ColumnInfo(name = "license_status") val licenseStatus: String,
    @ColumnInfo(name = "is_high_risk") val isHighRisk: Boolean,
    @ColumnInfo(name = "search_text") val searchText: String
)

@Entity(
    tableName = "question_options",
    primaryKeys = ["question_id", "option_id"]
)
data class QuestionOptionEntity(
    @ColumnInfo(name = "question_id") val questionId: String,
    @ColumnInfo(name = "option_id") val optionId: String,
    @ColumnInfo(name = "display_order") val displayOrder: Int,
    @ColumnInfo(name = "text_en") val textEn: String,
    @ColumnInfo(name = "text_hi") val textHi: String,
    @ColumnInfo(name = "text_hinglish") val textHinglish: String,
    @ColumnInfo(name = "incorrect_explanation") val incorrectExplanation: String
)

@Entity(tableName = "revision_cards", indices = [Index("concept_id")])
data class RevisionCardEntity(
    @PrimaryKey @ColumnInfo(name = "card_id") val cardId: String,
    @ColumnInfo(name = "concept_id") val conceptId: String,
    val prompt: String,
    val answer: String,
    @ColumnInfo(name = "card_type") val cardType: String,
    val language: String,
    @ColumnInfo(name = "approval_status") val approvalStatus: String
)

@Entity(tableName = "terminology")
data class TerminologyEntity(
    @PrimaryKey @ColumnInfo(name = "term_id") val termId: String,
    @ColumnInfo(name = "term_en") val termEn: String,
    @ColumnInfo(name = "term_hi") val termHi: String,
    @ColumnInfo(name = "term_hinglish") val termHinglish: String,
    val definition: String,
    @ColumnInfo(name = "subject_area") val subjectArea: String,
    @ColumnInfo(name = "language_review_status") val languageReviewStatus: String
)

@Entity(tableName = "sources")
data class SourceEntity(
    @PrimaryKey @ColumnInfo(name = "source_id") val sourceId: String,
    val title: String,
    val url: String,
    val organization: String,
    @ColumnInfo(name = "publication_date") val publicationDate: String,
    @ColumnInfo(name = "access_date") val accessDate: String,
    val edition: String,
    @ColumnInfo(name = "license_type") val licenseType: String,
    @ColumnInfo(name = "commercial_ok") val commercialOk: Boolean,
    @ColumnInfo(name = "attribution_required") val attributionRequired: Boolean
)

@Entity(tableName = "installed_packs")
data class InstalledPackEntity(
    @PrimaryKey @ColumnInfo(name = "pack_id") val packId: String,
    @ColumnInfo(name = "exam_id") val examId: String,
    @ColumnInfo(name = "subject_id") val subjectId: String,
    val title: String,
    val version: String,
    @ColumnInfo(name = "version_code") val versionCode: Int,
    @ColumnInfo(name = "schema_version") val schemaVersion: Int,
    val language: String,
    @ColumnInfo(name = "size_bytes") val sizeBytes: Long,
    val sha256: String,
    @ColumnInfo(name = "signature_status") val signatureStatus: String,
    @ColumnInfo(name = "approval_status") val approvalStatus: String,
    @ColumnInfo(name = "expert_review_status") val expertReviewStatus: String,
    @ColumnInfo(name = "concept_count") val conceptCount: Int,
    @ColumnInfo(name = "question_count") val questionCount: Int,
    @ColumnInfo(name = "previous_version") val previousVersion: String?,
    @ColumnInfo(name = "installed_at") val installedAt: Long,
    val status: String
)
