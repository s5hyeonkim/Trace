package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.AnswerCreditRepository
import kr.kotlines.trace.domain.AnswerCreditBalance

class ReadAnswerCredit(
    private val credits: AnswerCreditRepository,
) {
    suspend operator fun invoke(): AnswerCreditBalance = credits.read()
}

/** 리워드를 끝까지 본 뒤 +1. */
class GrantAnswerCredit(
    private val credits: AnswerCreditRepository,
) {
    suspend operator fun invoke(): AnswerCreditBalance = credits.grant()
}

/** 해설을 열 때 잔액이 1 이상이면 −1. 0이면 잔액을 바꾸지 않는다. */
class SpendAnswerCredit(
    private val credits: AnswerCreditRepository,
) {
    suspend operator fun invoke(): AnswerCreditBalance? = credits.spend()
}
