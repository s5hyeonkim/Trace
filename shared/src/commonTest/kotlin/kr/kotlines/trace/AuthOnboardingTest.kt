package kr.kotlines.trace

import kr.kotlines.trace.ui.AuthOnboarding
import kr.kotlines.trace.ui.AuthProvider
import kr.kotlines.trace.ui.AuthStep
import kr.kotlines.trace.ui.SchoolGrade
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class AuthOnboardingTest {
    @Test
    fun loginStaysClosedUntilAllThreeRequiredChecks() {
        val ageOnly = AuthOnboarding().setAgeConfirmed(true)
        assertFalse(ageOnly.canLogin)
        assertEquals(AuthStep.Login, ageOnly.chooseProvider(AuthProvider.Kakao).step)

        val noPrivacy = ageOnly.setTermsAccepted(true)
        assertFalse(noPrivacy.canLogin)
        assertEquals(AuthStep.Login, noPrivacy.chooseProvider(AuthProvider.Apple).step)

        val noTerms = ageOnly.setPrivacyAccepted(true)
        assertEquals(AuthStep.Login, noTerms.chooseProvider(AuthProvider.Google).step)

        val open = noPrivacy.setPrivacyAccepted(true)
        assertEquals(AuthStep.Grade, open.chooseProvider(AuthProvider.Google).step)
    }

    @Test
    fun loginRecordsTheProviderAndOptionalConsent() {
        val declined = AuthOnboarding()
            .allowLogin()
            .chooseProvider(AuthProvider.Kakao)
            .chooseGrade(SchoolGrade.First)
            .continueFromGrade()
            .finish()
        assertEquals(AuthStep.Done, declined.step)
        assertEquals(AuthProvider.Kakao, declined.provider)
        assertEquals(false, declined.overseasTransferConsent)
        assertEquals(SchoolGrade.First, declined.grade)

        val accepted = AuthOnboarding()
            .allowLogin()
            .setOverseasTransferConsent(true)
            .chooseProvider(AuthProvider.Apple)
        assertEquals(AuthStep.Grade, accepted.step)
        assertEquals(true, accepted.overseasTransferConsent)
        assertEquals(AuthProvider.Apple, accepted.provider)
    }

    @Test
    fun gradesUseTheFourLabelsAndParticles() {
        assertEquals(
            listOf("중3", "고1", "고2", "고3·N수"),
            SchoolGrade.entries.map { it.label },
        )
        assertEquals(
            listOf("중3으로", "고1로", "고2로", "고3·N수로"),
            SchoolGrade.entries.map { it.withParticle },
        )
        val ready = AuthOnboarding()
            .allowLogin()
            .chooseProvider(AuthProvider.Kakao)
            .chooseGrade(SchoolGrade.Middle3)
            .continueFromGrade()
        assertEquals(AuthStep.Ready, ready.step)
        assertEquals("중3으로", ready.grade?.withParticle)
    }

    @Test
    fun backReturnsToLoginThenGrade() {
        val ready = AuthOnboarding()
            .allowLogin()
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
        assertEquals(true, login.ageConfirmed)
        assertEquals(true, login.termsAccepted)
        assertEquals(true, login.privacyAccepted)
        assertEquals(true, login.overseasTransferConsent)
        assertEquals(login, login.back())
    }

    private fun AuthOnboarding.allowLogin(): AuthOnboarding =
        setAgeConfirmed(true).setTermsAccepted(true).setPrivacyAccepted(true)
}
