package kr.kotlines.trace

import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.QuestionKind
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
    fun subunitNumbersKeepGaps() {
        val numbers = SampleQuestions.all.filter { it.subunitId == "sub-al-log" }.map { it.number }
        assertEquals(listOf(1, 3, 5), numbers)
        assertFalse(2 in numbers)
    }

    @Test
    fun shortAnswerAndEssayGradesDoNotCarryTheIntent() {
        val short = SampleQuestions.all.first { it.kind == QuestionKind.SHORT_ANSWER }
        assertTrue(short.gradeShort(" 4 ").isCorrect)
        assertTrue(short.copy(shortAnswer = "1/2").gradeShort("1 / 2").isCorrect)
        assertFalse(short.gradeShort("5").isCorrect)

        val essay = SampleQuestions.all.first { it.kind == QuestionKind.ESSAY }
        val oneStep = essay.gradeEssay(answerCorrect = true, metCriteria = setOf(1))
        assertEquals(6, oneStep.awardedPoints)
        assertEquals(8, oneStep.maxPoints)
        assertEquals(4, essay.gradeEssay(answerCorrect = true, metCriteria = emptySet()).awardedPoints)
        assertTrue(essay.intent.isNotBlank())
        assertTrue(essay.steps.isNotEmpty())
    }
}
