package kr.kotlines.trace.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface LearningDao {
    @Insert
    suspend fun insertSession(row: ExamSessionEntity)

    @Insert
    suspend fun insertItems(rows: List<SessionItemEntity>)

    @Transaction
    suspend fun insertSessionWithItems(session: ExamSessionEntity, items: List<SessionItemEntity>) {
        insertSession(session)
        insertItems(items)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnswer(row: AnswerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertState(row: StudentProblemStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWrong(row: WrongNoteEntity)

    @Query("DELETE FROM wrong_note WHERE userId IS NULL AND questionId = :questionId")
    suspend fun deleteLocalWrong(questionId: String)

    @Transaction
    suspend fun recordGraded(
        answer: AnswerEntity,
        state: StudentProblemStateEntity?,
        wrong: WrongNoteEntity?,
        clearWrong: Boolean,
    ) {
        upsertAnswer(answer)
        if (state != null) upsertState(state)
        if (clearWrong) deleteLocalWrong(answer.questionId)
        if (wrong != null) upsertWrong(wrong)
    }

    @Query("SELECT * FROM session_item WHERE sessionId = :sessionId ORDER BY orderNo")
    suspend fun items(sessionId: String): List<SessionItemEntity>

    @Query("SELECT * FROM exam_session")
    suspend fun sessions(): List<ExamSessionEntity>

    @Query("SELECT sessionItemId FROM answer")
    suspend fun answeredItemIds(): List<String>

    @Query("SELECT gradedAt FROM answer WHERE gradedAt IS NOT NULL")
    suspend fun gradedTimes(): List<Long>

    @Query(
        """
        SELECT question.unitId AS unitId, answer.gradedAt AS gradedAt
        FROM answer
        INNER JOIN question ON question.id = answer.questionId
        WHERE answer.gradedAt IS NOT NULL
        """,
    )
    suspend fun gradedByUnit(): List<UnitGradedRow>

    @Query("SELECT questionId FROM answer WHERE gradedDay = :day")
    suspend fun solvedOn(day: String): List<String>
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    suspend fun find(id: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(row: UserProfileEntity)
}
