package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.domain.DraftAnswerWrite
import kr.kotlines.trace.domain.ExamSession
import kr.kotlines.trace.domain.GradedAnswerWrite
import kr.kotlines.trace.domain.GradedBy
import kr.kotlines.trace.domain.KoreaTime
import kr.kotlines.trace.domain.LearningStats
import kr.kotlines.trace.domain.ResumePoint
import kr.kotlines.trace.domain.SavedAnswer
import kr.kotlines.trace.domain.SessionItem
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SessionStatus
import kr.kotlines.trace.domain.StudentProblemState
import kr.kotlines.trace.domain.StudentProblemStatus
import kr.kotlines.trace.domain.UnitGraded
import kotlin.random.Random

class LocalLearningRecordStore(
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
            elapsedSec = null,
            explanationUnlockedUntil = null,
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
        val row = gradedRow(write)
        dao.recordGraded(row.answer, row.state, row.wrong, row.clearWrong)
    }

    override suspend fun saveDraftAnswer(write: DraftAnswerWrite) {
        val existing = dao.answer(write.sessionItemId)
        if (existing?.gradedAt != null) return
        dao.upsertAnswer(
            AnswerEntity(
                sessionItemId = write.sessionItemId,
                questionId = write.questionId,
                choiceNo = write.choiceNo,
                shortAnswer = write.shortAnswer,
                essayText = write.essayText,
                markedDifficult = write.markedDifficult,
                isCorrect = null,
                score = null,
                gradedBy = null,
                answeredAt = write.answeredAt,
                gradedAt = null,
                gradedDay = null,
                timeSpentSec = write.timeSpentSec,
            ),
        )
    }

    override suspend fun session(sessionId: String): ExamSession? = dao.session(sessionId)?.toDomain()

    override suspend fun answers(sessionId: String): List<SavedAnswer> =
        dao.answers(sessionId).map { it.toDomain() }

    override suspend fun gradeSession(
        sessionId: String,
        answers: List<GradedAnswerWrite>,
        submittedAt: Long,
        score: Int?,
        maxScore: Int,
        elapsedSec: Int?,
    ) {
        val pending = answers.any { it.isCorrect == null }
        dao.gradeSession(
            rows = answers.map(::gradedRow),
            sessionId = sessionId,
            status = if (pending) SessionStatus.Submitted.stored else SessionStatus.Graded.stored,
            submittedAt = submittedAt,
            score = score,
            maxScore = maxScore,
            elapsedSec = elapsedSec,
        )
    }

    override suspend fun setExplanationUnlockedUntil(sessionId: String, until: Long?) {
        dao.setExplanationUnlockedUntil(sessionId, until)
    }

    override suspend fun setElapsedSec(sessionId: String, elapsedSec: Int?) {
        dao.setElapsedSec(sessionId, elapsedSec)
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

private fun gradedRow(write: GradedAnswerWrite): GradedRow {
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
    return GradedRow(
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
            timeSpentSec = write.timeSpentSec,
        ),
        state = state,
        wrong = wrong,
        clearWrong = clearWrong,
    )
}

private fun ExamSessionEntity.toDomain(): ExamSession = ExamSession(
    id = id,
    mode = SessionMode.fromStored(mode),
    configJson = config,
    status = SessionStatus.fromStored(status),
    startedAt = startedAt,
    submittedAt = submittedAt,
    score = score,
    maxScore = maxScore,
    elapsedSec = elapsedSec,
    explanationUnlockedUntil = explanationUnlockedUntil,
)

private fun SessionItemEntity.toDomain(): SessionItem = SessionItem(
    id = id,
    sessionId = sessionId,
    questionId = questionId,
    orderNo = orderNo,
)

private fun AnswerEntity.toDomain(): SavedAnswer = SavedAnswer(
    sessionItemId = sessionItemId,
    questionId = questionId,
    choiceNo = choiceNo,
    shortAnswer = shortAnswer,
    essayText = essayText,
    markedDifficult = markedDifficult,
    isCorrect = isCorrect,
    score = score,
    gradedBy = gradedBy?.let(GradedBy::fromStored),
    answeredAt = answeredAt,
    gradedAt = gradedAt,
    timeSpentSec = timeSpentSec,
)
