package kr.kotlines.trace.ui

/** 화면에서 고른 로그인 방법. 버튼 순서는 카카오, Google, Apple. 실제 로그인은 T-AUTH-01. */
enum class AuthProvider(val label: String) {
    Kakao("카카오"),
    Google("Google"),
    Apple("Apple"),
}

/** 첫 설정의 학년. 조사는 마지막 말의 받침에 맞춘다. */
enum class SchoolGrade(val label: String, val withParticle: String) {
    Middle3("중3", "중3으로"),
    First("고1", "고1로"),
    Second("고2", "고2로"),
    Graduate("고3·N수", "고3·N수로"),
}

/** 로그인 다음 첫 설정. 교사 시작과 클래스 코드는 여기 없다. */
enum class AuthStep {
    Login,
    Grade,
    Ready,
    Done,
}

/**
 * F-AUTH-01·02·04, F-ONB-01·03.
 * 만 14세, 이용약관, 개인정보 처리방침 동의를 모두 해야 로그인으로 간다.
 * 국외 이전 동의는 선택이라 체크하지 않아도 다음으로 간다.
 */
data class AuthOnboarding(
    val step: AuthStep = AuthStep.Login,
    val ageConfirmed: Boolean = false,
    val termsAccepted: Boolean = false,
    val privacyAccepted: Boolean = false,
    val overseasTransferConsent: Boolean = false,
    val provider: AuthProvider? = null,
    val grade: SchoolGrade? = null,
) {
    val canLogin: Boolean get() = ageConfirmed && termsAccepted && privacyAccepted

    fun setAgeConfirmed(confirmed: Boolean): AuthOnboarding =
        if (step == AuthStep.Login) copy(ageConfirmed = confirmed) else this

    fun setTermsAccepted(accepted: Boolean): AuthOnboarding =
        if (step == AuthStep.Login) copy(termsAccepted = accepted) else this

    fun setPrivacyAccepted(accepted: Boolean): AuthOnboarding =
        if (step == AuthStep.Login) copy(privacyAccepted = accepted) else this

    fun setOverseasTransferConsent(consent: Boolean): AuthOnboarding =
        if (step == AuthStep.Login) copy(overseasTransferConsent = consent) else this

    fun chooseProvider(provider: AuthProvider): AuthOnboarding =
        if (step == AuthStep.Login && canLogin) copy(step = AuthStep.Grade, provider = provider) else this

    fun chooseGrade(grade: SchoolGrade): AuthOnboarding =
        if (step == AuthStep.Grade) copy(grade = grade) else this

    fun continueFromGrade(): AuthOnboarding =
        if (step == AuthStep.Grade && grade != null) copy(step = AuthStep.Ready) else this

    fun finish(): AuthOnboarding =
        if (step == AuthStep.Ready && provider != null && grade != null) copy(step = AuthStep.Done) else this

    fun back(): AuthOnboarding = when (step) {
        AuthStep.Grade -> copy(step = AuthStep.Login, provider = null)
        AuthStep.Ready -> copy(step = AuthStep.Grade)
        AuthStep.Login, AuthStep.Done -> this
    }
}
