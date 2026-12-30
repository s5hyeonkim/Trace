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
    suspend fun insertCourses(rows: List<CourseEntity>)

    @Insert
    suspend fun insertUnits(rows: List<CurriculumUnitEntity>)

    @Insert
    suspend fun insertProblemTypes(rows: List<ProblemTypeEntity>)

    @Insert
    suspend fun insertBaseProblems(rows: List<BaseProblemEntity>)

    @Insert
    suspend fun insertQuestions(rows: List<QuestionEntity>)

    @Transaction
    suspend fun insertCatalog(
        subjects: List<SubjectEntity>,
        courses: List<CourseEntity>,
        units: List<CurriculumUnitEntity>,
        problemTypes: List<ProblemTypeEntity>,
        baseProblems: List<BaseProblemEntity>,
        questions: List<QuestionEntity>,
    ) {
        insertSubjects(subjects)
        insertCourses(courses)
        insertUnits(units)
        insertProblemTypes(problemTypes)
        insertBaseProblems(baseProblems)
        insertQuestions(questions)
    }

    @Query("SELECT * FROM subject")
    suspend fun subjects(): List<SubjectEntity>

    @Query("SELECT * FROM course ORDER BY sortOrder")
    suspend fun courses(): List<CourseEntity>

    @Query("SELECT * FROM curriculum_unit ORDER BY sortOrder")
    suspend fun units(): List<CurriculumUnitEntity>

    @Query("SELECT * FROM problem_types")
    suspend fun problemTypes(): List<ProblemTypeEntity>

    @Query(
        """
        SELECT question.* FROM question
        INNER JOIN curriculum_unit ON curriculum_unit.id = question.unitId
        INNER JOIN course ON course.id = curriculum_unit.courseId
        WHERE question.subjectId = :subjectId AND question.contentTier = :contentTier
        ORDER BY course.sortOrder, curriculum_unit.sortOrder, question.number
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

    @Query("SELECT * FROM student_problem_state WHERE questionId IN (:questionIds)")
    suspend fun findAll(questionIds: List<String>): List<StudentProblemStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(row: StudentProblemStateEntity)
}
