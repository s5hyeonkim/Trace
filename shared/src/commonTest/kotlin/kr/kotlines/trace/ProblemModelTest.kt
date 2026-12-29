package kr.kotlines.trace

import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.ShortAnswerMatch
import kr.kotlines.trace.domain.SubjectCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProblemModelTest {
    @Test
    fun choicePointsStayOnTwoThreeFourAndEssayUsesTheRubric() {
        val choice = SampleQuestions.all.first { it.kind == QuestionKind.MULTIPLE_CHOICE }
        assertTrue(choice.points in setOf(2, 3, 4))
        assertEquals(5, choice.choices.size)
        val essay = SampleQuestions.all.first { it.kind == QuestionKind.ESSAY }
        assertEquals(8, essay.points)
        val rubric = checkNotNull(essay.essayRubric)
        assertEquals(8, rubric.maxPoints)
        assertFailsWith<IllegalArgumentException> {
            rubric.copy(criteria = rubric.criteria + rubric.criteria + rubric.criteria)
        }
    }

    @Test
    fun unitNumbersKeepGaps() {
        val numbers = SampleQuestions.all.filter { it.unitId == SubjectCatalog.MATH_ALGEBRA_EXP_LOG }.map { it.number }
        assertEquals(listOf(1, 3, 5), numbers)
        assertFalse(2 in numbers)
    }

    @Test
    fun shortAnswerAndEssayGradesDoNotCarryTheIntent() {
        val short = SampleQuestions.all.first { it.kind == QuestionKind.SHORT_ANSWER }
        assertEquals(ShortAnswerMatch.VALUE, short.shortAnswerMatch)
        assertTrue(short.gradeShort(" 4 ").isCorrect)
        assertFalse(short.gradeShort("5").isCorrect)

        val value = short.copy(shortAnswer = "1/2")
        assertTrue(value.gradeShort("1 / 2").isCorrect)
        assertTrue(value.gradeShort("0.5").isCorrect)
        assertTrue(value.gradeShort("2/4").isCorrect)
        assertFalse(value.gradeShort("1/3").isCorrect)

        val form = short.copy(shortAnswer = "1/2", shortAnswerMatch = ShortAnswerMatch.FORM)
        assertTrue(form.gradeShort("1 / 2").isCorrect)
        assertFalse(form.gradeShort("2/4").isCorrect)
        assertFalse(form.gradeShort("0.5").isCorrect)

        val radical = short.copy(
            shortAnswer = "√2/2",
            acceptedAnswers = listOf("(√2)/2"),
        )
        assertTrue(radical.gradeShort("√2/2").isCorrect)
        assertTrue(radical.gradeShort("( √2 ) / 2").isCorrect)
        assertFalse(radical.gradeShort("0.707").isCorrect)

        val essay = SampleQuestions.all.first { it.kind == QuestionKind.ESSAY }
        val oneStep = essay.gradeEssay(answerCorrect = true, metCriteria = setOf(1))
        assertEquals(6, oneStep.awardedPoints)
        assertEquals(8, oneStep.maxPoints)
        assertEquals(4, essay.gradeEssay(answerCorrect = true, metCriteria = emptySet()).awardedPoints)
        assertTrue(essay.intent.isNotBlank())
        assertTrue(essay.steps.isNotEmpty())
    }
}
