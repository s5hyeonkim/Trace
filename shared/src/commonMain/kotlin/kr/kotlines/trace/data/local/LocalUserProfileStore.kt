package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.UserProfileRepository
import kr.kotlines.trace.domain.UserProfile

class LocalUserProfileStore(
    private val dao: UserProfileDao,
) : UserProfileRepository {
    override suspend fun current(): UserProfile? = dao.find(LOCAL_PROFILE_ID)?.toDomain()

    override suspend fun save(profile: UserProfile) {
        dao.upsert(
            UserProfileEntity(
                id = LOCAL_PROFILE_ID,
                provider = profile.provider,
                grade = profile.grade,
                ageConfirmedAt = profile.ageConfirmedAt,
                termsAgreedAt = profile.termsAgreedAt,
                privacyAgreedAt = profile.privacyAgreedAt,
                overseasConsentAt = profile.overseasConsentAt,
                onboardedAt = profile.onboardedAt,
                nickname = profile.nickname,
            ),
        )
    }

    override suspend fun setNickname(nickname: String?) {
        val profile = current() ?: return
        save(profile.copy(nickname = nickname))
    }
}

private fun UserProfileEntity.toDomain(): UserProfile = UserProfile(
    provider = provider,
    grade = grade,
    ageConfirmedAt = ageConfirmedAt,
    termsAgreedAt = termsAgreedAt,
    privacyAgreedAt = privacyAgreedAt,
    overseasConsentAt = overseasConsentAt,
    onboardedAt = onboardedAt,
    nickname = nickname,
)
