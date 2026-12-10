package kr.kotlines.trace.data.local

import kr.kotlines.trace.domain.AnswerCreditBalance

interface AnswerCreditStore {
    suspend fun read(): AnswerCreditBalance
    suspend fun grant(): AnswerCreditBalance
    suspend fun spend(): AnswerCreditBalance?
}

class RoomAnswerCreditStore(
    private val dao: AnswerCreditDao,
) : AnswerCreditStore {
    override suspend fun read(): AnswerCreditBalance = current()

    override suspend fun grant(): AnswerCreditBalance {
        val next = current().balance + 1
        return save(next)
    }

    override suspend fun spend(): AnswerCreditBalance? {
        val balance = current().balance
        if (balance < 1) return null
        return save(balance - 1)
    }

    private suspend fun current(): AnswerCreditBalance =
        dao.find(LOCAL_CREDIT_ID)?.toDomain() ?: AnswerCreditBalance(userId = null, balance = 0)

    private suspend fun save(balance: Int): AnswerCreditBalance {
        val row = AnswerCreditEntity(id = LOCAL_CREDIT_ID, userId = null, balance = balance)
        dao.upsert(row)
        return row.toDomain()
    }
}
