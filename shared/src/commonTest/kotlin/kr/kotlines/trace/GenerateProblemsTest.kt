package kr.kotlines.trace

import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.GENERATE_KIND_MAX
import kr.kotlines.trace.domain.GENERATE_POINTS
import kr.kotlines.trace.domain.GenerateKindCounts
import kr.kotlines.trace.domain.GenerateSessionConfig
import kr.kotlines.trace.domain.GenerateSolvedPolicy
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.canStartGenerate
import kr.kotlines.trace.domain.clampGenerateKindCount
import kr.kotlines.trace.domain.generateSolvedPolicy
import kr.kotlines.trace.domain.generateSummary
import kr.kotlines.trace.domain.kindGenerateCounts
import kr.kotlines.trace.domain.pickGenerateQuestions
import kr.kotlines.trace.domain.pickGenerateQuestionsByKind
import kr.kotlines.trace.domain.typeGenerateCounts
import kr.kotlines.trace.domain.unitGenerateCounts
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

    @Test
    fun unitCountsShowPublicQuestionsPerMajorUnit() {
        val counts = unitGenerateCounts(
            unitIds = listOf(algebra, SubjectCatalog.MATH_ALGEBRA_TRIG, calculus),
            questions = questions,
            attemptedQuestionIds = setOf("sample-algebra-001"),
        )
        assertEquals(listOf(algebra, SubjectCatalog.MATH_ALGEBRA_TRIG, calculus), counts.map { it.unitId })
        assertEquals(listOf(3, 0, 2), counts.map { it.total })
        assertEquals(listOf(2, 0, 2), counts.map { it.unsolved })
    }

    @Test
    fun kindCountsIgnorePointFilterForEssay() {
        val counts = kindGenerateCounts(
            questions = questions,
            attemptedQuestionIds = setOf("sample-algebra-001"),
            unitIds = setOf(algebra, calculus),
            problemTypeIds = setOf("pt-al-log", "pt-ca-deriv-def"),
            points = setOf(2, 3, 4),
        )
        assertEquals(
            listOf(QuestionKind.MULTIPLE_CHOICE, QuestionKind.SHORT_ANSWER, QuestionKind.ESSAY),
            counts.map { it.kind },
        )
        assertEquals(listOf(3, 1, 1), counts.map { it.total })
        assertEquals(listOf(2, 1, 1), counts.map { it.unsolved })
    }

    @Test
    fun kindCountsClampToZeroThroughThirtyAndEstimateMinutes() {
        assertEquals(0, clampGenerateKindCount(-1))
        assertEquals(GENERATE_KIND_MAX, clampGenerateKindCount(31))
        val summary = generateSummary(GenerateKindCounts(multipleChoice = 2, shortAnswer = 1, essay = 1))
        assertEquals(4, summary.total)
        assertEquals(2 * 2 + 3 + 6, summary.estimatedMinutes)
        assertEquals(0, generateSummary(GenerateKindCounts()).total)
        assertFalse(canStartGenerate(setOf("pt-al-log"), setOf(algebra), setOf(2), GenerateKindCounts()))
        assertTrue(
            canStartGenerate(
                setOf("pt-al-log"),
                setOf(algebra),
                setOf(2),
                GenerateKindCounts(multipleChoice = 1),
            ),
        )
    }

    @Test
    fun pickByKindTakesRequestedUnsolvedCounts() {
        val picked = pickGenerateQuestionsByKind(
            questions = questions,
            attemptedQuestionIds = setOf("sample-algebra-001"),
            unitIds = setOf(algebra, calculus),
            problemTypeIds = setOf("pt-al-log", "pt-ca-deriv-def"),
            points = setOf(2, 3, 4),
            kindCounts = GenerateKindCounts(multipleChoice = 2, shortAnswer = 1, essay = 1),
        )
        assertEquals(
            listOf("sample-algebra-003", "sample-algebra-essay", "sample-calculus1-001", "sample-calculus1-003"),
            picked.map { it.id },
        )
    }

    @Test
    fun pickByKindIsShortWhenUnsolvedOnlyCannotFill() {
        assertEquals(
            emptyList(),
            pickGenerateQuestionsByKind(
                questions = questions,
                attemptedQuestionIds = setOf("sample-algebra-001", "sample-algebra-003"),
                unitIds = setOf(algebra),
                problemTypeIds = setOf("pt-al-log"),
                points = setOf(2, 3, 4),
                kindCounts = GenerateKindCounts(multipleChoice = 1),
            ),
        )
    }

    @Test
    fun includeSolvedTakesFromTheWholePool() {
        val picked = pickGenerateQuestionsByKind(
            questions = questions,
            attemptedQuestionIds = setOf("sample-algebra-001"),
            unitIds = setOf(algebra),
            problemTypeIds = setOf("pt-al-log"),
            points = setOf(2, 3, 4),
            kindCounts = GenerateKindCounts(multipleChoice = 2),
            solvedPolicy = GenerateSolvedPolicy.IncludeSolved,
        )
        assertEquals(listOf("sample-algebra-001", "sample-algebra-003"), picked.map { it.id })
    }

    @Test
    fun fillWithSolvedUsesSolvedOnlyWhenUnsolvedIsShort() {
        val picked = pickGenerateQuestionsByKind(
            questions = questions,
            attemptedQuestionIds = setOf("sample-algebra-001"),
            unitIds = setOf(algebra),
            problemTypeIds = setOf("pt-al-log"),
            points = setOf(2, 3, 4),
            kindCounts = GenerateKindCounts(multipleChoice = 2),
            solvedPolicy = GenerateSolvedPolicy.FillWithSolved,
        )
        assertEquals(listOf("sample-algebra-001", "sample-algebra-003"), picked.map { it.id })
        assertEquals(
            GenerateSolvedPolicy.UnsolvedOnly,
            generateSolvedPolicy(unsolvedOnly = true, fillWithSolved = false),
        )
        assertEquals(
            GenerateSolvedPolicy.FillWithSolved,
            generateSolvedPolicy(unsolvedOnly = true, fillWithSolved = true),
        )
        assertEquals(
            GenerateSolvedPolicy.IncludeSolved,
            generateSolvedPolicy(unsolvedOnly = false, fillWithSolved = true),
        )
    }

    @Test
    fun sessionConfigRoundTripsKindCountsAndSolvedPolicy() {
        val config = GenerateSessionConfig(
            unitIds = listOf(algebra),
            problemTypeIds = listOf("pt-al-log"),
            points = listOf(2, 3),
            unsolvedOnly = true,
            kindCounts = GenerateKindCounts(multipleChoice = 2, essay = 1),
            solvedPolicy = GenerateSolvedPolicy.FillWithSolved,
            fillWithSolved = true,
        )
        assertEquals(config, GenerateSessionConfig.fromJson(config.toJson()))
    }
}
