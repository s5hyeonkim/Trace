package kr.kotlines.trace

import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.ui.GrassLevel
import kr.kotlines.trace.ui.HomeBoard
import kr.kotlines.trace.ui.solveStartIndex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomeBoardTest {
    @Test
    fun grassLevelFollowsSolvedCount() {
        assertEquals(GrassLevel.None, HomeBoard.grassLevel(0))
        assertEquals(GrassLevel.Low, HomeBoard.grassLevel(1))
        assertEquals(GrassLevel.Low, HomeBoard.grassLevel(2))
        assertEquals(GrassLevel.Mid, HomeBoard.grassLevel(3))
        assertEquals(GrassLevel.Mid, HomeBoard.grassLevel(4))
        assertEquals(GrassLevel.High, HomeBoard.grassLevel(5))
    }

    @Test
    fun sampleGrassIsEightMondayWeeksAndRestsOnSunday() {
        val grass = HomeBoard.sampleGrass()
        assertEquals(HomeBoard.WEEKS * HomeBoard.DAYS, grass.size)
        assertEquals(listOf("월", "화", "수", "목", "금", "토", "일"), HomeBoard.weekdayLabels)
        assertEquals(0, grass[6])
        assertEquals(GrassLevel.High, HomeBoard.grassLevel(grass[17]))
    }

    @Test
    fun recentUnitsFollowCatalogOrderAndSkipEmptySubjects() {
        val names = HomeBoard.recentUnits(SubjectCatalog.all).map { it.unitName }
        assertEquals(
            listOf(
                "지수함수와 로그함수",
                "삼각함수",
                "수열",
                "함수의 극한과 연속",
                "미분",
                "적분",
                "경우의 수",
                "확률",
                "통계",
            ),
            names,
        )
    }

    @Test
    fun todayProblemsAreMultipleChoiceSamples() {
        val problems = HomeBoard.todayProblems(SampleQuestions.all, SubjectCatalog.all)
        assertEquals(
            listOf("sample-algebra-001", "sample-algebra-003", "sample-calculus1-001"),
            problems.map { it.questionId },
        )
        assertEquals("지수함수와 로그함수", problems[0].unitName)
        assertEquals(2, problems[0].points)
    }

    @Test
    fun searchMatchesUnitNamesOnly() {
        assertTrue(HomeBoard.searchUnits("  ", SubjectCatalog.all).isEmpty())
        assertTrue(HomeBoard.searchUnits("수학", SubjectCatalog.all).isEmpty())
        assertTrue(HomeBoard.searchUnits("국어", SubjectCatalog.all).isEmpty())
        assertEquals(listOf("지수함수와 로그함수"), HomeBoard.searchUnits("로그", SubjectCatalog.all).map { it.unitName })
        assertEquals(listOf("미분"), HomeBoard.searchUnits("미분", SubjectCatalog.all).map { it.unitName })
    }

    @Test
    fun solveOpensTheRequestedQuestionInsideTheUnit() {
        val questions = SampleQuestions.all.filter { it.unitId == SubjectCatalog.MATH_ALGEBRA_EXP_LOG }
        assertEquals(0, solveStartIndex(questions, null))
        assertEquals(1, solveStartIndex(questions, "sample-algebra-003"))
        assertEquals(0, solveStartIndex(questions, "missing"))
    }
}
