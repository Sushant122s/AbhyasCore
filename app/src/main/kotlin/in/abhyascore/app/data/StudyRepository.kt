package `in`.abhyascore.app.data

import androidx.room.withTransaction
import `in`.abhyascore.core.common.*
import `in`.abhyascore.core.database.AbhyasDatabase
import `in`.abhyascore.core.database.LocalBackupManager
import `in`.abhyascore.core.database.entities.*
import `in`.abhyascore.domain.engines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
data class MockSectionSummaryDto(
    val sectionId: String,
    val sectionName: String,
    val totalQuestions: Int,
    val correct: Int,
    val incorrect: Int,
    val unattempted: Int,
    val score: Double,
    val maxMarks: Double
)

@Serializable
data class MockResultAnalysisDto(
    val limitationNotice: String,
    val totalTimeMs: Long,
    val sectionBreakdown: List<MockSectionSummaryDto> = emptyList(),
    val topicWeaknessCounts: Map<String, Int> = emptyMap(),
    val archetypeMistakeCounts: Map<String, Int> = emptyMap(),
    val difficultyMistakeCounts: Map<String, Int> = emptyMap(),
    val mistakeCategoryCounts: Map<String, Int> = emptyMap()
)

data class QuestionWithOptions(
    val question: QuestionEntity,
    val options: List<QuestionOptionEntity>
)

data class ConceptDetailBundle(
    val concept: ConceptEntity,
    val prerequisites: List<ConceptEntity>,
    val microQuizQuestions: List<QuestionWithOptions>,
    val cards: List<RevisionCardEntity>,
    val notes: List<NoteEntity>,
    val progress: ConceptProgressEntity?,
    val isBookmarked: Boolean
)

class StudyRepository(
    private val database: AbhyasDatabase,
    private val backupManager: LocalBackupManager,
    private val clock: ClockProvider = ClockProvider.System
) {
    private val contentDao = database.contentDao()
    private val studentDao = database.studentDao()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val defaultProfileId = "local_student_default"

    suspend fun ensureDefaultProfile() {
        if (studentDao.getProfile(defaultProfileId) == null) {
            val now = clock.nowEpochMillis()
            studentDao.upsertProfile(
                LocalProfileEntity(
                    profileId = defaultProfileId,
                    displayName = "Self-Study Learner",
                    preferredLanguage = "en",
                    activeExamId = "ssc_cgl_t1",
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    fun observeExams(): Flow<List<ExamEntity>> = contentDao.observeExams()
    fun observeSubjects(examId: String): Flow<List<SubjectEntity>> = contentDao.observeSubjects(examId)
    fun observeChapters(subjectId: String): Flow<List<ChapterEntity>> = contentDao.observeChapters(subjectId)
    fun observeAllChapters(): Flow<List<ChapterEntity>> = contentDao.observeAllChapters()
    fun observeConceptsForExam(examId: String): Flow<List<ConceptEntity>> = contentDao.observeConceptsForExam(examId)
    fun observeQuestionsForExam(examId: String): Flow<List<QuestionEntity>> = contentDao.observeQuestionsForExam(examId)
    fun observeAllCards(): Flow<List<RevisionCardEntity>> = contentDao.observeAllCards()
    fun observeTerminology(): Flow<List<TerminologyEntity>> = contentDao.observeTerminology()
    fun observeInstalledPacks(): Flow<List<InstalledPackEntity>> = contentDao.observeInstalledPacks()

    fun observeAttempts(): Flow<List<AttemptEntity>> = studentDao.observeAttempts(defaultProfileId)
    fun observeBookmarks(): Flow<List<BookmarkEntity>> = studentDao.observeBookmarks(defaultProfileId)
    fun observeNotes(): Flow<List<NoteEntity>> = studentDao.observeNotes(defaultProfileId)
    fun observeMistakes(): Flow<List<MistakeEntity>> = studentDao.observeMistakes(defaultProfileId)
    fun observeConceptProgress(): Flow<List<ConceptProgressEntity>> = studentDao.observeConceptProgress(defaultProfileId)
    fun observeRevisionSchedules(): Flow<List<RevisionScheduleEntity>> = studentDao.observeRevisionSchedules(defaultProfileId)
    fun observeRevisionHistory(): Flow<List<RevisionHistoryEntity>> = studentDao.observeRevisionHistory(defaultProfileId)
    fun observeTestSessions(): Flow<List<TestSessionEntity>> = studentDao.observeTestSessions(defaultProfileId)
    fun observeTestResults(): Flow<List<TestResultEntity>> = studentDao.observeTestResults(defaultProfileId)
    fun observeDisputes(): Flow<List<ContentDisputeEntity>> = studentDao.observeDisputes(defaultProfileId)
    fun observeUpdateHistory(): Flow<List<UpdateHistoryEntity>> = studentDao.observeUpdateHistory()
    fun observeDownloadTasks(): Flow<List<DownloadTaskEntity>> = studentDao.observeDownloadTasks()

    suspend fun getExamRules(examId: String): List<ExamRuleEntity> = contentDao.getExamRules(examId)

    suspend fun getAllPrerequisitesMap(): Map<String, List<String>> =
        contentDao.getAllPrerequisites()
            .groupBy({ it.conceptId }, { it.prerequisiteConceptId })

    suspend fun getConceptDetail(conceptId: String, quizSize: Int): ConceptDetailBundle? {
        val concept = contentDao.getConcept(conceptId) ?: return null
        val prereqIds = contentDao.getPrerequisiteIds(conceptId)
        val prereqs = prereqIds.mapNotNull { contentDao.getConcept(it) }
        val qs = contentDao.getQuestionsForConcept(conceptId).take(quizSize).map { q ->
            QuestionWithOptions(q, contentDao.getOptionsForQuestion(q.questionId))
        }
        val cards = contentDao.getCardsForConcept(conceptId)
        val notes = studentDao.getNotesForConcept(defaultProfileId, conceptId)
        val progress = studentDao.getConceptProgress(defaultProfileId, conceptId)
        val bookmarked = studentDao.getAllBookmarks(defaultProfileId)
            .any { it.targetType == "CONCEPT" && it.targetId == conceptId }
        return ConceptDetailBundle(concept, prereqs, qs, cards, notes, progress, bookmarked)
    }

    suspend fun markConceptRead(conceptId: String, pct: Int = 100) {
        val existing = studentDao.getConceptProgress(defaultProfileId, conceptId)
        val now = clock.nowEpochMillis()
        studentDao.upsertConceptProgress(
            existing?.copy(isRead = true, readProgressPct = maxOf(existing.readProgressPct, pct), updatedAt = now)
                ?: ConceptProgressEntity(
                    profileId = defaultProfileId,
                    conceptId = conceptId,
                    isRead = true,
                    readProgressPct = pct,
                    masteryScore = 0.0,
                    masteryLevel = "NOT_STARTED",
                    factorBreakdownJson = "{}",
                    archetypesAttemptedJson = "[]",
                    distinctDaysCount = 0,
                    unseenAccuracyPct = 0.0,
                    last7dRecallPct = 0.0,
                    last30dRecallPct = 0.0,
                    repeatedMistakeCount = 0,
                    updatedAt = now
                )
        )
        // Ensure spaced revision entry exists without duplicating
        if (studentDao.getRevisionSchedule(defaultProfileId, "CONCEPT", conceptId) == null) {
            val init = RevisionEngine.scheduleInitial(now)
            studentDao.upsertRevisionSchedule(
                RevisionScheduleEntity(
                    scheduleId = UUID.randomUUID().toString(),
                    profileId = defaultProfileId,
                    targetType = "CONCEPT",
                    targetId = conceptId,
                    conceptId = conceptId,
                    intervalDays = init.intervalDays,
                    stageIndex = init.stageIndex,
                    dueAt = init.dueAtMillis,
                    lastReviewedAt = init.lastReviewedAtMillis,
                    lastRecallRating = "INITIAL",
                    status = init.status
                )
            )
        }
    }

    suspend fun recordAttempt(
        question: QuestionEntity,
        selectedOptionId: String,
        responseTimeMs: Long,
        confidence: ConfidenceLevel,
        mode: PracticeMode,
        selfMistakeCategory: MistakeCategory? = null,
        sessionId: String? = null
    ): AttemptEntity {
        val now = clock.nowEpochMillis()
        val priorCount = studentDao.countAttemptsForQuestion(defaultProfileId, question.questionId)
        val isCorrect = selectedOptionId == question.correctOptionId
        val archetype = runCatching { QuestionArchetype.valueOf(question.archetype) }
            .getOrDefault(QuestionArchetype.CONCEPTUAL)
        val diagnosed = MistakeClassifier.diagnose(
            MistakeDiagnosisInput(
                isCorrect = isCorrect,
                questionBody = question.bodyEn,
                archetype = archetype,
                responseTimeMs = responseTimeMs,
                confidenceLevel = confidence,
                selfReportedCategory = selfMistakeCategory
            )
        )

        val attempt = AttemptEntity(
            attemptId = UUID.randomUUID().toString(),
            profileId = defaultProfileId,
            questionId = question.questionId,
            questionVersion = question.contentVersion,
            conceptId = question.conceptId,
            examId = question.examId,
            archetype = question.archetype,
            difficultyLevel = question.difficultyLevel,
            mode = mode.name,
            selectedOptionId = selectedOptionId,
            correctOptionId = question.correctOptionId,
            isCorrect = isCorrect,
            responseTimeMs = responseTimeMs.coerceAtLeast(0L),
            confidenceLevel = confidence.name,
            mistakeCategory = diagnosed?.name,
            isUnseen = priorCount == 0,
            sessionId = sessionId,
            attemptedAt = now
        )

        database.withTransaction {
            studentDao.insertAttempt(attempt)
            if (!isCorrect) {
                studentDao.upsertMistake(
                    MistakeEntity(
                        mistakeId = UUID.randomUUID().toString(),
                        attemptId = attempt.attemptId,
                        profileId = defaultProfileId,
                        questionId = question.questionId,
                        conceptId = question.conceptId,
                        category = diagnosed?.name ?: MistakeCategory.UNKNOWN.name,
                        resolved = false,
                        recordedAt = now,
                        resolvedAt = null
                    )
                )
            }
            recomputeConceptMasteryInternal(question.conceptId, now)
        }
        return attempt
    }

    private suspend fun recomputeConceptMasteryInternal(conceptId: String, now: Long) {
        val all = studentDao.getAttemptsForConcept(defaultProfileId, conceptId)
        val signals = all.map {
            AttemptSignal(
                isCorrect = it.isCorrect,
                archetype = it.archetype,
                difficultyLevel = it.difficultyLevel,
                isUnseen = it.isUnseen,
                attemptedAtMillis = it.attemptedAt,
                confidenceLevel = runCatching { ConfidenceLevel.valueOf(it.confidenceLevel) }
                    .getOrDefault(ConfidenceLevel.NOT_PROVIDED)
            )
        }
        val est = MasteryEngine.evaluate(signals, now)
        val existing = studentDao.getConceptProgress(defaultProfileId, conceptId)
        studentDao.upsertConceptProgress(
            ConceptProgressEntity(
                profileId = defaultProfileId,
                conceptId = conceptId,
                isRead = existing?.isRead ?: false,
                readProgressPct = existing?.readProgressPct ?: 0,
                masteryScore = est.score,
                masteryLevel = est.level,
                factorBreakdownJson = json.encodeToString(est.factors),
                archetypesAttemptedJson = json.encodeToString(all.map { it.archetype }.distinct()),
                distinctDaysCount = est.distinctDays,
                unseenAccuracyPct = est.unseenAccuracyPct,
                last7dRecallPct = est.delayedRecall7dPct,
                last30dRecallPct = est.delayedRecall30dPct,
                repeatedMistakeCount = est.repeatedMistakeCount,
                updatedAt = now
            )
        )
    }

    suspend fun recordRevisionReview(schedule: RevisionScheduleEntity, rating: RecallRating) {
        val now = clock.nowEpochMillis()
        val next = RevisionEngine.nextSchedule(schedule.stageIndex, rating, now)
        database.withTransaction {
            studentDao.upsertRevisionSchedule(
                schedule.copy(
                    stageIndex = next.stageIndex,
                    intervalDays = next.intervalDays,
                    dueAt = next.dueAtMillis,
                    lastReviewedAt = now,
                    lastRecallRating = rating.name,
                    status = next.status
                )
            )
            studentDao.insertRevisionHistory(
                RevisionHistoryEntity(
                    historyId = UUID.randomUUID().toString(),
                    scheduleId = schedule.scheduleId,
                    profileId = defaultProfileId,
                    targetId = schedule.targetId,
                    recallRating = rating.name,
                    previousIntervalDays = schedule.intervalDays,
                    nextIntervalDays = next.intervalDays,
                    reviewedAt = now
                )
            )
        }
    }

    suspend fun toggleBookmark(targetType: String, targetId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            studentDao.deleteBookmark(defaultProfileId, targetType, targetId)
        } else {
            studentDao.upsertBookmark(
                BookmarkEntity(
                    bookmarkId = UUID.randomUUID().toString(),
                    profileId = defaultProfileId,
                    targetType = targetType,
                    targetId = targetId,
                    createdAt = clock.nowEpochMillis()
                )
            )
        }
    }

    suspend fun saveNote(conceptId: String, body: String, highlightText: String = "") {
        if (body.isBlank()) return
        val now = clock.nowEpochMillis()
        studentDao.upsertNote(
            NoteEntity(
                noteId = UUID.randomUUID().toString(),
                profileId = defaultProfileId,
                conceptId = conceptId,
                body = body.trim(),
                highlightText = highlightText.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun deleteNote(noteId: String) = studentDao.deleteNote(noteId)

    suspend fun submitDispute(
        targetType: String,
        targetId: String,
        issueType: DisputeIssueType,
        description: String,
        contentVersion: String = "unknown"
    ) {
        studentDao.upsertDispute(
            ContentDisputeEntity(
                disputeId = UUID.randomUUID().toString(),
                profileId = defaultProfileId,
                targetType = targetType,
                targetId = targetId,
                contentVersion = contentVersion,
                issueType = issueType.name,
                description = description.trim(),
                status = "QUEUED_OFFLINE",
                createdAt = clock.nowEpochMillis()
            )
        )
    }

    suspend fun buildPracticeSession(
        examId: String,
        mode: PracticeMode,
        count: Int,
        chapterIdFilter: String? = null
    ): List<QuestionWithOptions> {
        val rawQs = contentDao.getQuestionsForExam(examId)
        val qs = if (chapterIdFilter != null) rawQs.filter { it.chapterId == chapterIdFilter } else rawQs
        if (qs.isEmpty()) return emptyList()
        val attempts = studentDao.getAllAttempts(defaultProfileId)
        val summary = attempts.groupBy { it.questionId }.mapValues { (qid, list) ->
            QuestionAttemptSummary(qid, list.size, list.count { !it.isCorrect }, list.maxOf { it.attemptedAt })
        }
        val bookmarked = studentDao.getAllBookmarks(defaultProfileId)
            .filter { it.targetType == "QUESTION" }.map { it.targetId }.toSet()
        val weak = studentDao.getAllConceptProgress(defaultProfileId)
            .filter { it.masteryScore < 65.0 }.map { it.conceptId }.toSet()

        val ordered = when (mode) {
            PracticeMode.BOOKMARKED -> qs.filter { it.questionId in bookmarked }
            PracticeMode.INCORRECT_REPLAY -> qs.filter { (summary[it.questionId]?.incorrectCount ?: 0) > 0 }
            PracticeMode.UNSEEN_ONLY -> qs.filter { (summary[it.questionId]?.attempts ?: 0) == 0 }
            PracticeMode.WEAK_CONCEPT -> qs.filter { it.conceptId in weak }.ifEmpty { qs }
            PracticeMode.ADAPTIVE -> qs.sortedWith(
                compareByDescending<QuestionEntity> { it.conceptId in weak }
                    .thenBy { summary[it.questionId]?.attempts ?: 0 }
                    .thenByDescending { summary[it.questionId]?.incorrectCount ?: 0 }
                    .thenBy { it.difficultyLevel }
            )
            PracticeMode.RANDOMIZED -> qs.shuffled()
            else -> qs.sortedBy { it.difficultyLevel }
        }.take(count.coerceAtLeast(1))

        return ordered.map { q -> QuestionWithOptions(q, contentDao.getOptionsForQuestion(q.questionId)) }
    }

    suspend fun createOrResumeMockSession(examId: String, testType: String, questionLimit: Int = 20): Pair<TestSessionEntity, List<QuestionWithOptions>>? {
        val existing = studentDao.getRecoverableSession(defaultProfileId)
        if (existing != null && existing.examId == examId) {
            val savedQs = studentDao.getTestQuestions(existing.sessionId)
            val fullQs = savedQs.mapNotNull { tq ->
                val q = contentDao.getQuestion(tq.questionId) ?: return@mapNotNull null
                QuestionWithOptions(q, contentDao.getOptionsForQuestion(q.questionId))
            }
            if (fullQs.isNotEmpty()) return existing to fullQs
        }

        val pool = contentDao.getQuestionsForExam(examId).shuffled().take(questionLimit)
        if (pool.isEmpty()) return null
        val rules = contentDao.getExamRules(examId)
        val totalSeconds = (if (rules.isNotEmpty()) rules.sumOf { it.durationMinutes } else 20) * 60L
        val sessionDuration = minOf(totalSeconds, (pool.size * 60L).coerceAtLeast(300L))
        val now = clock.nowEpochMillis()
        val sessionId = UUID.randomUUID().toString()
        val session = TestSessionEntity(
            sessionId = sessionId,
            profileId = defaultProfileId,
            examId = examId,
            testType = testType,
            status = TestSessionStatus.IN_PROGRESS.name,
            currentSectionIndex = 0,
            currentQuestionIndex = 0,
            remainingSeconds = sessionDuration,
            sectionRemainingSecondsJson = "{}",
            startedAt = now,
            updatedAt = now,
            completedAt = null
        )
        val tqs = pool.mapIndexed { idx, q ->
            val secIdx = resolveSectionIndexForSubject(q.subjectId, rules)
            TestQuestionEntity(sessionId, q.questionId, q.contentVersion, secIdx, idx, null, false, idx == 0, 0L)
        }
        database.withTransaction {
            studentDao.upsertTestSession(session)
            studentDao.upsertTestQuestions(tqs)
        }
        val bundled = pool.map { QuestionWithOptions(it, contentDao.getOptionsForQuestion(it.questionId)) }
        return session to bundled
    }

    private fun resolveSectionIndexForSubject(subjectId: String, rules: List<ExamRuleEntity>): Int {
        if (rules.isEmpty()) return 0
        val sub = subjectId.lowercase()
        val matched = rules.indexOfFirst { rule ->
            val key = "${rule.sectionId} ${rule.sectionName}".lowercase()
            when {
                sub.contains("quant") || sub.contains("math") -> key.contains("quant") || key.contains("math") || key.contains("aptitude")
                sub.contains("polity") || sub.contains("awareness") || sub.contains("gk") || sub.contains("general") ->
                    key.contains("awareness") || key.contains("general") || key.contains("gk") || key.contains("polity")
                sub.contains("reason") || sub.contains("logic") -> key.contains("reason") || key.contains("intelligence")
                sub.contains("eng") -> key.contains("eng") || key.contains("comprehension")
                sub.contains("bio") -> key.contains("bio")
                sub.contains("phys") -> key.contains("phys")
                sub.contains("chem") -> key.contains("chem")
                else -> false
            }
        }
        return if (matched >= 0) matched else 0
    }

    suspend fun getSavedMockAnswers(sessionId: String): Map<String, String> =
        studentDao.getTestQuestions(sessionId).mapNotNull { tq ->
            tq.selectedOptionId?.let { tq.questionId to it }
        }.toMap()

    suspend fun getSavedMockFlags(sessionId: String): Set<String> =
        studentDao.getTestQuestions(sessionId).filter { it.markedForReview }.map { it.questionId }.toSet()

    suspend fun persistMockSelection(
        session: TestSessionEntity,
        questionId: String,
        selectedOptionId: String?,
        markedForReview: Boolean,
        remainingSeconds: Long,
        timeSpentDeltaMs: Long = 0L,
        currentSectionIndex: Int = session.currentSectionIndex,
        currentQuestionIndex: Int = session.currentQuestionIndex
    ) {
        val now = clock.nowEpochMillis()
        val existingList = studentDao.getTestQuestions(session.sessionId)
        val target = existingList.firstOrNull { it.questionId == questionId } ?: return
        database.withTransaction {
            studentDao.upsertTestQuestions(
                listOf(
                    target.copy(
                        selectedOptionId = selectedOptionId,
                        markedForReview = markedForReview,
                        visited = true,
                        timeSpentMs = (target.timeSpentMs + timeSpentDeltaMs.coerceAtLeast(0L)).coerceAtLeast(0L)
                    )
                )
            )
            studentDao.upsertTestSession(
                session.copy(
                    currentSectionIndex = currentSectionIndex,
                    currentQuestionIndex = currentQuestionIndex,
                    remainingSeconds = remainingSeconds.coerceAtLeast(0L),
                    updatedAt = now
                )
            )
        }
    }

    suspend fun persistMockTimerTick(
        session: TestSessionEntity,
        remainingSeconds: Long,
        activeQuestionId: String?,
        elapsedDeltaMs: Long
    ) {
        val now = clock.nowEpochMillis()
        database.withTransaction {
            if (activeQuestionId != null && elapsedDeltaMs > 0L) {
                val target = studentDao.getTestQuestions(session.sessionId)
                    .firstOrNull { it.questionId == activeQuestionId }
                if (target != null) {
                    studentDao.upsertTestQuestions(
                        listOf(target.copy(visited = true, timeSpentMs = target.timeSpentMs + elapsedDeltaMs))
                    )
                }
            }
            studentDao.upsertTestSession(
                session.copy(remainingSeconds = remainingSeconds.coerceAtLeast(0L), updatedAt = now)
            )
        }
    }

    suspend fun submitMockSession(session: TestSessionEntity): TestResultEntity {
        val now = clock.nowEpochMillis()
        val rules = contentDao.getExamRules(session.examId).map { r ->
            ExamSectionRule(
                r.sectionId, r.sectionName, r.questionCount, r.maxMarks,
                r.durationMinutes, r.marksCorrect, r.marksIncorrect, r.marksUnattempted,
                r.sectionalTimingLocked, r.allowBackNavigation, r.displayOrder
            )
        }
        val defaultSectionId = rules.firstOrNull()?.sectionId ?: "default"
        val savedQs = studentDao.getTestQuestions(session.sessionId)
        val gradedInputs = savedQs.mapNotNull { tq ->
            val q = contentDao.getQuestion(tq.questionId) ?: return@mapNotNull null
            val sectionId = rules.getOrNull(tq.sectionIndex)?.sectionId ?: defaultSectionId
            GradedItemInput(
                questionId = q.questionId,
                sectionId = sectionId,
                conceptId = q.conceptId,
                archetype = q.archetype,
                difficultyLevel = q.difficultyLevel,
                selectedOptionId = tq.selectedOptionId,
                correctOptionId = q.correctOptionId,
                timeSpentMs = tq.timeSpentMs
            )
        }
        val scoreRes = ExamEngine.scoreAttempt(rules, gradedInputs)
        val analysisPayload = MockResultAnalysisDto(
            limitationNotice = scoreRes.limitationNotice,
            totalTimeMs = scoreRes.totalTimeMs,
            sectionBreakdown = scoreRes.sectionBreakdown.map {
                MockSectionSummaryDto(
                    it.sectionId, it.sectionName, it.totalQuestions,
                    it.correct, it.incorrect, it.unattempted, it.score, it.maxMarks
                )
            },
            topicWeaknessCounts = scoreRes.topicWeaknessCounts,
            archetypeMistakeCounts = scoreRes.archetypeMistakeCounts,
            difficultyMistakeCounts = scoreRes.difficultyMistakeCounts.mapKeys { (k, _) -> k.toString() },
            mistakeCategoryCounts = scoreRes.mistakeCategoryCounts
        )
        val resultEntity = TestResultEntity(
            sessionId = session.sessionId,
            profileId = defaultProfileId,
            examId = session.examId,
            score = scoreRes.totalScore,
            maxMarks = scoreRes.maxMarks,
            correctCount = scoreRes.correctCount,
            incorrectCount = scoreRes.incorrectCount,
            unattemptedCount = scoreRes.unattemptedCount,
            accuracyPct = scoreRes.accuracyPct,
            attemptRatePct = scoreRes.attemptRatePct,
            analysisJson = json.encodeToString(analysisPayload),
            completedAt = now
        )
        database.withTransaction {
            studentDao.upsertTestSession(
                session.copy(status = TestSessionStatus.COMPLETED.name, updatedAt = now, completedAt = now)
            )
            studentDao.upsertTestResult(resultEntity)
        }
        return resultEntity
    }

    suspend fun exportBackupJson(): AppResult<String> = backupManager.exportBackupJson(defaultProfileId, clock.nowEpochMillis())
    fun validateBackupJson(raw: String) = backupManager.validateBackup(raw)
    suspend fun restoreBackupJson(raw: String) = backupManager.restoreSafely(raw)

    suspend fun searchAll(query: String): Pair<List<ConceptEntity>, List<QuestionEntity>> {
        if (query.isBlank()) return emptyList<ConceptEntity>() to emptyList()
        val concepts = contentDao.getAllConcepts().filter { SearchNormalizer.matches(it.searchText, query) }.take(25)
        val questions = contentDao.getAllQuestions().filter { SearchNormalizer.matches(it.searchText, query) }.take(30)
        return concepts to questions
    }

    suspend fun clearAllStudentData() {
        database.withTransaction {
            studentDao.clearAttempts(defaultProfileId)
            studentDao.clearBookmarks(defaultProfileId)
            studentDao.clearNotes(defaultProfileId)
            studentDao.clearMistakes(defaultProfileId)
            studentDao.clearConceptProgress(defaultProfileId)
            studentDao.clearRevisionSchedules(defaultProfileId)
            studentDao.clearRevisionHistory(defaultProfileId)
            studentDao.clearTestResults(defaultProfileId)
            studentDao.clearTestSessions(defaultProfileId)
            studentDao.clearDisputes(defaultProfileId)
        }
    }
}
