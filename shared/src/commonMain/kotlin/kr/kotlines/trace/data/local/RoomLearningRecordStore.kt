package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.domain.ExamSession
import kr.kotlines.trace.domain.GradedAnswerWrite
import kr.kotlines.trace.domain.KoreaTime
import kr.kotlines.trace.domain.LearningStats
import kr.kotlines.trace.domain.ResumePoint
import kr.kotlines.trace.domain.SessionItem
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SessionStatus
import kr.kotlines.trace.domain.StudentProblemState
import kr.kotlines.trace.domain.StudentProblemStatus
import kr.kotlines.trace.domain.UnitGraded
import kotlin.random.Random

class RoomLearningRecordStore(
    private val dao: LearningDao,
    private val newId: () -> String = { randomLocalId() },
) : LearningRecordRepository {
    override suspend fun startSession(
        mode: SessionMode,
        configJson: String,
        questionIds: List<String>,
        startedAt: Long,
    ): String {
        val sessionId = newId()
        val session = ExamSessionEntity(
            id = sessionId,
            mode = mode.stored,
            config = configJson,
            status = SessionStatus.InProgress.stored,
            startedAt = startedAt,
            submittedAt = null,
            score = null,
            maxScore = null,
        )
        val items = questionIds.mapIndexed { index, questionId ->
            SessionItemEntity(
                id = "$sessionId#$index",
                sessionId = sessionId,
                questionId = questionId,
                orderNo = index,
            )
        }
        dao.insertSessionWithItems(session, items)
        return sessionId
    }

    override suspend fun recordGradedAnswer(write: GradedAnswerWrite) {
        val gradedAt = write.gradedAt
        val correct = write.isCorrect
        val state: StudentProblemStateEntity?
        val wrong: WrongNoteEntity?
        val clearWrong: Boolean
        if (gradedAt != null && correct != null) {
            state = StudentProblemState(
                status = if (correct) StudentProblemStatus.CORRECT else StudentProblemStatus.WRONG,
                markedDifficult = write.markedDifficult,
            ).toEntity(write.questionId, gradedAt)
            clearWrong = correct
            wrong = if (correct) {
                null
            } else {
                WrongNoteEntity(
                    id = "local:${write.questionId}",
                    userId = null,
                    questionId = write.questionId,
                    problemTypeId = write.problemTypeId,
                    recordedAt = gradedAt,
                )
            }
        } else {
            state = null
            wrong = null
            clearWrong = false
        }
        dao.recordGraded(
            answer = AnswerEntity(
                sessionItemId = write.sessionItemId,
                questionId = write.questionId,
                choiceNo = write.choiceNo,
                shortAnswer = write.shortAnswer,
                essayText = write.essayText,
                markedDifficult = write.markedDifficult,
                isCorrect = correct,
                score = write.score,
                gradedBy = write.gradedBy?.stored,
                answeredAt = write.answeredAt,
                gradedAt = gradedAt,
                gradedDay = gradedAt?.let(KoreaTime::day),
            ),
            state = state,
            wrong = wrong,
            clearWrong = clearWrong,
        )
    }

    override suspend fun items(sessionId: String): List<SessionItem> =
        dao.items(sessionId).map { it.toDomain() }

    override suspend fun gradedAtMillis(): List<Long> = dao.gradedTimes()

    override suspend fun gradedByUnit(): List<UnitGraded> =
        dao.gradedByUnit().map { UnitGraded(it.unitId, it.gradedAt) }

    override suspend fun resume(): ResumePoint? {
        val sessionRows = dao.sessions()
        val sessions = sessionRows.map { it.toDomain() }
        val items = sessions.associate { session ->
            session.id to dao.items(session.id).map { it.toDomain() }
        }
        return LearningStats.resume(sessions, items, dao.answeredItemIds().toSet())
    }

    override suspend fun solvedQuestionIdsOn(day: String): Set<String> = dao.solvedOn(day).toSet()

    override suspend fun sessions(): List<ExamSession> = dao.sessions().map { it.toDomain() }
}

fun randomLocalId(): String =
    "${Random.nextLong().toULong().toString(16)}${Random.nextLong().toULong().toString(16)}"

private fun ExamSessionEntity.toDomain(): ExamSession = ExamSession(
    id = id,
    mode = SessionMode.fromStored(mode),
    configJson = config,
    status = SessionStatus.fromStored(status),
    startedAt = startedAt,
    submittedAt = submittedAt,
    score = score,
    maxScore = maxScore,
)

private fun SessionItemEntity.toDomain(): SessionItem = SessionItem(
    id = id,
    sessionId = sessionId,
    questionId = questionId,
    orderNo = orderNo,
)
