package kr.kotlines.trace

import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.usecase.GradeQuestion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GradeQuestionTest {
    @Test
    fun gradeReportsTheSelectedIndexAndDoesNotCarryExplanation() {
        val question = SampleQuestions.all.first()
        val graded = GradeQuestion()(question, question.answerIndex)
        assertTrue(graded.isCorrect)
        assertEquals(question.id, graded.questionId)
        assertEquals(question.answerIndex, graded.correctIndex)
        assertFalse(GradeQuestion()(question, (question.answerIndex + 1) % question.choices.size).isCorrect)
    }
}
