package kr.kotlines.trace

import kr.kotlines.trace.domain.ExamSession
import kr.kotlines.trace.domain.KoreaTime
import kr.kotlines.trace.domain.LearningStats
import kr.kotlines.trace.domain.QuestionTypeRef
import kr.kotlines.trace.domain.SessionItem
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SessionStatus
import kr.kotlines.trace.domain.UnitGraded
import kr.kotlines.trace.ui.AuthOnboarding
import kr.kotlines.trace.ui.AuthProvider
import kr.kotlines.trace.ui.AuthStep
import kr.kotlines.trace.ui.SchoolGrade
import kr.kotlines.trace.ui.toAuthOnboarding
import kr.kotlines.trace.ui.toUserProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LearningStatsTest {
    private val now = KoreaTime.at(2026, 12, 17, 15)

    @Test
    fun dayChangesAtKstMidnightAndWeekStartsMonday() {
        assertEquals("2026-12-17", KoreaTime.day(now))
        assertEquals("2026-12-16", KoreaTime.day(KoreaTime.at(2026, 12, 17) - 1))
        assertEquals(KoreaTime.at(2026, 12, 14), KoreaTime.startOfWeek(now))
        assertEquals(KoreaTime.at(2026, 12, 14), KoreaTime.startOfWeek(KoreaTime.at(2026, 12, 14)))
        assertEquals(KoreaTime.at(2026, 12, 7), KoreaTime.startOfWeek(KoreaTime.at(2026, 12, 13, 23, 59, 59)))
        assertEquals("1969-12-31", KoreaTime.previousDay("1970-01-01"))
    }

    @Test
    fun countsSplitOnMondayMidnight() {
        val monday = KoreaTime.at(2026, 12, 14)
        val sunday = KoreaTime.at(2026, 12, 13, 23, 59, 59)
        val counts = LearningStats.counts(listOf(sunday, monday, now), now)
        assertEquals(3, counts.total)
        assertEquals(2, counts.thisWeek)
    }

    @Test
    fun fourWeekShareIgnoresTheDayBeforeTheWindow() {
        val inside = KoreaTime.startOfWeek(now) - 3 * 7 * KoreaTime.DAY_MILLIS
        val rows = listOf(
            UnitGraded("math-algebra", inside),
            UnitGraded("math-algebra", now),
            UnitGraded("math-algebra", now),
            UnitGraded("math-calculus-1", now),
            UnitGraded("math-algebra", inside - 1),
        )
        val shares = LearningStats.unitShares(rows, now)
        assertEquals(listOf("math-algebra", "math-calculus-1"), shares.map { it.unitId })
        assertEquals(listOf(3, 1), shares.map { it.count })
        assertEquals(0.75, shares[0].ratio)
        assertEquals(0.25, shares[1].ratio)
    }

    @Test
    fun streakHoldsThroughYesterdayWhenTodayIsEmpty() {
        val today = KoreaTime.at(2026, 12, 17, 9)
        val yesterday = KoreaTime.at(2026, 12, 16, 9)
        val dayBefore = KoreaTime.at(2026, 12, 15, 9)
        assertEquals(2, LearningStats.streak(listOf(dayBefore, yesterday), today))
        assertEquals(3, LearningStats.streak(listOf(dayBefore, yesterday, today), today))
        assertEquals(1, LearningStats.streak(listOf(today), today))
        assertEquals(0, LearningStats.streak(listOf(dayBefore), today))
    }

    @Test
    fun grassCoversEighteenMondayWeeks() {
        val counts = LearningStats.dailyCounts(listOf(now), now)
        assertEquals(KoreaTime.HOME_WEEKS * 7, counts.size)
        assertEquals(1, counts[17 * 7 + KoreaTime.mondayIndex(now)])
        assertEquals(0, counts.last())
    }

    @Test
    fun resumeUsesTheLatestPausedSessionAndSkipsAnsweredItems() {
        val older = session("old", KoreaTime.at(2026, 12, 16), SessionStatus.InProgress)
        val newer = session("new", KoreaTime.at(2026, 12, 17, 1), SessionStatus.InProgress)
        val submitted = session("done", KoreaTime.at(2026, 12, 17, 12), SessionStatus.Submitted)
        val items = mapOf(
            "old" to listOf(item("old#0", "old", "q-old", 0)),
            "new" to listOf(
                item("new#0", "new", "q0", 0),
                item("new#1", "new", "q1", 1),
            ),
            "done" to listOf(item("done#0", "done", "q-done", 0)),
        )
        val point = LearningStats.resume(listOf(older, submitted, newer), items, setOf("new#0"))
        assertEquals("new", point?.sessionId)
        assertEquals("q1", point?.nextQuestionId)
        assertNull(LearningStats.resume(listOf(submitted), items, emptySet()))
    }

    @Test
    fun todayProblemsStayStableForTheSameDayAndGrade() {
        val ids = listOf("a", "b", "c", "d", "e")
        val day = KoreaTime.epochDay(now)
        val start = day.mod(ids.size.toLong()).toInt()
        val expected = List(3) { ids[(start + it) % ids.size] }
        val first = LearningStats.todayPicks(ids, day, gradeOffset = 0, solvedQuestionIds = setOf(expected[0]))
        val again = LearningStats.todayPicks(ids, day, gradeOffset = 0, solvedQuestionIds = setOf(expected[0]))
        assertEquals(first, again)
        assertEquals(expected, first.map { it.questionId })
        assertTrue(first[0].solved)
        val shifted = (day + SchoolGrade.First.ordinal).mod(ids.size.toLong()).toInt()
        assertEquals(
            List(3) { ids[(shifted + it) % ids.size] },
            LearningStats.todayPicks(ids, day, SchoolGrade.First.ordinal, emptySet()).map { it.questionId },
        )
        assertEquals(emptyList(), LearningStats.todayPicks(emptyList(), day, 0, emptySet()))
    }

    @Test
    fun savedProfileSkipsLogin() {
        val finished = AuthOnboarding(
            step = AuthStep.Ready,
            ageConfirmed = true,
            termsAccepted = true,
            privacyAccepted = true,
            provider = AuthProvider.Apple,
            grade = SchoolGrade.Graduate,
        ).finish()
        val stored = finished.toUserProfile(now)
        assertNull(stored.overseasConsentAt)
        val restored = stored.toAuthOnboarding()
        assertEquals(AuthStep.Done, restored.step)
        assertEquals(AuthProvider.Apple, restored.provider)
        assertEquals(SchoolGrade.Graduate, restored.grade)

        val withOverseas = finished.copy(overseasTransferConsent = true).toUserProfile(now)
        assertEquals(now, withOverseas.overseasConsentAt)
        assertTrue(withOverseas.toAuthOnboarding().overseasTransferConsent)
    }

    @Test
    fun unsolvedCountSkipsAttemptedQuestionsAndKeepsZeroTypes() {
        val questions = listOf(
            QuestionTypeRef("a", "log"),
            QuestionTypeRef("b", "log"),
            QuestionTypeRef("c", "deriv"),
        )
        val counts = LearningStats.unsolvedByType(questions, setOf("a"), listOf("log", "deriv", "empty", "log"))
        assertEquals(listOf("log", "deriv", "empty"), counts.map { it.problemTypeId })
        assertEquals(listOf(1, 1, 0), counts.map { it.count })
    }

    private fun session(id: String, startedAt: Long, status: SessionStatus) = ExamSession(
        id = id,
        mode = SessionMode.Practice,
        configJson = "{}",
        status = status,
        startedAt = startedAt,
        submittedAt = null,
        score = null,
        maxScore = null,
    )

    private fun item(id: String, sessionId: String, questionId: String, orderNo: Int) = SessionItem(
        id = id,
        sessionId = sessionId,
        questionId = questionId,
        orderNo = orderNo,
    )
}
