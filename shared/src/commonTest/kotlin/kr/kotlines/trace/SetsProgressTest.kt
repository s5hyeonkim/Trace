package kr.kotlines.trace

import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.SETS_WHOLE_UNIT_NAME
import kr.kotlines.trace.domain.SetsGrade
import kr.kotlines.trace.domain.StudentProblemState
import kr.kotlines.trace.domain.StudentProblemStatus
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.questionList
import kr.kotlines.trace.domain.setsGradeOptions
import kr.kotlines.trace.domain.setsPracticeQuestionIds
import kr.kotlines.trace.domain.typeProgress
import kr.kotlines.trace.domain.unitProgress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SetsProgressTest {
    private val questions = SampleQuestions.all
    private val algebra = SubjectCatalog.math.courses.first { it.id == SubjectCatalog.MATH_ALGEBRA }
    private val expLog = algebra.units.first { it.id == SubjectCatalog.MATH_ALGEBRA_EXP_LOG }
    private val trig = algebra.units.first { it.id == SubjectCatalog.MATH_ALGEBRA_TRIG }

    @Test
    fun onlyHighSchoolGradesAreReadyWhenQuestionsExist() {
        val ready = setsGradeOptions(hasHighSchoolQuestions = true)
        assertEquals(SetsGrade.entries, ready.map { it.grade })
        assertFalse(ready.first { it.grade == SetsGrade.Middle3 }.ready)
        assertFalse(ready.first { it.grade == SetsGrade.First }.ready)
        assertTrue(ready.first { it.grade == SetsGrade.Second }.ready)
        assertTrue(ready.first { it.grade == SetsGrade.Graduate }.ready)
        assertTrue(setsGradeOptions(false).none { it.ready })
    }

    @Test
    fun unitAndTypeCountsTreatWrongAsSolved() {
        val states = mapOf(
            "sample-algebra-001" to StudentProblemState(StudentProblemStatus.CORRECT, false),
            "sample-algebra-003" to StudentProblemState(StudentProblemStatus.WRONG, true),
        )
        val units = unitProgress(
            units = listOf(expLog to algebra, trig to algebra),
            questions = questions,
            states = states,
        )
        assertEquals(listOf(2, 0), units.map { it.solved })
        assertEquals(listOf(3, 0), units.map { it.total })

        val types = typeProgress(
            units = listOf(expLog, trig),
            types = SampleQuestions.problemTypes,
            questions = questions,
            states = states,
        )
        assertEquals(listOf("로그의 뜻과 성질", SETS_WHOLE_UNIT_NAME), types.map { it.name })
        assertEquals(listOf(false, true), types.map { it.isWhole })
        assertEquals(listOf(2, 0), types.map { it.solved })
        assertEquals("지수함수와 로그함수", types[0].unitName)
    }

    @Test
    fun questionListKeepsDeployOrderAndSummary() {
        val pool = questions.filter { it.unitId == SubjectCatalog.MATH_ALGEBRA_EXP_LOG }
        val list = questionList(
            pool,
            mapOf(
                "sample-algebra-001" to StudentProblemState(StudentProblemStatus.WRONG, true),
                "sample-algebra-essay" to StudentProblemState(StudentProblemStatus.CORRECT, false),
            ),
        )
        assertEquals(listOf(1, 3, 5), list.cells.map { it.number })
        assertEquals(StudentProblemStatus.WRONG, list.cells[0].status)
        assertTrue(list.cells[0].markedDifficult)
        assertEquals(StudentProblemStatus.NOT_ATTEMPTED, list.cells[1].status)
        assertEquals(2, list.solved)
        assertEquals(3, list.total)
        assertEquals(1, list.wrong)
        assertEquals(8, list.cells[2].points)
    }

    @Test
    fun practiceUsesSelectionThenUnsolvedThenWrong() {
        val pool = questions.filter { it.problemTypeId == "pt-al-log" }
        val selected = setsPracticeQuestionIds(pool, setOf("sample-algebra-essay", "sample-algebra-001"), emptyMap())
        assertEquals(listOf("sample-algebra-001", "sample-algebra-essay"), selected)

        val unsolved = setsPracticeQuestionIds(
            pool,
            emptySet(),
            mapOf("sample-algebra-001" to StudentProblemState(StudentProblemStatus.CORRECT, false)),
        )
        assertEquals(listOf("sample-algebra-003", "sample-algebra-essay"), unsolved)

        val wrong = setsPracticeQuestionIds(
            pool,
            emptySet(),
            pool.associate { question ->
                question.id to StudentProblemState(
                    if (question.id == "sample-algebra-003") StudentProblemStatus.WRONG else StudentProblemStatus.CORRECT,
                    false,
                )
            },
        )
        assertEquals(listOf("sample-algebra-003"), wrong)
    }
}
