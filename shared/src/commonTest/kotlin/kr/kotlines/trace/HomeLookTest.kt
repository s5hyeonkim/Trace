package kr.kotlines.trace

import kr.kotlines.trace.domain.KoreaTime
import kr.kotlines.trace.ui.HomeLook
import kr.kotlines.trace.ui.HomeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HomeLookTest {
    @Test
    fun grassStepsFollowTheBoard() {
        assertEquals(listOf(0, 1, 1, 2, 2, 3, 3, 4), listOf(0, 1, 3, 4, 7, 8, 11, 12).map(HomeLook::grassStep))
    }

    @Test
    fun unitMixSortsByCountAndKeepsSmallUnitsWhenSixOrFewer() {
        val mix = HomeLook.unitMix(listOf(unit("수열", 5), unit("미분", 20), unit("적분", 0)))
        assertEquals(listOf("미분", "수열"), mix.map { it.name })
        assertEquals(0.8, mix[0].share, 1e-9)
    }

    @Test
    fun unitMixGroupsTenOrFewerIntoEtcAtTheEndWhenMoreThanSix() {
        val units = listOf(
            unit("미분", 58), unit("삼각함수", 36), unit("수열", 25), unit("지수함수와 로그함수", 19),
            unit("적분", 9), unit("함수의 극한과 연속", 7), unit("확률", 4), unit("통계", 2),
        )
        val mix = HomeLook.unitMix(units)
        assertEquals(listOf("미분", "삼각함수", "수열", "지수함수와 로그함수", "기타"), mix.map { it.name })
        assertTrue(mix.last().isEtc)
        assertEquals(22, mix.last().count)
        assertEquals(1.0, mix.sumOf { it.share }, 1e-9)
    }

    @Test
    fun countReadsTheNumberBeforeQuestions() {
        assertEquals(58, HomeLook.countOf(HomeUnit("math", "u", "수학", "미분", detail = "58문항 · 34%")))
        assertEquals(0, HomeLook.countOf(HomeUnit("math", "u", "수학", "미분")))
    }

    @Test
    fun unitMixIsEmptyWithoutSolvedUnits() {
        assertTrue(HomeLook.unitMix(listOf(unit("미분", 0))).isEmpty())
    }

    @Test
    fun grassCellsStartOnMondayAndMarkFutureDays() {
        // 2026-12-17 목요일 15:00 KST
        val now = KoreaTime.at(2026, 12, 17, 15)
        val counts = List(KoreaTime.HOME_WEEKS * 7) { 1 }
        val cells = HomeLook.grassCells(counts, now)
        val first = cells.first()
        assertEquals(8 to 17, first.month to first.day) // 17주 전 월요일
        val todayIndex = (KoreaTime.HOME_WEEKS - 1) * 7 + 3
        assertEquals(12 to 17, cells[todayIndex].month to cells[todayIndex].day)
        assertFalse(cells[todayIndex].isFuture)
        assertTrue(cells[todayIndex + 1].isFuture)
        assertEquals("12월 17일에 1문항 풀었어요", HomeLook.cellLabel(cells[todayIndex]))
    }

    @Test
    fun monthLabelsMarkWeeksHoldingTheFirst() {
        val now = KoreaTime.at(2026, 12, 17, 15)
        val labels = HomeLook.monthLabels(HomeLook.grassCells(List(KoreaTime.HOME_WEEKS * 7) { 0 }, now))
        assertEquals(KoreaTime.HOME_WEEKS, labels.size)
        assertEquals(listOf("9월", "10월", "11월", "12월"), labels.filter { it.isNotEmpty() })
        assertEquals("12월 17일", HomeLook.todayLabel(now))
    }

    private fun unit(name: String, count: Int) = HomeUnit("math", name, "수학", name, detail = "${count}문항 · 0%")
}
