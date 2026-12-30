package kr.kotlines.trace

import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.ExamSessionState
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.SavedAnswer
import kr.kotlines.trace.domain.SessionItem
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SessionStatus
import kr.kotlines.trace.domain.addVisibleTime
import kr.kotlines.trace.domain.examQuestionSlots
import kr.kotlines.trace.domain.examTimeLimitSec
import kr.kotlines.trace.domain.jumpToOrder
import kr.kotlines.trace.domain.moveBy
import kr.kotlines.trace.domain.remainingExamSec
import kr.kotlines.trace.domain.shouldAutoSubmit
import kr.kotlines.trace.domain.tick
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExamSessionProgressTest {
    private val questions = SampleQuestions.all.associateBy { it.id }

    @Test
    fun slotsLabelEssaysAndCountAnswers() {
        val items = listOf(
            SessionItem("s#0", "s", "sample-algebra-001", 0),
            SessionItem("s#1", "s", "sample-algebra-essay", 1),
            SessionItem("s#2", "s", "sample-calculus1-003", 2),
        )
        val slots = examQuestionSlots(
            items = items,
            questions = questions,
            answers = mapOf(
                "s#0" to SavedAnswer("s#0", "sample-algebra-001", choiceNo = 3, answeredAt = 1L),
            ),
        )
        assertEquals(listOf("1", "서1", "3"), slots.map { it.label })
        assertEquals(listOf(QuestionKind.MULTIPLE_CHOICE, QuestionKind.ESSAY, QuestionKind.SHORT_ANSWER), slots.map { it.kind })
        val state = ExamSessionState(
            sessionId = "s",
            mode = SessionMode.Exam,
            status = SessionStatus.InProgress,
            questions = slots,
            currentIndex = 0,
            startedAt = 0L,
            timeLimitSec = examTimeLimitSec(items.map { questions.getValue(it.questionId) }),
            remainingSec = 100,
            elapsedSec = 0,
        )
        assertEquals(1, state.answeredCount)
        assertEquals(2, state.unansweredCount)
        assertEquals(3, state.total)
    }

    @Test
    fun previousNextAndJumpStayInRange() {
        val items = listOf(
            SessionItem("s#0", "s", "sample-algebra-001", 0),
            SessionItem("s#1", "s", "sample-algebra-003", 1),
        )
        val state = ExamSessionState(
            sessionId = "s",
            mode = SessionMode.Practice,
            status = SessionStatus.InProgress,
            questions = examQuestionSlots(items, questions, emptyMap()),
            currentIndex = 0,
            startedAt = 0L,
            timeLimitSec = null,
            remainingSec = null,
            elapsedSec = 0,
        )
        assertFalse(state.canGoPrev)
        assertEquals(1, state.moveBy(1).currentIndex)
        assertEquals(0, state.moveBy(-1).currentIndex)
        assertEquals(1, state.jumpToOrder(1).currentIndex)
        assertEquals(0, state.jumpToOrder(9).currentIndex)
    }

    @Test
    fun examTimerUsesStartTimeAndAutoSubmitsAtZero() {
        val questions = listOf(
            SampleQuestions.all.first { it.id == "sample-algebra-001" },
            SampleQuestions.all.first { it.id == "sample-algebra-essay" },
        )
        assertEquals((2 + 6) * 60, examTimeLimitSec(questions))
        assertEquals(10, remainingExamSec(startedAt = 0L, timeLimitSec = 20, now = 10_000L))
        assertEquals(0, remainingExamSec(startedAt = 0L, timeLimitSec = 20, now = 25_000L))
        val state = ExamSessionState(
            sessionId = "s",
            mode = SessionMode.Exam,
            status = SessionStatus.InProgress,
            questions = examQuestionSlots(
                listOf(SessionItem("s#0", "s", "sample-algebra-001", 0)),
                this.questions,
                emptyMap(),
            ),
            currentIndex = 0,
            startedAt = 0L,
            timeLimitSec = 5,
            remainingSec = 5,
            elapsedSec = 0,
        )
        val timed = state.tick(now = 5_000L, inForeground = true, deltaSec = 1)
        assertEquals(0, timed.remainingSec)
        assertEquals(1, timed.current?.timeSpentSec)
        assertTrue(timed.shouldAutoSubmit())
        val background = timed.tick(now = 6_000L, inForeground = false, deltaSec = 1)
        assertEquals(1, background.current?.timeSpentSec)
        assertEquals(1, addVisibleTime(1, 4, inForeground = false))
    }
}
