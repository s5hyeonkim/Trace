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
        val answer = question.answerIndex!!
        val graded = GradeQuestion()(question, answer)
        assertTrue(graded.isCorrect)
        assertEquals(question.id, graded.questionId)
        assertEquals(answer, graded.correctIndex)
        assertFalse(GradeQuestion()(question, (answer + 1) % question.choices.size).isCorrect)
    }
}
