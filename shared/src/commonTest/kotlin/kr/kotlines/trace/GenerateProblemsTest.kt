package kr.kotlines.trace

import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.GENERATE_POINTS
import kr.kotlines.trace.domain.GenerateSessionConfig
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.canStartGenerate
import kr.kotlines.trace.domain.pickGenerateQuestions
import kr.kotlines.trace.domain.typeGenerateCounts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GenerateProblemsTest {
    private val questions = SampleQuestions.all
    private val types = SampleQuestions.problemTypes
    private val algebra = SubjectCatalog.MATH_ALGEBRA_EXP_LOG
    private val calculus = SubjectCatalog.MATH_CALCULUS_1_DIFF

    @Test
    fun typeCountsShowTotalAndUnsolvedForSelectedUnits() {
        val counts = typeGenerateCounts(
            types = types,
            questions = questions,
            attemptedQuestionIds = setOf("sample-algebra-001"),
            unitIds = setOf(algebra, calculus),
        )
        assertEquals(listOf("pt-al-log", "pt-ca-deriv-def"), counts.map { it.problemTypeId })
        assertEquals(listOf(3, 2), counts.map { it.total })
        assertEquals(listOf(2, 2), counts.map { it.unsolved })
        assertEquals(
            emptyList(),
            typeGenerateCounts(types, questions, emptySet(), setOf(SubjectCatalog.MATH_ALGEBRA_TRIG)),
        )
    }

    @Test
    fun pickKeepsUnsolvedQuestionsInSelectedPoints() {
        val picked = pickGenerateQuestions(
            questions = questions,
            attemptedQuestionIds = setOf("sample-algebra-001"),
            unitIds = setOf(algebra, calculus),
            problemTypeIds = setOf("pt-al-log", "pt-ca-deriv-def"),
            points = setOf(2, 3),
        )
        assertEquals(listOf("sample-algebra-003", "sample-calculus1-001"), picked.map { it.id })
        assertTrue(picked.all { it.points in GENERATE_POINTS })
    }

    @Test
    fun pickIsEmptyWhenTypesOrPointsAreOff() {
        assertEquals(
            emptyList(),
            pickGenerateQuestions(questions, emptySet(), setOf(algebra), emptySet(), setOf(2, 3, 4)),
        )
        assertEquals(
            emptyList(),
            pickGenerateQuestions(questions, emptySet(), setOf(algebra), setOf("pt-al-log"), emptySet()),
        )
        assertFalse(canStartGenerate(emptySet(), setOf(algebra), setOf(2)))
        assertFalse(canStartGenerate(setOf("pt-al-log"), emptySet(), setOf(2)))
        assertFalse(canStartGenerate(setOf("pt-al-log"), setOf(algebra), emptySet()))
        assertTrue(canStartGenerate(setOf("pt-al-log"), setOf(algebra), setOf(2)))
    }

    @Test
    fun sessionConfigRoundTripsChosenUnitsTypesAndPoints() {
        val config = GenerateSessionConfig(
            unitIds = listOf(algebra),
            problemTypeIds = listOf("pt-al-log"),
            points = listOf(2, 3),
        )
        assertEquals(config, GenerateSessionConfig.fromJson(config.toJson()))
        assertTrue(config.unsolvedOnly)
    }
}
