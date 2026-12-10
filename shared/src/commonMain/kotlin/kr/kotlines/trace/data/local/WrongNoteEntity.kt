package kr.kotlines.trace.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import kr.kotlines.trace.domain.WrongNote

@Entity(tableName = "wrong_note")
data class WrongNoteEntity(
    @PrimaryKey val id: String,
    val userId: String?,
    val questionId: String,
    val problemTypeId: String?,
    val recordedAt: Long,
)

internal fun WrongNoteEntity.toDomain(): WrongNote = WrongNote(
    id = id,
    userId = userId,
    questionId = questionId,
    problemTypeId = problemTypeId,
    recordedAt = recordedAt,
)

@Dao
interface WrongNoteDao {
    @Query("SELECT * FROM wrong_note WHERE userId IS NULL ORDER BY recordedAt DESC")
    suspend fun localNotes(): List<WrongNoteEntity>

    @Query("SELECT * FROM wrong_note WHERE userId IS NULL AND questionId = :questionId LIMIT 1")
    suspend fun findLocal(questionId: String): WrongNoteEntity?

    @Upsert
    suspend fun upsert(row: WrongNoteEntity)

    @Query("DELETE FROM wrong_note WHERE userId IS NULL AND questionId = :questionId")
    suspend fun deleteLocal(questionId: String)
}
