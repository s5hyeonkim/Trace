package kr.kotlines.trace.data

import kr.kotlines.trace.domain.DraftAnswerWrite
import kr.kotlines.trace.domain.ExamSession
import kr.kotlines.trace.domain.GradedAnswerWrite
import kr.kotlines.trace.domain.ResumePoint
import kr.kotlines.trace.domain.SavedAnswer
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

    /**
     * 채점 전 답을 저장한다. 이미 채점된 행은 그대로 둔다.
     * 문항 상태와 오답 행은 바꾸지 않는다.
     */
    suspend fun saveDraftAnswer(write: DraftAnswerWrite)

    suspend fun session(sessionId: String): ExamSession?

    suspend fun answers(sessionId: String): List<SavedAnswer>

    /**
     * 세션의 답과 전체 시간을 한 트랜잭션으로 저장한다.
     * 서술형이 아직 자기 채점 전이면 [score]는 null이고 세션은 submitted다.
     */
    suspend fun gradeSession(
        sessionId: String,
        answers: List<GradedAnswerWrite>,
        submittedAt: Long,
        score: Int?,
        maxScore: Int,
        elapsedSec: Int?,
    )

    /** 서버가 준 해설 만료 시각을 기기에 둔다. */
    suspend fun setExplanationUnlockedUntil(sessionId: String, until: Long?)

    /** 간편 채점은 학생이 적은 초, 연습·시험 보기는 앱이 잰 초. */
    suspend fun setElapsedSec(sessionId: String, elapsedSec: Int?)

    suspend fun items(sessionId: String): List<SessionItem>

    suspend fun gradedAtMillis(): List<Long>

    suspend fun gradedByUnit(): List<UnitGraded>

    suspend fun resume(): ResumePoint?

    suspend fun solvedQuestionIdsOn(day: String): Set<String>

    suspend fun sessions(): List<ExamSession>
}
