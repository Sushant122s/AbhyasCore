package `in`.abhyascore.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import `in`.abhyascore.core.common.AppResult
import `in`.abhyascore.core.database.AbhyasDatabase
import `in`.abhyascore.core.database.LocalBackupManager
import `in`.abhyascore.core.database.entities.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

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
    fun backupExportValidatesChecksumRejectsTamperingAndRestoresSafely() = runTest {
        db.studentDao().insertAttempt(
            AttemptEntity("att_bk1", profileId, "q10", "0.1.0", "c1", "ssc_cgl_t1", "CONCEPTUAL", 2, "TOPIC_WISE", "B", "A", false, 8000L, "LOW", "GUESSING", true, null, 500L)
        )
        db.studentDao().upsertBookmark(BookmarkEntity("bm1", profileId, "CONCEPT", "c1", 500L))
        db.studentDao().upsertNote(NoteEntity("note1", profileId, "c1", "Revise trap", "", 500L, 500L))

        val exported = backupManager.exportBackupJson(profileId, 999L)
        assertTrue(exported is AppResult.Success)
        val rawJson = (exported as AppResult.Success).data

        // Validation passes on untouched backup
        val valid = backupManager.validateBackup(rawJson)
        assertTrue(valid is AppResult.Success)
        assertEquals(1, (valid as AppResult.Success).data.payload.attemptCount)

        // Tampering payload breaks SHA-256 checksum
        val tampered = rawJson.replace("Revise trap", "Hacked note")
        assertTrue(backupManager.validateBackup(tampered) is AppResult.Failure)

        // Clear local student data and restore cleanly
        db.studentDao().clearAttempts(profileId)
        db.studentDao().clearBookmarks(profileId)
        db.studentDao().clearNotes(profileId)
        assertEquals(0, db.studentDao().getAllAttempts(profileId).size)

        val restored = backupManager.restoreSafely(rawJson)
        assertTrue(restored is AppResult.Success)
        assertEquals(1, db.studentDao().getAllAttempts(profileId).size)
        assertEquals(1, db.studentDao().getAllBookmarks(profileId).size)
        assertEquals("Revise trap", db.studentDao().getAllNotes(profileId).first().body)

        // Re-restoring same backup does not duplicate append-only attempt IDs
        val restoredAgain = backupManager.restoreSafely(rawJson)
        assertTrue(restoredAgain is AppResult.Success)
        assertEquals(1, db.studentDao().getAllAttempts(profileId).size)
    }
}
