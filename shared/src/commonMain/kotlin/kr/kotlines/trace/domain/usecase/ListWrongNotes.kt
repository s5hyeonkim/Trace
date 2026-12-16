package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.WrongNoteRepository
import kr.kotlines.trace.domain.WrongNoteEntry

/** 행, 문항 식별, 정답 번호만 돌려준다. 해설은 넣지 않는다. */
class ListWrongNotes(
    private val notes: WrongNoteRepository,
    private val questions: CatalogQuestionRepository,
) {
    suspend operator fun invoke(): List<WrongNoteEntry> =
        notes.localNotes().map { note ->
            val question = questions.findById(note.questionId)
            WrongNoteEntry(
                note = note,
                title = question?.prompt ?: note.questionId,
                answerNumber = question?.let { it.answerIndex + 1 },
            )
        }
}
