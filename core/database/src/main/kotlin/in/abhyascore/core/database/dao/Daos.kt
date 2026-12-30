package `in`.abhyascore.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import `in`.abhyascore.core.database.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExams(items: List<ExamEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamRules(items: List<ExamRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjects(items: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapters(items: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopics(items: List<TopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConcepts(items: List<ConceptEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrerequisites(items: List<ConceptPrerequisiteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestions(items: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestionOptions(items: List<QuestionOptionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRevisionCards(items: List<RevisionCardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTerminology(items: List<TerminologyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSources(items: List<SourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInstalledPack(pack: InstalledPackEntity)

    @Query("SELECT * FROM exams ORDER BY category, official_name")
    fun observeExams(): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE exam_id = :examId LIMIT 1")
    suspend fun getExam(examId: String): ExamEntity?

    @Query("SELECT * FROM exam_rules WHERE exam_id = :examId ORDER BY display_order")
    suspend fun getExamRules(examId: String): List<ExamRuleEntity>

    @Query("SELECT * FROM subjects WHERE exam_id = :examId ORDER BY display_order")
    fun observeSubjects(examId: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM chapters WHERE subject_id = :subjectId ORDER BY display_order")
    fun observeChapters(subjectId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY subject_id, display_order")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM concepts WHERE exam_id = :examId ORDER BY chapter_id, difficulty_level")
    fun observeConceptsForExam(examId: String): Flow<List<ConceptEntity>>

    @Query("SELECT * FROM concepts WHERE chapter_id = :chapterId ORDER BY difficulty_level")
    fun observeConceptsForChapter(chapterId: String): Flow<List<ConceptEntity>>

    @Query("SELECT * FROM concepts WHERE concept_id = :conceptId LIMIT 1")
    suspend fun getConcept(conceptId: String): ConceptEntity?

    @Query("SELECT * FROM concepts")
    suspend fun getAllConcepts(): List<ConceptEntity>

    @Query("SELECT prerequisite_concept_id FROM concept_prerequisites WHERE concept_id = :conceptId")
    suspend fun getPrerequisiteIds(conceptId: String): List<String>

    @Query("SELECT * FROM concept_prerequisites")
    suspend fun getAllPrerequisites(): List<ConceptPrerequisiteEntity>

    @Query("SELECT * FROM questions WHERE exam_id = :examId")
    fun observeQuestionsForExam(examId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE concept_id = :conceptId ORDER BY difficulty_level")
    suspend fun getQuestionsForConcept(conceptId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE exam_id = :examId")
    suspend fun getQuestionsForExam(examId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions")
    suspend fun getAllQuestions(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE question_id = :questionId LIMIT 1")
    suspend fun getQuestion(questionId: String): QuestionEntity?

    @Query("SELECT * FROM question_options WHERE question_id = :questionId ORDER BY display_order")
    suspend fun getOptionsForQuestion(questionId: String): List<QuestionOptionEntity>

    @Query("SELECT * FROM revision_cards ORDER BY card_type, card_id")
    fun observeAllCards(): Flow<List<RevisionCardEntity>>

    @Query("SELECT * FROM revision_cards WHERE concept_id = :conceptId")
    suspend fun getCardsForConcept(conceptId: String): List<RevisionCardEntity>

    @Query("SELECT * FROM terminology ORDER BY term_en")
    fun observeTerminology(): Flow<List<TerminologyEntity>>

    @Query("SELECT * FROM installed_packs ORDER BY installed_at DESC")
    fun observeInstalledPacks(): Flow<List<InstalledPackEntity>>

    @Query("SELECT * FROM installed_packs WHERE pack_id = :packId LIMIT 1")
    suspend fun getInstalledPack(packId: String): InstalledPackEntity?

    @Query("SELECT COUNT(*) FROM concepts")
    suspend fun countConcepts(): Int

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun countQuestions(): Int
}

@Dao
interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LocalProfileEntity)

    @Query("SELECT * FROM local_profiles WHERE profile_id = :profileId LIMIT 1")
    suspend fun getProfile(profileId: String): LocalProfileEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttempt(attempt: AttemptEntity)

    @Query("SELECT * FROM attempts WHERE profile_id = :profileId ORDER BY attempted_at DESC")
    fun observeAttempts(profileId: String): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM attempts WHERE profile_id = :profileId ORDER BY attempted_at ASC")
    suspend fun getAllAttempts(profileId: String): List<AttemptEntity>

    @Query("SELECT * FROM attempts WHERE profile_id = :profileId AND concept_id = :conceptId ORDER BY attempted_at ASC")
    suspend fun getAttemptsForConcept(profileId: String, conceptId: String): List<AttemptEntity>

    @Query("SELECT COUNT(*) FROM attempts WHERE profile_id = :profileId AND question_id = :questionId")
    suspend fun countAttemptsForQuestion(profileId: String, questionId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE profile_id = :profileId AND target_type = :targetType AND target_id = :targetId")
    suspend fun deleteBookmark(profileId: String, targetType: String, targetId: String)

    @Query("SELECT * FROM bookmarks WHERE profile_id = :profileId ORDER BY created_at DESC")
    fun observeBookmarks(profileId: String): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE profile_id = :profileId")
    suspend fun getAllBookmarks(profileId: String): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE note_id = :noteId")
    suspend fun deleteNote(noteId: String)

    @Query("SELECT * FROM notes WHERE profile_id = :profileId ORDER BY updated_at DESC")
    fun observeNotes(profileId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE profile_id = :profileId AND concept_id = :conceptId ORDER BY updated_at DESC")
    suspend fun getNotesForConcept(profileId: String, conceptId: String): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE profile_id = :profileId")
    suspend fun getAllNotes(profileId: String): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistake(mistake: MistakeEntity)

    @Query("SELECT * FROM mistakes WHERE profile_id = :profileId ORDER BY recorded_at DESC")
    fun observeMistakes(profileId: String): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE profile_id = :profileId")
    suspend fun getAllMistakes(profileId: String): List<MistakeEntity>

    @Query("UPDATE mistakes SET resolved = 1, resolved_at = :resolvedAt WHERE mistake_id = :mistakeId")
    suspend fun resolveMistake(mistakeId: String, resolvedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConceptProgress(progress: ConceptProgressEntity)

    @Query("SELECT * FROM concept_progress WHERE profile_id = :profileId")
    fun observeConceptProgress(profileId: String): Flow<List<ConceptProgressEntity>>

    @Query("SELECT * FROM concept_progress WHERE profile_id = :profileId AND concept_id = :conceptId LIMIT 1")
    suspend fun getConceptProgress(profileId: String, conceptId: String): ConceptProgressEntity?

    @Query("SELECT * FROM concept_progress WHERE profile_id = :profileId")
    suspend fun getAllConceptProgress(profileId: String): List<ConceptProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRevisionSchedule(schedule: RevisionScheduleEntity)

    @Query("SELECT * FROM revision_schedules WHERE profile_id = :profileId AND target_type = :targetType AND target_id = :targetId LIMIT 1")
    suspend fun getRevisionSchedule(profileId: String, targetType: String, targetId: String): RevisionScheduleEntity?

    @Query("SELECT * FROM revision_schedules WHERE profile_id = :profileId ORDER BY due_at ASC")
    fun observeRevisionSchedules(profileId: String): Flow<List<RevisionScheduleEntity>>

    @Query("SELECT * FROM revision_schedules WHERE profile_id = :profileId")
    suspend fun getAllRevisionSchedules(profileId: String): List<RevisionScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRevisionHistory(history: RevisionHistoryEntity)

    @Query("SELECT * FROM revision_history WHERE profile_id = :profileId ORDER BY reviewed_at DESC")
    fun observeRevisionHistory(profileId: String): Flow<List<RevisionHistoryEntity>>

    @Query("SELECT * FROM revision_history WHERE profile_id = :profileId")
    suspend fun getAllRevisionHistory(profileId: String): List<RevisionHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTestSession(session: TestSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTestQuestions(questions: List<TestQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTestResult(result: TestResultEntity)

    @Query("SELECT * FROM test_sessions WHERE profile_id = :profileId ORDER BY updated_at DESC")
    fun observeTestSessions(profileId: String): Flow<List<TestSessionEntity>>

    @Query("SELECT * FROM test_sessions WHERE profile_id = :profileId ORDER BY started_at ASC")
    suspend fun getAllTestSessions(profileId: String): List<TestSessionEntity>

    @Query("SELECT * FROM test_sessions WHERE session_id = :sessionId LIMIT 1")
    suspend fun getTestSession(sessionId: String): TestSessionEntity?

    @Query("SELECT * FROM test_sessions WHERE profile_id = :profileId AND status IN ('IN_PROGRESS', 'INTERRUPTED') ORDER BY updated_at DESC LIMIT 1")
    suspend fun getRecoverableSession(profileId: String): TestSessionEntity?

    @Query("SELECT * FROM test_questions WHERE session_id = :sessionId ORDER BY section_index, order_index")
    suspend fun getTestQuestions(sessionId: String): List<TestQuestionEntity>

    @Query(
        """
        SELECT tq.* FROM test_questions tq
        INNER JOIN test_sessions ts ON tq.session_id = ts.session_id
        WHERE ts.profile_id = :profileId
        ORDER BY tq.session_id ASC, tq.section_index ASC, tq.order_index ASC
        """
    )
    suspend fun getAllTestQuestionsForProfile(profileId: String): List<TestQuestionEntity>

    @Query("SELECT * FROM test_results WHERE profile_id = :profileId ORDER BY completed_at DESC")
    fun observeTestResults(profileId: String): Flow<List<TestResultEntity>>

    @Query("SELECT * FROM test_results WHERE profile_id = :profileId ORDER BY completed_at ASC")
    suspend fun getAllTestResults(profileId: String): List<TestResultEntity>

    @Query("SELECT * FROM test_results WHERE session_id = :sessionId LIMIT 1")
    suspend fun getTestResult(sessionId: String): TestResultEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadTask(task: DownloadTaskEntity)

    @Query("SELECT * FROM download_tasks ORDER BY updated_at DESC")
    fun observeDownloadTasks(): Flow<List<DownloadTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUpdateHistory(history: UpdateHistoryEntity)

    @Query("SELECT * FROM update_history ORDER BY occurred_at DESC")
    fun observeUpdateHistory(): Flow<List<UpdateHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDispute(dispute: ContentDisputeEntity)

    @Query("SELECT * FROM content_disputes WHERE profile_id = :profileId ORDER BY created_at DESC")
    fun observeDisputes(profileId: String): Flow<List<ContentDisputeEntity>>

    @Query("SELECT * FROM content_disputes WHERE profile_id = :profileId")
    suspend fun getAllDisputes(profileId: String): List<ContentDisputeEntity>

    @Query("DELETE FROM attempts WHERE profile_id = :profileId")
    suspend fun clearAttempts(profileId: String)

    @Query("DELETE FROM bookmarks WHERE profile_id = :profileId")
    suspend fun clearBookmarks(profileId: String)

    @Query("DELETE FROM notes WHERE profile_id = :profileId")
    suspend fun clearNotes(profileId: String)

    @Query("DELETE FROM mistakes WHERE profile_id = :profileId")
    suspend fun clearMistakes(profileId: String)

    @Query("DELETE FROM concept_progress WHERE profile_id = :profileId")
    suspend fun clearConceptProgress(profileId: String)

    @Query("DELETE FROM revision_schedules WHERE profile_id = :profileId")
    suspend fun clearRevisionSchedules(profileId: String)

    @Query("DELETE FROM revision_history WHERE profile_id = :profileId")
    suspend fun clearRevisionHistory(profileId: String)

    @Query("DELETE FROM test_questions WHERE session_id IN (SELECT session_id FROM test_sessions WHERE profile_id = :profileId)")
    suspend fun clearTestQuestionsForProfile(profileId: String)

    @Query("DELETE FROM test_results WHERE profile_id = :profileId")
    suspend fun clearTestResults(profileId: String)

    @Query("DELETE FROM test_sessions WHERE profile_id = :profileId")
    suspend fun clearTestSessions(profileId: String)

    @Query("DELETE FROM content_disputes WHERE profile_id = :profileId")
    suspend fun clearDisputes(profileId: String)

    @Query("DELETE FROM local_profiles WHERE profile_id = :profileId")
    suspend fun clearProfile(profileId: String)
}
