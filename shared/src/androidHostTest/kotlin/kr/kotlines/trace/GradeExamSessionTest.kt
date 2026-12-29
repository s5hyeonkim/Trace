package kr.kotlines.trace

import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.local.LocalCatalogStore
import kr.kotlines.trace.data.local.LocalLearningRecordStore
import kr.kotlines.trace.data.local.LocalWrongNoteStore
import kr.kotlines.trace.domain.KoreaTime
import kr.kotlines.trace.domain.SessionAnswer
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SessionStatus
import kr.kotlines.trace.domain.usecase.GradeExamSession
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class GradeExamSessionTest {
    @Test
    fun multipleChoiceAndShortAnswerAreGraded() = runTest {
        val db = openMemoryDatabase()
        try {
            val catalog = LocalCatalogStore(db.catalogDao())
            catalog.all()
            val records = LocalLearningRecordStore(db.learningDao()) { "mc-short" }
            val at = KoreaTime.at(2026, 12, 17, 15)
            val sessionId = records.startSession(
                mode = SessionMode.Quick,
                configJson = "{}",
                questionIds = listOf("sample-algebra-001", "sample-calculus1-003"),
                startedAt = at,
            )
            val items = records.items(sessionId)
            val graded = GradeExamSession(records, catalog) { at }.invoke(
                sessionId,
                listOf(
                    SessionAnswer(items[0].id, choiceNo = 3),
                    SessionAnswer(items[1].id, shortAnswer = "0"),
                ),
            )
            assertEquals(2, graded.score)
            assertEquals(6, graded.maxScore)
            val session = records.sessions().single()
            assertEquals(SessionStatus.Graded, session.status)
            assertEquals(2, session.score)
            assertEquals(6, session.maxScore)

            val multipleChoice = db.learningDao().answer(items[0].id)!!
            assertTrue(multipleChoice.isCorrect!!)
            assertEquals(2, multipleChoice.score)
            assertEquals(at, multipleChoice.gradedAt)

            val shortAnswer = db.learningDao().answer(items[1].id)!!
            assertFalse(shortAnswer.isCorrect!!)
            assertEquals(0, shortAnswer.score)
            assertEquals("0", shortAnswer.shortAnswer)
            assertEquals(
                listOf("sample-calculus1-003"),
                LocalWrongNoteStore(db.wrongNoteDao()).localNotes().map { it.questionId },
            )
        } finally {
            db.close()
        }
    }

    @Test
    fun essayWithoutSelfGradeStaysPendingAndTheRestIsGraded() = runTest {
        val db = openMemoryDatabase()
        try {
            val catalog = LocalCatalogStore(db.catalogDao())
            catalog.all()
            val records = LocalLearningRecordStore(db.learningDao()) { "essay-pending" }
            val at = KoreaTime.at(2026, 12, 17, 15)
            val sessionId = records.startSession(
                mode = SessionMode.Quick,
                configJson = "{}",
                questionIds = listOf("sample-algebra-001", "sample-calculus1-003", "sample-algebra-essay"),
                startedAt = at,
            )
            val items = records.items(sessionId)
            val graded = GradeExamSession(records, catalog) { at }.invoke(
                sessionId,
                listOf(
                    SessionAnswer(items[0].id, choiceNo = 3),
                    SessionAnswer(items[1].id, shortAnswer = "4"),
                    SessionAnswer(items[2].id, essayText = "8 = 2³"),
                ),
            )
            assertNull(graded.score)
            assertEquals(14, graded.maxScore)
            val session = records.sessions().single()
            assertEquals(SessionStatus.Submitted, session.status)
            assertNull(session.score)
            assertEquals(14, session.maxScore)

            val multipleChoice = db.learningDao().answer(items[0].id)!!
            assertTrue(multipleChoice.isCorrect!!)
            assertEquals(2, multipleChoice.score)

            val shortAnswer = db.learningDao().answer(items[1].id)!!
            assertTrue(shortAnswer.isCorrect!!)
            assertEquals(4, shortAnswer.score)

            val essay = db.learningDao().answer(items[2].id)!!
            assertEquals("8 = 2³", essay.essayText)
            assertNull(essay.isCorrect)
            assertNull(essay.score)
            assertNull(essay.gradedAt)
            assertNull(essay.gradedBy)
            assertTrue(LocalWrongNoteStore(db.wrongNoteDao()).localNotes().isEmpty())
            assertEquals(
                setOf("sample-algebra-001", "sample-calculus1-003"),
                records.solvedQuestionIdsOn(KoreaTime.day(at)),
            )
            assertNull(db.studentProblemStateDao().find("sample-algebra-essay"))
        } finally {
            db.close()
        }
    }

    @Test
    fun blankAnswersAreIncorrectWithZeroScore() = runTest {
        val db = openMemoryDatabase()
        try {
            val catalog = LocalCatalogStore(db.catalogDao())
            catalog.all()
            val records = LocalLearningRecordStore(db.learningDao()) { "blank" }
            val at = KoreaTime.at(2026, 12, 17, 15)
            val sessionId = records.startSession(
                mode = SessionMode.Quick,
                configJson = "{}",
                questionIds = listOf("sample-algebra-001", "sample-calculus1-003"),
                startedAt = at,
            )
            val items = records.items(sessionId)
            val graded = GradeExamSession(records, catalog) { at }.invoke(
                sessionId,
                listOf(
                    SessionAnswer(items[0].id),
                    SessionAnswer(items[1].id, shortAnswer = ""),
                ),
            )
            assertEquals(0, graded.score)
            assertEquals(6, graded.maxScore)
            val session = records.sessions().single()
            assertEquals(SessionStatus.Graded, session.status)
            assertEquals(0, session.score)

            val multipleChoice = db.learningDao().answer(items[0].id)!!
            assertFalse(multipleChoice.isCorrect!!)
            assertEquals(0, multipleChoice.score)
            assertNull(multipleChoice.choiceNo)

            val shortAnswer = db.learningDao().answer(items[1].id)!!
            assertFalse(shortAnswer.isCorrect!!)
            assertEquals(0, shortAnswer.score)
            assertEquals("", shortAnswer.shortAnswer)
            assertEquals(
                setOf("sample-algebra-001", "sample-calculus1-003"),
                LocalWrongNoteStore(db.wrongNoteDao()).localNotes().map { it.questionId }.toSet(),
            )
        } finally {
            db.close()
        }
    }
}
