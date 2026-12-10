package kr.kotlines.trace.domain

/**
 * 학생 정답권 잔액. Phase A는 계정 없이 기기 한 행이다.
 * 리워드 성공 +1, 해설 개봉 −1. 0 미만은 없다.
 */
data class AnswerCreditBalance(
    val userId: String?,
    val balance: Int,
)
