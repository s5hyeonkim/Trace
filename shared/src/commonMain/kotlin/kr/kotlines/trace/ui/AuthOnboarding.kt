package kr.kotlines.trace.ui

/** 화면에서 고른 로그인 방법. 실제 로그인은 T-AUTH-01. */
enum class AuthProvider(val label: String) {
    Kakao("카카오"),
    Google("Google"),
}

/** 첫 설정의 고등학교 학년. */
enum class SchoolGrade(val label: String) {
    First("고1"),
    Second("고2"),
    Third("고3"),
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
 * 국외 이전 동의는 선택이라 체크하지 않아도 다음으로 간다.
 */
data class AuthOnboarding(
    val step: AuthStep = AuthStep.Login,
    val overseasTransferConsent: Boolean = false,
    val provider: AuthProvider? = null,
    val grade: SchoolGrade? = null,
) {
    fun setOverseasTransferConsent(consent: Boolean): AuthOnboarding =
        if (step == AuthStep.Login) copy(overseasTransferConsent = consent) else this

    fun chooseProvider(provider: AuthProvider): AuthOnboarding =
        if (step == AuthStep.Login) copy(step = AuthStep.Grade, provider = provider) else this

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
