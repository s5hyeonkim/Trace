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

    @Transaction
    suspend fun gradeSession(
        rows: List<GradedRow>,
        sessionId: String,
        status: String,
        submittedAt: Long,
        score: Int?,
        maxScore: Int,
        elapsedSec: Int?,
    ) {
        for (row in rows) recordGraded(row.answer, row.state, row.wrong, row.clearWrong)
        markGraded(sessionId, status, submittedAt, score, maxScore, elapsedSec)
    }

    @Query(
        """
        UPDATE exam_session
        SET status = :status, submittedAt = :submittedAt, score = :score, maxScore = :maxScore,
            elapsedSec = :elapsedSec
        WHERE id = :id
        """,
    )
    suspend fun markGraded(
        id: String,
        status: String,
        submittedAt: Long,
        score: Int?,
        maxScore: Int,
        elapsedSec: Int?,
    )

    @Query("UPDATE exam_session SET explanationUnlockedUntil = :until WHERE id = :sessionId")
    suspend fun setExplanationUnlockedUntil(sessionId: String, until: Long?)

    @Query("UPDATE exam_session SET elapsedSec = :elapsedSec WHERE id = :sessionId")
    suspend fun setElapsedSec(sessionId: String, elapsedSec: Int?)

    @Query("SELECT * FROM answer WHERE sessionItemId = :sessionItemId")
    suspend fun answer(sessionItemId: String): AnswerEntity?

    @Query(
        """
        SELECT answer.* FROM answer
        INNER JOIN session_item ON session_item.id = answer.sessionItemId
        WHERE session_item.sessionId = :sessionId
        ORDER BY session_item.orderNo
        """,
    )
    suspend fun answers(sessionId: String): List<AnswerEntity>

    @Query("SELECT * FROM session_item WHERE sessionId = :sessionId ORDER BY orderNo")
    suspend fun items(sessionId: String): List<SessionItemEntity>

    @Query("SELECT * FROM exam_session WHERE id = :id")
    suspend fun session(id: String): ExamSessionEntity?

    @Query("SELECT * FROM exam_session")
    suspend fun sessions(): List<ExamSessionEntity>

    @Query(
        """
        SELECT sessionItemId FROM answer
        WHERE choiceNo IS NOT NULL
           OR (shortAnswer IS NOT NULL AND shortAnswer != '')
           OR (essayText IS NOT NULL AND essayText != '')
        """,
    )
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

data class GradedRow(
    val answer: AnswerEntity,
    val state: StudentProblemStateEntity?,
    val wrong: WrongNoteEntity?,
    val clearWrong: Boolean,
)

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    suspend fun find(id: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(row: UserProfileEntity)
}
