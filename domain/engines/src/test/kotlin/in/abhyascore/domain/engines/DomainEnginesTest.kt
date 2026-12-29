package `in`.abhyascore.domain.engines

import `in`.abhyascore.core.common.ApprovalStatus
import `in`.abhyascore.core.common.ClockProvider
import `in`.abhyascore.core.common.ConfidenceLevel
import `in`.abhyascore.core.common.ExamCategory
import `in`.abhyascore.core.common.ExamFormatType
import `in`.abhyascore.core.common.ExamRegistryEntry
import `in`.abhyascore.core.common.ExamSectionRule
import `in`.abhyascore.core.common.LicenseStatus
import `in`.abhyascore.core.common.MistakeCategory
import `in`.abhyascore.core.common.PackManifest
import `in`.abhyascore.core.common.PackQuestion
import `in`.abhyascore.core.common.PackQuestionOption
import `in`.abhyascore.core.common.QuestionArchetype
import `in`.abhyascore.core.common.RecallRating
import `in`.abhyascore.core.common.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainEnginesTest {

    @Test
    fun examEngineScoresSscCglNegativeMarkingCorrectly() {
        val sections = listOf(
            ExamSectionRule("quant", "Quantitative Aptitude", 3, 6.0, 15, 2.0, -0.5, 0.0, sectionalTimingLocked = true)
        )
        val items = listOf(
            GradedItemInput("q1", "quant", "c1", "NUMERICAL", 2, "A", "A", 12000),
            GradedItemInput("q2", "quant", "c1", "CONCEPTUAL", 3, "B", "C", 18000, "EXAM_TRAP"),
            GradedItemInput("q3", "quant", "c2", "DIRECT_FACTUAL", 1, null, "D", 0)
        )
        val result = ExamEngine.scoreAttempt(sections, items)
        assertEquals(1.5, result.totalScore, 0.001)
        assertEquals(6.0, result.maxMarks, 0.001)
        assertEquals(1, result.correctCount)
        assertEquals(1, result.incorrectCount)
        assertEquals(1, result.unattemptedCount)
        assertEquals(50.0, result.accuracyPct, 0.001)
        assertFalse(ExamEngine.canNavigateToSection(sections.first(), 0, 1))
    }

    @Test
    fun examEngineFlagsStaleAndUnverifiedRules() {
        val entry = ExamRegistryEntry(
            examId = "test",
            officialName = "Test Exam",
            category = ExamCategory.SSC,
            formatType = ExamFormatType.CBT,
            description = "",
            applicableYear = "2026",
            syllabusVersion = "1",
            configVersion = "1",
            sourceTitle = "",
            sourceUrl = "",
            sourceDate = "2025-01-01",
            validFrom = "2025-01-01",
            validUntil = "2025-12-31",
            lastVerifiedAt = "2025-01-01",
            verificationStatus = VerificationStatus.VERIFIED_OFFICIAL,
            staleStatus = "CURRENT",
            availableLanguages = listOf("en")
        )
        assertTrue(ExamEngine.isRuleStale(entry, "2026-12-29"))
        assertFalse(ExamEngine.isRuleStale(entry, "2025-06-01"))
    }

    @Test
    fun masteryEngineRefusesMasteryAfterSingleCorrectAttempt() {
        val now = 100L * ClockProvider.MILLIS_PER_DAY
        val single = MasteryEngine.evaluate(
            listOf(AttemptSignal(true, "NUMERICAL", 2, true, now)),
            nowMillis = now
        )
        assertEquals("EARLY_EXPOSURE", single.level)
        assertTrue(single.score < 85.0)

        val consistent = listOf(
            AttemptSignal(true, "CONCEPTUAL", 3, true, now - 4L * ClockProvider.MILLIS_PER_DAY),
            AttemptSignal(true, "APPLICATION", 4, true, now - 3L * ClockProvider.MILLIS_PER_DAY),
            AttemptSignal(true, "STATEMENT_BASED", 4, true, now - 2L * ClockProvider.MILLIS_PER_DAY),
            AttemptSignal(true, "NUMERICAL", 5, true, now - 1L * ClockProvider.MILLIS_PER_DAY),
            AttemptSignal(true, "CONCEPTUAL", 5, true, now),
            AttemptSignal(true, "APPLICATION", 6, true, now)
        )
        val mastered = MasteryEngine.evaluate(consistent, nowMillis = now)
        assertEquals("CONSISTENT_MASTERY", mastered.level)
        assertTrue(mastered.score >= 82.0)
    }

    @Test
    fun revisionEngineAdaptsAndResetsOnForgotten() {
        val now = 1_000_000L
        val init = RevisionEngine.scheduleInitial(now)
        assertEquals(1, init.intervalDays)

        val step1 = RevisionEngine.nextSchedule(init.stageIndex, RecallRating.REMEMBERED, now)
        assertEquals(3, step1.intervalDays)
        assertEquals(1, step1.stageIndex)

        val partial = RevisionEngine.nextSchedule(step1.stageIndex, RecallRating.PARTIALLY_REMEMBERED, now)
        assertEquals(3, partial.intervalDays)

        val forgot = RevisionEngine.nextSchedule(step1.stageIndex, RecallRating.FORGOTTEN, now)
        assertEquals(1, forgot.intervalDays)
        assertEquals(0, forgot.stageIndex)
    }

    @Test
    fun mistakeClassifierReturnsUnknownWhenInsufficientEvidence() {
        assertNull(
            MistakeClassifier.diagnose(
                MistakeDiagnosisInput(true, "Q", QuestionArchetype.CONCEPTUAL, 10_000, ConfidenceLevel.HIGH)
            )
        )
        assertEquals(
            MistakeCategory.UNKNOWN,
            MistakeClassifier.diagnose(
                MistakeDiagnosisInput(false, "Simple question", QuestionArchetype.DIRECT_FACTUAL, 15_000, ConfidenceLevel.NOT_PROVIDED)
            )
        )
        assertEquals(
            MistakeCategory.MISREAD_NEGATION,
            MistakeClassifier.diagnose(
                MistakeDiagnosisInput(false, "Which is NOT true?", QuestionArchetype.CONCEPTUAL, 15_000, ConfidenceLevel.HIGH)
            )
        )
    }

    @Test
    fun packManifestValidatorBlocksZipSlipExecutableDowngradeAndUnsigned() {
        assertFalse(PackManifestValidator.isSafeEntryPath("../../evil.db"))
        assertFalse(PackManifestValidator.isSafeEntryPath("payload/hack.dex"))
        assertFalse(PackManifestValidator.isSafeEntryPath("script.sh"))
        assertTrue(PackManifestValidator.isSafeEntryPath("concepts.json"))
        assertTrue(PackManifestValidator.isSafeEntryPath("diagrams/cell.svg"))

        val manifest = PackManifest(
            packId = "p1", title = "T", examId = "ssc_cgl_t1", subjectId = "quant",
            packType = "subject", version = "1.0.0", versionCode = 1, schemaVersion = 1,
            minAppVersionCode = 1, language = "en", sizeBytes = 1000, createdAt = "2026-12-29",
            publishedAt = "2026-12-29", signatureKeyId = "k1", signatureBase64 = "abc"
        )
        val downgraded = PackManifestValidator.validate(
            manifest = manifest, appVersionCode = 1, supportedSchemaVersion = 1,
            installedVersionCode = 2, installedPackIds = emptySet(), nowEpochMillis = 1000L,
            requireSignature = true, signatureVerifier = ManifestSignatureVerifier.FailClosed
        )
        assertTrue(downgraded is ManifestValidationResult.Invalid)
        val reasons = (downgraded as ManifestValidationResult.Invalid).reasons
        assertTrue(reasons.any { it.contains("Downgrade rejected") })
        assertTrue(reasons.any { it.contains("signature") })
    }

    @Test
    fun contentQualityGateBlocksDraftAndBlockedLicensesFromProduction() {
        val draftQ = PackQuestion(
            questionId = "q1", conceptId = "c1", examId = "ssc_cgl_t1", subjectId = "s1",
            chapterId = "ch1", topicId = "t1", archetype = QuestionArchetype.CONCEPTUAL,
            difficultyLevel = 2, bodyEn = "Test?",
            options = listOf(
                PackQuestionOption("A", "Yes"),
                PackQuestionOption("B", "No", incorrectExplanation = "Wrong because...")
            ),
            correctOptionId = "A", correctExplanation = "Right because...",
            sourceId = "src1", approvalStatus = ApprovalStatus.DRAFT,
            licenseStatus = LicenseStatus.UNRESOLVED_BLOCKED
        )
        val report = ContentQualityGate.checkForProduction(draftQ)
        assertFalse(report.allowed)
        assertTrue(report.blockers.any { it.contains("Approval status") })
        assertTrue(report.blockers.any { it.contains("License status") })
    }

    @Test
    fun searchNormalizerHandlesHinglishAliases() {
        assertTrue(SearchNormalizer.matches("Percentage and Ratio basics", "pratishat"))
        assertTrue(SearchNormalizer.matches("Fundamental Rights in India", "maulik adhikar"))
    }
}
