package kr.kotlines.trace.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface CatalogDao {
    @Query("SELECT COUNT(*) FROM subject")
    suspend fun subjectCount(): Int

    @Insert
    suspend fun insertSubjects(rows: List<SubjectEntity>)

    @Insert
    suspend fun insertUnits(rows: List<CurriculumUnitEntity>)

    @Insert
    suspend fun insertQuestions(rows: List<QuestionEntity>)

    @Transaction
    suspend fun insertCatalog(
        subjects: List<SubjectEntity>,
        units: List<CurriculumUnitEntity>,
        questions: List<QuestionEntity>,
    ) {
        insertSubjects(subjects)
        insertUnits(units)
        insertQuestions(questions)
    }

    @Query("SELECT * FROM subject")
    suspend fun subjects(): List<SubjectEntity>

    @Query("SELECT * FROM curriculum_unit")
    suspend fun units(): List<CurriculumUnitEntity>

    @Query("SELECT * FROM question WHERE subjectId = :subjectId AND contentTier = :contentTier")
    suspend fun questions(subjectId: String, contentTier: String): List<QuestionEntity>

    @Query("SELECT * FROM question WHERE id = :id")
    suspend fun question(id: String): QuestionEntity?
}
