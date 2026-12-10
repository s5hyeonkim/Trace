package kr.kotlines.trace.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ExamRefDao {
    @Query("SELECT COUNT(*) FROM exam_question_ref")
    suspend fun count(): Int

    @Insert
    suspend fun insertAll(rows: List<ExamQuestionRefEntity>)

    @Query("SELECT * FROM exam_question_ref")
    suspend fun all(): List<ExamQuestionRefEntity>

    @Query("SELECT * FROM exam_question_ref WHERE id = :id")
    suspend fun find(id: String): ExamQuestionRefEntity?
}
