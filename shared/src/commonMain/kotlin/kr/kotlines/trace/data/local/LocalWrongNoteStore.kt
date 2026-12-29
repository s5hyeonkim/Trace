package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.WrongNoteRepository
import kr.kotlines.trace.domain.WrongNote

class LocalWrongNoteStore(
    private val dao: WrongNoteDao,
) : WrongNoteRepository {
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
