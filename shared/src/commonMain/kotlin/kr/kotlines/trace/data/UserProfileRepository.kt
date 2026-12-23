package kr.kotlines.trace.data

import kr.kotlines.trace.domain.UserProfile

/** 첫 설정 한 줄. 행이 있으면 앱은 로그인을 건너뛴다. */
interface UserProfileRepository {
    suspend fun current(): UserProfile?
    suspend fun save(profile: UserProfile)

    /** 프로필 행이 없으면 만들지 않는다. */
    suspend fun setNickname(nickname: String?)
}
