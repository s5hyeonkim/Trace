package kr.kotlines.trace

import kr.kotlines.trace.ui.TraceNavigation
import kr.kotlines.trace.ui.TraceRoute
import kr.kotlines.trace.ui.TraceTab
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TraceNavigationTest {
    @Test
    fun tabsSwitchAndBackReturnsToTheTabRoot() {
        val home = TraceNavigation()
        assertEquals(TraceTab.Home, home.tab)
        assertTrue(home.showsTabBar)

        val exam = home.select(TraceTab.Exam)
        assertEquals(TraceTab.Exam, exam.tab)
        assertTrue(exam.showsTabBar)

        val solve = exam.push(TraceRoute.Solve("math"))
        assertEquals(TraceRoute.Solve("math"), solve.route)
        assertFalse(solve.showsTabBar)

        val back = solve.back()
        assertEquals(TraceTab.Exam, back.tab)
        assertEquals(TraceRoute.Root, back.route)
        assertTrue(back.showsTabBar)
        assertEquals(back, back.back())
    }

    @Test
    fun leavingATabKeepsItsStack() {
        val solve = TraceNavigation().select(TraceTab.Exam).push(TraceRoute.Solve("math"))
        val ai = solve.select(TraceTab.Ai)
        assertEquals(TraceTab.Ai, ai.tab)
        assertTrue(ai.showsTabBar)

        val returned = ai.select(TraceTab.Exam)
        assertEquals(TraceRoute.Solve("math"), returned.route)
        assertFalse(returned.showsTabBar)
    }

    @Test
    fun fiveTabsAlwaysIncludeAi() {
        assertEquals(
            listOf(TraceTab.Home, TraceTab.Exam, TraceTab.Ai, TraceTab.WrongNotes, TraceTab.My),
            TraceTab.entries,
        )
    }
}
