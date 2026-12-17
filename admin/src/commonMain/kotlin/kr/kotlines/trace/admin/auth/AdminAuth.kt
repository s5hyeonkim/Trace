package kr.kotlines.trace.admin.auth

/**
 * 관리자 진입 검증 (architecture.md §8).
 * role=admin 은 DB에서만 부여되고, 진입 시 OTP를 서버가 검증한다. `/admin/` 아래 경로는 서버에서도 403 ADMIN_ONLY 로 막는다.
 */
interface AdminAuth {
    suspend fun verifyOtp(code: String): AdminAuthResult
}

sealed interface AdminAuthResult {
    data object Granted : AdminAuthResult
    data class Denied(val reason: String) : AdminAuthResult
}

/** 서버 연동 전 기본값: 항상 거부. 로컬 개발 때는 [AdminApp]에 별도 구현을 주입한다. */
object NotConnectedAdminAuth : AdminAuth {
    override suspend fun verifyOtp(code: String): AdminAuthResult =
        AdminAuthResult.Denied("서버 연동 전입니다 (AdminAuth 미구현)")
}
