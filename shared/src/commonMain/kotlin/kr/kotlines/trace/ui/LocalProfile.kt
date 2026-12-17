package kr.kotlines.trace.ui

import kr.kotlines.trace.domain.UserProfile

fun UserProfile.toAuthOnboarding(): AuthOnboarding = AuthOnboarding(
    step = AuthStep.Done,
    ageConfirmed = true,
    termsAccepted = true,
    privacyAccepted = true,
    overseasTransferConsent = overseasConsentAt != null,
    provider = AuthProvider.valueOf(provider),
    grade = SchoolGrade.valueOf(grade),
)

fun AuthOnboarding.toUserProfile(now: Long): UserProfile = UserProfile(
    provider = checkNotNull(provider).name,
    grade = checkNotNull(grade).name,
    ageConfirmedAt = now,
    termsAgreedAt = now,
    privacyAgreedAt = now,
    overseasConsentAt = if (overseasTransferConsent) now else null,
    onboardedAt = now,
)
