package kr.kotlines.trace

import kr.kotlines.trace.ui.AuthOnboarding
import kr.kotlines.trace.ui.AuthProvider
import kr.kotlines.trace.ui.AuthStep
import kr.kotlines.trace.ui.SchoolGrade
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AuthOnboardingTest {
    @Test
    fun loginRecordsTheProviderAndOptionalConsent() {
        val declined = AuthOnboarding()
            .chooseProvider(AuthProvider.Kakao)
            .chooseGrade(SchoolGrade.First)
            .continueFromGrade()
            .finish()
        assertEquals(AuthStep.Done, declined.step)
        assertEquals(AuthProvider.Kakao, declined.provider)
        assertEquals(false, declined.overseasTransferConsent)
        assertEquals(SchoolGrade.First, declined.grade)

        val accepted = AuthOnboarding()
            .setOverseasTransferConsent(true)
            .chooseProvider(AuthProvider.Google)
        assertEquals(AuthStep.Grade, accepted.step)
        assertEquals(true, accepted.overseasTransferConsent)
        assertEquals(AuthProvider.Google, accepted.provider)
    }

    @Test
    fun gradeIsRequiredBeforeReady() {
        val login = AuthOnboarding().chooseProvider(AuthProvider.Kakao)
        assertEquals(AuthStep.Grade, login.continueFromGrade().step)
        val ready = login.chooseGrade(SchoolGrade.Third).continueFromGrade()
        assertEquals(AuthStep.Ready, ready.step)
        assertEquals(SchoolGrade.Third, ready.grade)
    }

    @Test
    fun backReturnsToLoginThenGrade() {
        val ready = AuthOnboarding()
            .setOverseasTransferConsent(true)
            .chooseProvider(AuthProvider.Google)
            .chooseGrade(SchoolGrade.Second)
            .continueFromGrade()
        val grade = ready.back()
        assertEquals(AuthStep.Grade, grade.step)
        assertEquals(SchoolGrade.Second, grade.grade)
        val login = grade.back()
        assertEquals(AuthStep.Login, login.step)
        assertNull(login.provider)
        assertEquals(true, login.overseasTransferConsent)
        assertEquals(login, login.back())
    }
}
