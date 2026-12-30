package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.domain.GradedAnswerWrite
import kr.kotlines.trace.domain.GradedBy
import kr.kotlines.trace.domain.GradedSession
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.SessionAnswer

/** 세션 문항을 한 번에 채점한다. 연습, 시험 보기, 간편 채점의 종이 답이 이 함수를 같이 쓴다. */
class GradeExamSession(
    private val records: LearningRecordRepository,
    private val catalog: CatalogQuestionRepository,
    private val now: () -> Long = { epochMillis() },
) {
    suspend operator fun invoke(
        sessionId: String,
        answers: List<SessionAnswer>,
        elapsedSec: Int? = null,
    ): GradedSession {
        val byItem = answers.associateBy { it.sessionItemId }
        val at = now()
        val writes = mutableListOf<GradedAnswerWrite>()
        var maxScore = 0
        for (item in records.items(sessionId)) {
            val question = catalog.findById(item.questionId) ?: error("없는 문항: ${item.questionId}")
            writes += gradeItem(question, byItem[item.id], item.id, at)
            maxScore += question.points
        }
        val pending = writes.any { it.isCorrect == null }
        val score = if (pending) null else writes.sumOf { it.score ?: 0 }
        records.gradeSession(sessionId, writes, at, score, maxScore, elapsedSec)
        return GradedSession(sessionId, score, maxScore)
    }

    private fun gradeItem(
        question: Question,
        answer: SessionAnswer?,
        sessionItemId: String,
        at: Long,
    ): GradedAnswerWrite {
        val (correct, points, gradedBy) = when (question.kind) {
            QuestionKind.MULTIPLE_CHOICE -> {
                val choice = answer?.choiceNo
                val hit = choice != null && question.grade(choice - 1).isCorrect
                Triple(hit, if (hit) question.points else 0, GradedBy.Auto)
            }
            QuestionKind.SHORT_ANSWER -> {
                val hit = question.gradeShort(answer?.shortAnswer.orEmpty()).isCorrect
                Triple(hit, if (hit) question.points else 0, GradedBy.Auto)
            }
            QuestionKind.ESSAY -> {
                val self = answer?.essayAnswerCorrect
                if (self == null) return pendingEssay(question, answer, sessionItemId, at)
                val essay = question.gradeEssay(self, answer.metCriteria)
                Triple(essay.awardedPoints == essay.maxPoints, essay.awardedPoints, GradedBy.Self)
            }
        }
        return GradedAnswerWrite(
            sessionItemId = sessionItemId,
            questionId = question.id,
            problemTypeId = question.problemTypeId,
            choiceNo = answer?.choiceNo,
            shortAnswer = answer?.shortAnswer,
            essayText = answer?.essayText,
            markedDifficult = answer?.markedDifficult ?: false,
            isCorrect = correct,
            score = points,
            gradedBy = gradedBy,
            answeredAt = answer?.answeredAt ?: at,
            gradedAt = at,
            timeSpentSec = answer?.timeSpentSec,
        )
    }

    private fun pendingEssay(
        question: Question,
        answer: SessionAnswer?,
        sessionItemId: String,
        at: Long,
    ): GradedAnswerWrite = GradedAnswerWrite(
        sessionItemId = sessionItemId,
        questionId = question.id,
        problemTypeId = question.problemTypeId,
        essayText = answer?.essayText,
        markedDifficult = answer?.markedDifficult ?: false,
        isCorrect = null,
        score = null,
        gradedBy = null,
        answeredAt = answer?.answeredAt ?: at,
        gradedAt = null,
        timeSpentSec = answer?.timeSpentSec,
    )
}
