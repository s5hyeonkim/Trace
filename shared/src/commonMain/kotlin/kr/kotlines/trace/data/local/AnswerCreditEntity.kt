package kr.kotlines.trace.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import kr.kotlines.trace.domain.AnswerCreditBalance

/** 로컬 한 행의 키. 계정 이후에는 [AnswerCreditEntity.userId]로 옮긴다. */
const val LOCAL_CREDIT_ID = "local"

@Entity(tableName = "answer_credit_balance")
data class AnswerCreditEntity(
    @PrimaryKey val id: String,
    val userId: String?,
    val balance: Int,
)

internal fun AnswerCreditEntity.toDomain(): AnswerCreditBalance = AnswerCreditBalance(
    userId = userId,
    balance = balance.coerceAtLeast(0),
)

@Dao
interface AnswerCreditDao {
    @Query("SELECT * FROM answer_credit_balance WHERE id = :id")
    suspend fun find(id: String): AnswerCreditEntity?

    @Upsert
    suspend fun upsert(row: AnswerCreditEntity)
}
