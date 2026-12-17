package kr.kotlines.trace.data

import kr.kotlines.trace.domain.ExamSession
import kr.kotlines.trace.domain.GradedAnswerWrite
import kr.kotlines.trace.domain.ResumePoint
import kr.kotlines.trace.domain.SessionItem
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.UnitGraded

interface LearningRecordRepository {
    suspend fun startSession(
        mode: SessionMode,
        configJson: String,
        questionIds: List<String>,
        startedAt: Long,
    ): String

    /** 채점된 답이면 문항 상태와 오답 행을 같은 기록으로 갱신한다. */
    suspend fun recordGradedAnswer(write: GradedAnswerWrite)

    suspend fun items(sessionId: String): List<SessionItem>

    suspend fun gradedAtMillis(): List<Long>

    suspend fun gradedByUnit(): List<UnitGraded>

    suspend fun resume(): ResumePoint?

    suspend fun solvedQuestionIdsOn(day: String): Set<String>

    suspend fun sessions(): List<ExamSession>
}
