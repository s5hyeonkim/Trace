package kr.kotlines.trace.data.local

import kr.kotlines.trace.domain.WrongNote

interface WrongNoteRecordStore {
    suspend fun localNotes(): List<WrongNote>
    suspend fun recordLocal(questionId: String, problemTypeId: String?, correct: Boolean, recordedAt: Long)
}

class RoomWrongNoteStore(
    private val dao: WrongNoteDao,
) : WrongNoteRecordStore {
    override suspend fun localNotes(): List<WrongNote> = dao.localNotes().map { it.toDomain() }

    override suspend fun recordLocal(
        questionId: String,
        problemTypeId: String?,
        correct: Boolean,
        recordedAt: Long,
    ) {
        if (correct) {
            dao.deleteLocal(questionId)
            return
        }
        val existing = dao.findLocal(questionId)
        dao.upsert(
            WrongNoteEntity(
                id = existing?.id ?: "local:$questionId",
                userId = null,
                questionId = questionId,
                problemTypeId = problemTypeId,
                recordedAt = recordedAt,
            ),
        )
    }
}
