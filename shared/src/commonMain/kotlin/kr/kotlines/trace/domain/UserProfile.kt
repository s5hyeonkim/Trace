package kr.kotlines.trace.domain

/** 기기 한 줄. 로그인 토큰은 두지 않는다. */
data class UserProfile(
    val provider: String,
    val grade: String,
    val ageConfirmedAt: Long,
    val termsAgreedAt: Long,
    val privacyAgreedAt: Long,
    val overseasConsentAt: Long?,
    val onboardedAt: Long,
    val nickname: String? = null,
)
