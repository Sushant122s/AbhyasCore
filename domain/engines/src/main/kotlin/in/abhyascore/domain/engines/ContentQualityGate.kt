package `in`.abhyascore.domain.engines

import `in`.abhyascore.core.common.ApprovalStatus
import `in`.abhyascore.core.common.LicenseStatus
import `in`.abhyascore.core.common.PackQuestion

data class GateReport(
    val allowed: Boolean,
    val blockers: List<String>
)

/**
 * Deterministic content quality & legal rights gate enforcing the 9-state lifecycle.
 */
object ContentQualityGate {

    fun checkForProduction(question: PackQuestion): GateReport {
        val blockers = mutableListOf<String>()

        if (!question.approvalStatus.isProductionPublishable()) {
            blockers += "Approval status ${question.approvalStatus} is not publishable"
        }
        if (!question.licenseStatus.allowsCommercialPublish()) {
            blockers += "License status ${question.licenseStatus} blocks publishing"
        }
        if (question.isHighRisk && question.expertReviewStatus != "EXPERT_REVIEWED" && question.expertReviewStatus != "APPROVED") {
            blockers += "High-risk item missing qualified subject-expert review"
        }
        if (question.sourceId.isBlank()) {
            blockers += "Missing sourceId provenance reference"
        }
        if (question.options.size < 2) {
            blockers += "Question must contain at least 2 options"
        }
        val optionIds = question.options.map { it.optionId }
        if (optionIds.distinct().size != optionIds.size) {
            blockers += "Duplicate option IDs detected"
        }
        if (question.correctOptionId !in optionIds) {
            blockers += "correctOptionId '${question.correctOptionId}' not found among options"
        }
        if (question.correctExplanation.isBlank()) {
            blockers += "Missing correct answer explanation"
        }
        question.options.filter { it.optionId != question.correctOptionId }.forEach { wrong ->
            if (wrong.incorrectExplanation.isBlank()) {
                blockers += "Missing incorrect-option explanation for option '${wrong.optionId}'"
            }
        }
        return GateReport(allowed = blockers.isEmpty(), blockers = blockers)
    }

    fun isSafeForDraftPreview(question: PackQuestion): Boolean =
        question.approvalStatus != ApprovalStatus.REJECTED &&
            question.licenseStatus != LicenseStatus.UNRESOLVED_BLOCKED &&
            question.options.any { it.optionId == question.correctOptionId }
}
