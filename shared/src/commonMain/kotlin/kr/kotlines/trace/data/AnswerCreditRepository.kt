package kr.kotlines.trace.data

import kr.kotlines.trace.domain.AnswerCreditBalance

/** 기기 한 행의 정답권. 화면은 아직 이 저장소를 부르지 않는다. */
interface AnswerCreditRepository {
    suspend fun read(): AnswerCreditBalance
    suspend fun grant(): AnswerCreditBalance
    suspend fun spend(): AnswerCreditBalance?
}
