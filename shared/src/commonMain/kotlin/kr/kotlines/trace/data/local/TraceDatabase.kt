package kr.kotlines.trace.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [
        SubjectEntity::class,
        CurriculumUnitEntity::class,
        QuestionEntity::class,
        ExamQuestionRefEntity::class,
        WrongNoteEntity::class,
        AnswerCreditEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(TraceDatabaseConstructor::class)
abstract class TraceDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
    abstract fun examRefDao(): ExamRefDao
    abstract fun wrongNoteDao(): WrongNoteDao
    abstract fun answerCreditDao(): AnswerCreditDao
}

@Suppress("KotlinNoActualForExpect")
expect object TraceDatabaseConstructor : RoomDatabaseConstructor<TraceDatabase> {
    override fun initialize(): TraceDatabase
}
