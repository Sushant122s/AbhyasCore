package `in`.abhyascore.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import `in`.abhyascore.core.common.AppResult
import `in`.abhyascore.core.database.AbhyasDatabase
import `in`.abhyascore.core.database.LocalBackupManager
import `in`.abhyascore.core.database.entities.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.security.MessageDigest

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class LocalBackupAndDatabaseTest {

    private lateinit var db: AbhyasDatabase
    private lateinit var backupManager: LocalBackupManager
    private val profileId = "local_student_default"

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AbhyasDatabase::class.java
        ).allowMainThreadQueries().build()
        backupManager = LocalBackupManager(db)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun contentUpsertDoesNotDeleteStudentProgress() = runTest {
        db.studentDao().upsertProfile(
            LocalProfileEntity(profileId, "Student", "en", "ssc_cgl_t1", 100L, 100L)
        )
        db.studentDao().insertAttempt(
            AttemptEntity("att1", profileId, "q1", "0.1.0", "c1", "ssc_cgl_t1", "NUMERICAL", 2, "ADAPTIVE", "A", "A", true, 5000L, "HIGH", null, true, null, 200L)
        )
        db.studentDao().upsertNote(
            NoteEntity("n1", profileId, "c1", "Remember 1/8 = 12.5%", "", 200L, 200L)
        )

        // Simulate content pack update in Zone 1
        db.contentDao().upsertConcepts(
            listOf(
                ConceptEntity(
                    "c1", "t1", "ch1", "sub_quant", "ssc_cgl_t1", "Updated Title v2", "", "",
                    "New objective", 2, "New basic", "New detail", "", "[]", "", "", "", "", "", "", "",
                    "updated", "0.2.0", "DRAFT", "NOT_AUDITED", "PENDING", "src1", "ORIGINAL_AUTHORED"
                )
            )
        )

        // Verify Zone 2 student data survived intact
        assertEquals(1, db.studentDao().getAllAttempts(profileId).size)
        assertEquals("Remember 1/8 = 12.5%", db.studentDao().getAllNotes(profileId).first().body)
        assertEquals("Updated Title v2", db.contentDao().getConcept("c1")?.titleEn)
    }

    @Test
    fun backupV2ExportsValidatesAndRestoresAllTwelveStudentTables() = runTest {
        val dao = db.studentDao()
        // Seed ALL 12 student-owned tables
        dao.upsertProfile(LocalProfileEntity(profileId, "Aarav", "hi", "ssc_cgl_t1", 100L, 250L))
        dao.insertAttempt(
            AttemptEntity("att_bk1", profileId, "q10", "0.1.0", "c1", "ssc_cgl_t1", "CONCEPTUAL", 2, "TOPIC_WISE", "B", "A", false, 8000L, "LOW", "GUESSING", true, "sess1", 500L)
        )
        dao.upsertBookmark(BookmarkEntity("bm1", profileId, "CONCEPT", "c1", 500L))
        dao.upsertNote(NoteEntity("note1", profileId, "c1", "Revise trap", "key formula", 500L, 550L))
        dao.upsertMistake(
            MistakeEntity("m1", "att_bk1", profileId, "q10", "c1", "GUESSING", false, 505L, null)
        )
        dao.upsertConceptProgress(
            ConceptProgressEntity(
                profileId, "c1", true, 100, 72.5, "DEVELOPING",
                """{"accuracy":70}""", """["CONCEPTUAL","NUMERICAL"]""",
                3, 66.7, 75.0, 70.0, 1, 600L
            )
        )
        dao.upsertRevisionSchedule(
            RevisionScheduleEntity("rs1", profileId, "CONCEPT", "c1", "c1", 3, 1, 900L, 600L, "PARTIALLY_REMEMBERED", "DUE")
        )
        dao.insertRevisionHistory(
            RevisionHistoryEntity("rh1", "rs1", profileId, "c1", "PARTIALLY_REMEMBERED", 1, 3, 600L)
        )
        dao.upsertTestSession(
            TestSessionEntity("sess1", profileId, "ssc_cgl_t1", "MOCK", "COMPLETED", 0, 1, 120L, """{"0":120}""", 400L, 520L, 520L)
        )
        dao.upsertTestQuestions(
            listOf(
                TestQuestionEntity("sess1", "q10", "0.1.0", 0, 0, "B", true, true, 8000L),
                TestQuestionEntity("sess1", "q11", "0.1.0", 0, 1, "A", false, true, 4000L)
            )
        )
        dao.upsertTestResult(
            TestResultEntity("sess1", profileId, "ssc_cgl_t1", 1.5, 4.0, 1, 1, 0, 50.0, 100.0, """{"topic":"pct"}""", 520L)
        )
        dao.upsertDispute(
            ContentDisputeEntity("d1", profileId, "QUESTION", "q10", "0.1.0", "WRONG_ANSWER", "Option A looks ambiguous", "OPEN", 700L)
        )

        val exported = backupManager.exportBackupJson(profileId, 999L)
        assertTrue(exported is AppResult.Success)
        val rawJson = (exported as AppResult.Success).data

        val valid = backupManager.validateBackup(rawJson)
        assertTrue(valid is AppResult.Success)
        val envelope = (valid as AppResult.Success).data
        assertEquals(LocalBackupManager.CURRENT_BACKUP_SCHEMA_VERSION, envelope.backupSchemaVersion)
        assertTrue(envelope.payload.hasProfile)
        assertEquals(1, envelope.payload.attemptCount)
        assertEquals(1, envelope.payload.bookmarkCount)
        assertEquals(1, envelope.payload.noteCount)
        assertEquals(1, envelope.payload.mistakeCount)
        assertEquals(1, envelope.payload.conceptProgressCount)
        assertEquals(1, envelope.payload.revisionScheduleCount)
        assertEquals(1, envelope.payload.revisionHistoryCount)
        assertEquals(1, envelope.payload.testSessionCount)
        assertEquals(2, envelope.payload.testQuestionCount)
        assertEquals(1, envelope.payload.testResultCount)
        assertEquals(1, envelope.payload.disputeCount)

        // Tampering payload breaks SHA-256 checksum
        val tampered = rawJson.replace("Revise trap", "Hacked note")
        assertTrue(backupManager.validateBackup(tampered) is AppResult.Failure)

        // Clear all 12 tables (clear test_questions before test_sessions!)
        dao.clearTestQuestionsForProfile(profileId)
        dao.clearTestResults(profileId)
        dao.clearTestSessions(profileId)
        dao.clearRevisionHistory(profileId)
        dao.clearRevisionSchedules(profileId)
        dao.clearConceptProgress(profileId)
        dao.clearMistakes(profileId)
        dao.clearDisputes(profileId)
        dao.clearNotes(profileId)
        dao.clearBookmarks(profileId)
        dao.clearAttempts(profileId)
        dao.clearProfile(profileId)

        assertNull(dao.getProfile(profileId))
        assertEquals(0, dao.getAllAttempts(profileId).size)
        assertEquals(0, dao.getAllTestQuestionsForProfile(profileId).size)

        // Restore all 12 tables
        val restored = backupManager.restoreSafely(rawJson)
        assertTrue(restored is AppResult.Success)

        assertEquals("Aarav", dao.getProfile(profileId)?.displayName)
        assertEquals("hi", dao.getProfile(profileId)?.preferredLanguage)
        assertEquals(1, dao.getAllAttempts(profileId).size)
        assertEquals("sess1", dao.getAllAttempts(profileId).first().sessionId)
        assertEquals(1, dao.getAllBookmarks(profileId).size)
        assertEquals("Revise trap", dao.getAllNotes(profileId).first().body)
        assertEquals("GUESSING", dao.getAllMistakes(profileId).first().category)
        assertEquals(72.5, dao.getConceptProgress(profileId, "c1")?.masteryScore ?: 0.0, 0.001)
        assertEquals("DUE", dao.getAllRevisionSchedules(profileId).first().status)
        assertEquals(1, dao.getAllRevisionHistory(profileId).size)
        assertEquals(1, dao.getAllTestSessions(profileId).size)
        assertEquals(2, dao.getAllTestQuestionsForProfile(profileId).size)
        assertEquals(1.5, dao.getTestResult("sess1")?.score ?: 0.0, 0.001)
        assertEquals("WRONG_ANSWER", dao.getAllDisputes(profileId).first().issueType)

        // Re-restoring same backup does not duplicate append-only rows
        val restoredAgain = backupManager.restoreSafely(rawJson)
        assertTrue(restoredAgain is AppResult.Success)
        assertEquals(1, dao.getAllAttempts(profileId).size)
        assertEquals(1, dao.getAllRevisionHistory(profileId).size)
        assertEquals(2, dao.getAllTestQuestionsForProfile(profileId).size)
    }

    @Test
    fun backupRejectsOrphanedTestQuestionsAndMalformedSha256WithoutPartialWrite() = runTest {
        val dao = db.studentDao()
        val orphanQuestionsJson = """[{"sessionId":"missing_session","questionId":"q1","questionVersion":"1","sectionIndex":0,"orderIndex":0,"selectedOptionId":"A","markedForReview":false,"visited":true,"timeSpentMs":1000}]"""
        val payloadObj = buildJsonObject {
            put("profileId", profileId)
            put("attemptCount", 1)
            put("bookmarkCount", 0)
            put("noteCount", 0)
            put("mistakeCount", 0)
            put("revisionScheduleCount", 0)
            put("disputeCount", 0)
            put("attemptsJson", """[{"attemptId":"att_should_not_persist","profileId":"$profileId","questionId":"q1","questionVersion":"1","conceptId":"c1","examId":"ssc_cgl_t1","archetype":"CONCEPTUAL","difficultyLevel":1,"mode":"ADAPTIVE","selectedOptionId":"A","correctOptionId":"A","isCorrect":true,"responseTimeMs":1000,"confidenceLevel":"HIGH","mistakeCategory":null,"isUnseen":true,"sessionId":null,"attemptedAt":100}]""")
            put("bookmarksJson", "[]")
            put("notesJson", "[]")
            put("hasProfile", false)
            put("conceptProgressCount", 0)
            put("revisionHistoryCount", 0)
            put("testSessionCount", 0)
            put("testQuestionCount", 1)
            put("testResultCount", 0)
            put("profileJson", "")
            put("mistakesJson", "[]")
            put("conceptProgressJson", "[]")
            put("revisionSchedulesJson", "[]")
            put("revisionHistoryJson", "[]")
            put("testSessionsJson", "[]")
            put("testQuestionsJson", orphanQuestionsJson)
            put("testResultsJson", "[]")
            put("disputesJson", "[]")
        }
        val payloadStr = Json.encodeToString(kotlinx.serialization.json.JsonObject.serializer(), payloadObj)
        val digest = sha256(payloadStr)
        val envJson = """{"backupSchemaVersion":2,"exportedAtMillis":1000,"sha256":"$digest","payload":$payloadStr}"""

        val res = backupManager.restoreSafely(envJson)
        assertTrue(res is AppResult.Failure)
        // Zero partial writes allowed!
        assertEquals(0, dao.getAllAttempts(profileId).size)

        // Blank / malformed SHA-256 rejected
        for (bad in listOf("", "not-a-hash", "z".repeat(64))) {
            val badEnv = """{"backupSchemaVersion":2,"exportedAtMillis":1000,"sha256":"$bad","payload":$payloadStr}"""
            assertTrue("Should reject sha='$bad'", backupManager.validateBackup(badEnv) is AppResult.Failure)
        }
    }

    @Test
    fun legacySchemaV1BackupStillValidatesAndRestores() = runTest {
        val v1Payload = buildJsonObject {
            put("profileId", profileId)
            put("attemptCount", 1)
            put("bookmarkCount", 0)
            put("noteCount", 1)
            put("mistakeCount", 0)
            put("revisionScheduleCount", 0)
            put("disputeCount", 0)
            put("attemptsJson", """[{"attemptId":"att_v1","profileId":"$profileId","questionId":"q1","questionVersion":"0.1.0","conceptId":"c1","examId":"ssc_cgl_t1","archetype":"FACTUAL","difficultyLevel":1,"mode":"TOPIC_WISE","selectedOptionId":"A","correctOptionId":"A","isCorrect":true,"responseTimeMs":2000,"confidenceLevel":"MEDIUM","mistakeCategory":null,"isUnseen":true,"sessionId":null,"attemptedAt":123}]""")
            put("bookmarksJson", "[]")
            put("notesJson", """[{"noteId":"n_v1","profileId":"$profileId","conceptId":"c1","body":"Old v1 note","highlightText":"","createdAt":123,"updatedAt":123}]""")
        }
        val payloadStr = Json.encodeToString(kotlinx.serialization.json.JsonObject.serializer(), v1Payload)
        val digest = sha256(payloadStr)
        val envV1Json = """{"backupSchemaVersion":1,"exportedAtMillis":500,"sha256":"$digest","payload":$payloadStr}"""

        val valid = backupManager.validateBackup(envV1Json)
        assertTrue(valid is AppResult.Success)
        assertEquals(1, (valid as AppResult.Success).data.backupSchemaVersion)

        val restored = backupManager.restoreSafely(envV1Json)
        assertTrue(restored is AppResult.Success)
        assertEquals(1, db.studentDao().getAllAttempts(profileId).size)
        assertEquals("Old v1 note", db.studentDao().getAllNotes(profileId).first().body)
    }

    private fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
