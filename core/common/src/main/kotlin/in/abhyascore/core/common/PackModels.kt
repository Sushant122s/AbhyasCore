package `in`.abhyascore.core.common

import kotlinx.serialization.Serializable

@Serializable
data class PackManifest(
    val packId: String,
    val title: String,
    val examId: String,
    val subjectId: String,
    val packType: String,
    val version: String,
    val versionCode: Int,
    val schemaVersion: Int,
    val minAppVersionCode: Int,
    val language: String,
    val sizeBytes: Long,
    val sha256: String = "",
    val conceptCount: Int = 0,
    val questionCount: Int = 0,
    val cardCount: Int = 0,
    val dependencies: List<String> = emptyList(),
    val sourceIds: List<String> = emptyList(),
    val createdAt: String,
    val publishedAt: String,
    val expiresAt: String = "",
    val approvalStatus: ApprovalStatus = ApprovalStatus.DRAFT,
    val expertReviewStatus: String = "PENDING",
    val signatureKeyId: String = "",
    val signatureBase64: String = "",
    val allowsRollback: Boolean = false
)

@Serializable
data class ExamRegistryFile(
    val registryVersion: String,
    val lastUpdated: String,
    val exams: List<ExamRegistryEntry>
)

@Serializable
data class ExamRegistryEntry(
    val examId: String,
    val officialName: String,
    val category: ExamCategory,
    val formatType: ExamFormatType,
    val description: String,
    val applicableYear: String,
    val syllabusVersion: String,
    val configVersion: String,
    val sourceTitle: String,
    val sourceUrl: String,
    val sourceDate: String,
    val validFrom: String,
    val validUntil: String,
    val lastVerifiedAt: String,
    val verificationStatus: VerificationStatus,
    val staleStatus: String,
    val availableLanguages: List<String>,
    val contentAvailable: Boolean = false,
    val sections: List<ExamSectionRule> = emptyList()
)

@Serializable
data class ExamSectionRule(
    val sectionId: String,
    val sectionName: String,
    val questionCount: Int,
    val maxMarks: Double,
    val durationMinutes: Int,
    val marksCorrect: Double,
    val marksIncorrect: Double,
    val marksUnattempted: Double = 0.0,
    val sectionalTimingLocked: Boolean = false,
    val allowBackNavigation: Boolean = true,
    val displayOrder: Int = 0
)

@Serializable
data class ContentPackConceptsFile(
    val subjects: List<PackSubject> = emptyList(),
    val chapters: List<PackChapter> = emptyList(),
    val topics: List<PackTopic> = emptyList(),
    val concepts: List<PackConcept> = emptyList()
)

@Serializable
data class PackSubject(
    val subjectId: String,
    val examId: String,
    val nameEn: String,
    val nameHi: String = "",
    val nameHinglish: String = "",
    val displayOrder: Int = 0
)

@Serializable
data class PackChapter(
    val chapterId: String,
    val subjectId: String,
    val nameEn: String,
    val nameHi: String = "",
    val nameHinglish: String = "",
    val displayOrder: Int = 0,
    val syllabusRef: String = ""
)

@Serializable
data class PackTopic(
    val topicId: String,
    val chapterId: String,
    val nameEn: String,
    val nameHi: String = "",
    val nameHinglish: String = "",
    val displayOrder: Int = 0
)

@Serializable
data class PackDiagramSpec(
    val title: String,
    val kind: String,
    val lines: List<String> = emptyList(),
    val caption: String = ""
)

@Serializable
data class PackTableSpec(
    val title: String,
    val headers: List<String> = emptyList(),
    val rows: List<List<String>> = emptyList()
)

@Serializable
data class PackConcept(
    val conceptId: String,
    val topicId: String,
    val chapterId: String,
    val subjectId: String,
    val examId: String,
    val titleEn: String,
    val titleHi: String = "",
    val titleHinglish: String = "",
    val learningObjective: String,
    val difficultyLevel: Int = 2,
    val prerequisiteIds: List<String> = emptyList(),
    val basicExplanation: String,
    val detailedExplanation: String,
    val analogy: String = "",
    val importantFacts: List<String> = emptyList(),
    val commonConfusion: String = "",
    val examinerTraps: String = "",
    val exceptions: String = "",
    val quickRecap: String = "",
    val formulaSummary: String = "",
    val diagramSpec: PackDiagramSpec? = null,
    val tableSpec: PackTableSpec? = null,
    val contentVersion: String = "1.0.0",
    val approvalStatus: ApprovalStatus = ApprovalStatus.DRAFT,
    val aiAuditStatus: String = "NOT_AUDITED",
    val expertReviewStatus: String = "PENDING",
    val sourceId: String,
    val licenseStatus: LicenseStatus = LicenseStatus.ORIGINAL_AUTHORED
)

@Serializable
data class PackQuestionOption(
    val optionId: String,
    val textEn: String,
    val textHi: String = "",
    val textHinglish: String = "",
    val incorrectExplanation: String = ""
)

@Serializable
data class PackQuestion(
    val questionId: String,
    val conceptId: String,
    val examId: String,
    val subjectId: String,
    val chapterId: String,
    val topicId: String,
    val archetype: QuestionArchetype,
    val difficultyLevel: Int,
    val language: String = "en",
    val bodyEn: String,
    val bodyHi: String = "",
    val bodyHinglish: String = "",
    val options: List<PackQuestionOption>,
    val correctOptionId: String,
    val correctExplanation: String,
    val commonTrap: String = "",
    val numericAnswer: String? = null,
    val verificationExpr: String? = null,
    val duplicateFingerprint: String = "",
    val contentVersion: String = "1.0.0",
    val approvalStatus: ApprovalStatus = ApprovalStatus.DRAFT,
    val aiAuditStatus: String = "NOT_AUDITED",
    val expertReviewStatus: String = "PENDING",
    val reviewerId: String? = null,
    val reviewedAt: String? = null,
    val sourceId: String,
    val licenseStatus: LicenseStatus = LicenseStatus.ORIGINAL_AUTHORED,
    val isHighRisk: Boolean = false
)

@Serializable
data class PackRevisionCard(
    val cardId: String,
    val conceptId: String,
    val prompt: String,
    val answer: String,
    val cardType: String,
    val language: String = "en",
    val approvalStatus: ApprovalStatus = ApprovalStatus.DRAFT
)

@Serializable
data class PackTerm(
    val termId: String,
    val termEn: String,
    val termHi: String,
    val termHinglish: String,
    val definition: String,
    val subjectArea: String,
    val languageReviewStatus: String = "DRAFT"
)

@Serializable
data class PackSource(
    val sourceId: String,
    val title: String,
    val url: String = "",
    val organization: String,
    val publicationDate: String = "",
    val accessDate: String = "",
    val edition: String = "",
    val licenseType: String,
    val commercialOk: Boolean,
    val attributionRequired: Boolean = false
)
