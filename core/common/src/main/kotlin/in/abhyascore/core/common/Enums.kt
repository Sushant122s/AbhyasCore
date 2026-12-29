package `in`.abhyascore.core.common

import kotlinx.serialization.Serializable

/**
 * Supported app & content languages. Architecture supports regional Indian languages
 * while honesty rules ensure missing content languages are never shown as complete.
 */
@Serializable
enum class LanguageCode(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
    val initialTier: Boolean
) {
    EN("en", "English", "English", true),
    HI("hi", "हिन्दी", "Hindi", true),
    HINGLISH("hinglish", "Hinglish", "Hinglish (Hindi + English)", true),
    BN("bn", "বাংলা", "Bengali", false),
    MR("mr", "मराठी", "Marathi", false),
    GU("gu", "ગુજરાતી", "Gujarati", false),
    TA("ta", "தமிழ்", "Tamil", false),
    TE("te", "తెలుగు", "Telugu", false),
    KN("kn", "ಕನ್ನಡ", "Kannada", false),
    ML("ml", "മലയാളം", "Malayalam", false),
    PA("pa", "ਪੰਜਾਬੀ", "Punjabi", false),
    OR("or", "ଓଡ଼ିଆ", "Odia", false),
    AS("as", "অসমীয়া", "Assamese", false);

    companion object {
        fun fromCode(code: String): LanguageCode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

/**
 * Independent 9-state content approval lifecycle.
 * Never collapsed into a single boolean "verified" flag.
 */
@Serializable
enum class ApprovalStatus {
    DRAFT,
    AI_AUDITED,
    EXPERT_REVIEW_PENDING,
    EXPERT_REVIEWED,
    APPROVED,
    PUBLISHED,
    DEPRECATED,
    REJECTED,
    UNDER_DISPUTE;

    fun isProductionPublishable(): Boolean = this == APPROVED || this == PUBLISHED
    fun isDraftOrUnverified(): Boolean = !isProductionPublishable()
}

@Serializable
enum class LicenseStatus {
    ORIGINAL_AUTHORED,
    PUBLIC_DOMAIN_VERIFIED,
    LICENSED_COMMERCIAL,
    UNRESOLVED_BLOCKED;

    fun allowsCommercialPublish(): Boolean = this != UNRESOLVED_BLOCKED
}

@Serializable
enum class VerificationStatus {
    VERIFIED_OFFICIAL,
    NEEDS_VERIFICATION,
    STALE,
    EXPIRED
}

@Serializable
enum class ExamFormatType {
    CBT,
    OMR,
    HYBRID
}

@Serializable
enum class ExamCategory(val label: String) {
    MEDICAL("Medical"),
    ENGINEERING("Engineering"),
    UNIVERSITY("University"),
    SSC("Government & SSC"),
    BANKING("Banking"),
    RAILWAY("Railway"),
    DEFENCE("Defence"),
    TEACHING("Teaching"),
    STATE_PSC("State PSC")
}

@Serializable
enum class QuestionArchetype(val label: String) {
    DIRECT_FACTUAL("Direct Factual"),
    CONCEPTUAL("Conceptual"),
    APPLICATION("Application"),
    STATEMENT_BASED("Statement-Based"),
    CORRECT_STATEMENT("Correct Statement"),
    INCORRECT_STATEMENT("Incorrect Statement"),
    MATCH_FOLLOWING("Match the Following"),
    ASSERTION_REASON("Assertion & Reason"),
    DIAGRAM_BASED("Diagram-Based"),
    TABLE_BASED("Table-Based"),
    COMPARISON("Comparison"),
    CASE_BASED("Case-Based"),
    MULTI_CONCEPT("Multi-Concept"),
    NUMERICAL("Numerical"),
    FORMULA_BASED("Formula-Based"),
    DATA_INTERPRETATION("Data Interpretation"),
    SEQUENCE_ORDER("Sequence / Order"),
    EXAM_SPECIFIC("Exam-Specific")
}

@Serializable
enum class DifficultyLevel(val rank: Int, val label: String) {
    FOUNDATION(1, "Foundation"),
    BASIC(2, "Basic Understanding"),
    CONCEPTUAL(3, "Conceptual"),
    APPLICATION(4, "Application"),
    EXAM_TRAP(5, "Exam Trap"),
    ADVANCED_MIXED(6, "Advanced Mixed");

    companion object {
        fun fromRank(rank: Int): DifficultyLevel =
            entries.firstOrNull { it.rank == rank } ?: BASIC
    }
}

@Serializable
enum class MistakeCategory(val label: String, val remediationHint: String) {
    CONCEPTUAL_MISUNDERSTANDING("Conceptual Misunderstanding", "Re-read concept core + analogy before retesting."),
    FACT_FORGOTTEN("Fact Forgotten", "Move card to Day 1 spaced retrieval queue."),
    TERMINOLOGY_CONFUSION("Terminology Confusion", "Compare glossary definitions side-by-side."),
    SIMILAR_CONCEPT_CONFUSION("Similar-Concept Confusion", "Practise comparison archetype questions."),
    CALCULATION_ERROR("Calculation Error", "Re-solve slowly writing intermediate arithmetic steps."),
    FORMULA_SELECTION_ERROR("Formula Selection Error", "Review Formula Vault trigger conditions."),
    MISREAD_NEGATION("Misread NOT / EXCEPT", "Pause and underline negative keywords before picking."),
    EXAM_TRAP("Exam Trap", "Study the trap note and distractor explanations."),
    GUESSING("Guessing", "Skip or flag uncertain items when negative marking applies."),
    TIME_PRESSURE("Time Pressure", "Practise timed micro-sets to pace calmly."),
    CARELESS_MISTAKE("Careless Mistake", "Verify final option ID matches your worked answer."),
    UNKNOWN("Unknown / Insufficient Evidence", "Review explanation and self-tag the cause if clear.")
}

@Serializable
enum class RecallRating {
    REMEMBERED,
    PARTIALLY_REMEMBERED,
    FORGOTTEN
}

@Serializable
enum class ConfidenceLevel {
    LOW,
    MEDIUM,
    HIGH,
    NOT_PROVIDED
}

@Serializable
enum class TestSessionStatus {
    IN_PROGRESS,
    COMPLETED,
    INTERRUPTED,
    ABANDONED
}

@Serializable
enum class PracticeMode(val label: String) {
    ADAPTIVE("Adaptive Practice"),
    RANDOMIZED("Randomized"),
    TOPIC_WISE("Topic-Wise"),
    CHAPTER_WISE("Chapter-Wise"),
    MIXED_TOPIC("Mixed Topics"),
    WEAK_CONCEPT("Weak Concepts"),
    EXAM_PATTERN("Exam Pattern"),
    TIMED("Timed Practice"),
    UNTIMED("Untimed Practice"),
    CUSTOM("Custom Set"),
    BOOKMARKED("Bookmarked"),
    INCORRECT_REPLAY("Incorrect Replay"),
    UNSEEN_ONLY("Unseen Questions")
}

@Serializable
enum class DisputeIssueType(val label: String) {
    WRONG_ANSWER("Wrong Answer Key"),
    AMBIGUOUS_QUESTION("Ambiguous Wording"),
    WRONG_EXPLANATION("Incorrect Explanation"),
    TYPO("Typographical Error"),
    TRANSLATION("Translation Issue"),
    OUTDATED_SYLLABUS("Outdated Syllabus / Rule"),
    DIAGRAM_PROBLEM("Diagram Problem"),
    RENDERING_ISSUE("Display / Rendering Issue")
}
