package kr.kotlines.trace

import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.local.LocalCatalogStore
import kr.kotlines.trace.data.local.LocalLearningRecordStore
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SessionStatus
import kr.kotlines.trace.domain.StudentProblemStatus
import kr.kotlines.trace.domain.usecase.GradePracticeQuestion
import kr.kotlines.trace.domain.usecase.LoadExamSession
import kr.kotlines.trace.domain.usecase.MoveExamQuestion
import kr.kotlines.trace.domain.usecase.SaveExamAnswer
import kr.kotlines.trace.domain.usecase.SubmitExamSession
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class ExamSessionRoomTest {
    @Test
    fun draftAnswersReloadAndExamSubmitLeavesEssayPending() = runTest {
        val db = openMemoryDatabase()
        try {
            val catalog = LocalCatalogStore(db.catalogDao())
            catalog.all()
            var now = 1_000L
            val records = LocalLearningRecordStore(db.learningDao()) { "exam" }
            val sessionId = records.startSession(
                mode = SessionMode.Exam,
                configJson = "{}",
                questionIds = listOf("sample-algebra-001", "sample-algebra-essay"),
                startedAt = now,
            )
            val load = LoadExamSession(catalog, records) { now }
            val save = SaveExamAnswer(records) { now }
            val move = MoveExamQuestion(catalog, save)
            var state = load.read(sessionId)!!
            assertEquals(SessionMode.Exam, state.mode)
            assertEquals((2 + 6) * 60, state.timeLimitSec)
            assertEquals(2, state.unansweredCount)

            state = save.choice(state, 3)
            state = save.toggleDifficult(state)
            val stored = records.answers(sessionId).single()
            assertEquals(3, stored.choiceNo)
            assertTrue(stored.markedDifficult)
            assertNull(stored.gradedAt)
            assertNull(db.studentProblemStateDao().find("sample-algebra-001"))

            val reopened = load.read(sessionId)!!
            assertEquals(3, reopened.current?.choiceNo)
            assertTrue(reopened.current?.markedDifficult == true)
            assertEquals(1, reopened.answeredCount)

            state = move.next(state)
            state = save.essayText(state, "8 = 2³")
            assertEquals(0, state.unansweredCount)

            val graded = SubmitExamSession(records, catalog) { now + 5_000L }.invoke(state)!!
            assertNull(graded.score)
            val session = records.session(sessionId)!!
            assertEquals(SessionStatus.Submitted, session.status)
            assertEquals(5, session.elapsedSec)
            val essay = records.answers(sessionId).first { it.questionId == "sample-algebra-essay" }
            assertEquals("8 = 2³", essay.essayText)
            assertNull(essay.isCorrect)
            assertNull(essay.gradedAt)
            val choice = records.answers(sessionId).first { it.questionId == "sample-algebra-001" }
            assertTrue(choice.isCorrect!!)
            assertEquals(1_000L, choice.answeredAt)
        } finally {
            db.close()
        }
    }

    @Test
    fun practiceGradesEachQuestionAndKeepsEssayPending() = runTest {
        val db = openMemoryDatabase()
        try {
            val catalog = LocalCatalogStore(db.catalogDao())
            catalog.all()
            val records = LocalLearningRecordStore(db.learningDao()) { "practice" }
            val sessionId = records.startSession(
                mode = SessionMode.Practice,
                configJson = "{}",
                questionIds = listOf("sample-algebra-001", "sample-calculus1-003", "sample-algebra-essay"),
                startedAt = 10L,
            )
            val load = LoadExamSession(catalog, records) { 20L }
            val save = SaveExamAnswer(records) { 20L }
            val move = MoveExamQuestion(catalog, save)
            val grade = GradePracticeQuestion(catalog, records) { 20L }
            var state = load.read(sessionId)!!

            state = save.choice(state, 3)
            state = grade(state)
            assertTrue(state.current?.graded == true)
            assertTrue(state.current?.isCorrect == true)
            assertEquals(
                StudentProblemStatus.CORRECT,
                kr.kotlines.trace.domain.StudentProblemStatus.valueOf(
                    db.studentProblemStateDao().find("sample-algebra-001")!!.status,
                ),
            )

            state = move.next(state)
            state = save.shortAnswer(state, "0")
            state = grade(state)
            assertFalse(state.current?.isCorrect!!)

            state = move.next(state)
            state = save.essayText(state, "풀이")
            state = grade(state)
            assertFalse(state.current?.graded == true)
            assertNull(records.answers(sessionId).first { it.questionId == "sample-algebra-essay" }.gradedAt)
            assertEquals(SessionStatus.InProgress, records.session(sessionId)!!.status)
        } finally {
            db.close()
        }
    }
}
