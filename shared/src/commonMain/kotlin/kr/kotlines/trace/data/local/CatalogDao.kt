package kr.kotlines.trace.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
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
    suspend fun insertSubunits(rows: List<SubunitEntity>)

    @Insert
    suspend fun insertProblemTypes(rows: List<ProblemTypeEntity>)

    @Insert
    suspend fun insertBaseProblems(rows: List<BaseProblemEntity>)

    @Insert
    suspend fun insertQuestions(rows: List<QuestionEntity>)

    @Transaction
    suspend fun insertCatalog(
        subjects: List<SubjectEntity>,
        units: List<CurriculumUnitEntity>,
        subunits: List<SubunitEntity>,
        problemTypes: List<ProblemTypeEntity>,
        baseProblems: List<BaseProblemEntity>,
        questions: List<QuestionEntity>,
    ) {
        insertSubjects(subjects)
        insertUnits(units)
        insertSubunits(subunits)
        insertProblemTypes(problemTypes)
        insertBaseProblems(baseProblems)
        insertQuestions(questions)
    }

    @Query("SELECT * FROM subject")
    suspend fun subjects(): List<SubjectEntity>

    @Query("SELECT * FROM curriculum_unit")
    suspend fun units(): List<CurriculumUnitEntity>

    @Query(
        """
        SELECT * FROM question
        WHERE subjectId = :subjectId AND contentTier = :contentTier
        ORDER BY unitId, number
        """,
    )
    suspend fun questions(subjectId: String, contentTier: String): List<QuestionEntity>

    @Query("SELECT * FROM question WHERE id = :id")
    suspend fun question(id: String): QuestionEntity?

    @Query("SELECT * FROM question WHERE baseProblemId = :baseProblemId AND id != :questionId ORDER BY number")
    suspend fun twins(baseProblemId: String, questionId: String): List<QuestionEntity>
}

@Dao
interface StudentProblemStateDao {
    @Query("SELECT * FROM student_problem_state WHERE questionId = :questionId")
    suspend fun find(questionId: String): StudentProblemStateEntity?

    @Query("SELECT questionId FROM student_problem_state WHERE status != :notAttempted")
    suspend fun attemptedQuestionIds(notAttempted: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(row: StudentProblemStateEntity)
}
