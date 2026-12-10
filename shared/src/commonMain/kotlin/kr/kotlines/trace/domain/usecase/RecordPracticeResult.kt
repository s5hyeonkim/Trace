package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.local.WrongNoteRecordStore
import kr.kotlines.trace.domain.GradeResult

internal expect fun epochMillis(): Long

/** 채점 직후 오답 행을 만들거나 지운다. 반 id는 받지 않는다. */
class RecordPracticeResult(
    private val notes: WrongNoteRecordStore,
    private val now: () -> Long = { epochMillis() },
) {
    suspend operator fun invoke(result: GradeResult, problemTypeId: String? = null) {
        notes.recordLocal(
            questionId = result.questionId,
            problemTypeId = problemTypeId,
            correct = result.isCorrect,
            recordedAt = now(),
        )
    }
}
