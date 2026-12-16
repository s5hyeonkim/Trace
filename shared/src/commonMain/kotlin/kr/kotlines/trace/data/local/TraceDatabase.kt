package kr.kotlines.trace.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [
        SubjectEntity::class,
        CurriculumUnitEntity::class,
        SubunitEntity::class,
        ProblemTypeEntity::class,
        BaseProblemEntity::class,
        QuestionEntity::class,
        StudentProblemStateEntity::class,
        WrongNoteEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(TraceDatabaseConstructor::class)
abstract class TraceDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
    abstract fun studentProblemStateDao(): StudentProblemStateDao
    abstract fun wrongNoteDao(): WrongNoteDao
}

@Suppress("KotlinNoActualForExpect")
expect object TraceDatabaseConstructor : RoomDatabaseConstructor<TraceDatabase> {
    override fun initialize(): TraceDatabase
}
