package `in`.abhyascore.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import `in`.abhyascore.core.database.dao.ContentDao
import `in`.abhyascore.core.database.dao.StudentDao
import `in`.abhyascore.core.database.entities.*

@Database(
    entities = [
        // Zone 1: Exam Registry & Published Content
        ExamEntity::class,
        ExamRuleEntity::class,
        SubjectEntity::class,
        ChapterEntity::class,
        TopicEntity::class,
        ConceptEntity::class,
        ConceptPrerequisiteEntity::class,
        QuestionEntity::class,
        QuestionOptionEntity::class,
        RevisionCardEntity::class,
        TerminologyEntity::class,
        SourceEntity::class,
        InstalledPackEntity::class,
        // Zone 2: Student-Owned Progress & History
        LocalProfileEntity::class,
        AttemptEntity::class,
        BookmarkEntity::class,
        NoteEntity::class,
        MistakeEntity::class,
        ConceptProgressEntity::class,
        RevisionScheduleEntity::class,
        RevisionHistoryEntity::class,
        TestSessionEntity::class,
        TestQuestionEntity::class,
        TestResultEntity::class,
        DownloadTaskEntity::class,
        UpdateHistoryEntity::class,
        ContentDisputeEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AbhyasDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun studentDao(): StudentDao

    companion object {
        const val DB_NAME = "abhyascore.db"

        fun create(context: Context): AbhyasDatabase {
            // Note: fallbackToDestructiveMigration() is intentionally NOT used to protect student data.
            return Room.databaseBuilder(
                context.applicationContext,
                AbhyasDatabase::class.java,
                DB_NAME
            ).build()
        }
    }
}
