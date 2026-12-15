package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.ExamReferenceRepository
import kr.kotlines.trace.data.local.WrongNoteRecordStore
import kr.kotlines.trace.domain.WrongNoteEntry

/** 행, 문항 식별, 정답 번호만 돌려준다. 해설은 넣지 않는다. */
class ListWrongNotes(
    private val notes: WrongNoteRecordStore,
    private val questions: CatalogQuestionRepository,
    private val exams: ExamReferenceRepository,
) {
    suspend operator fun invoke(): List<WrongNoteEntry> =
        notes.localNotes().map { note ->
            val question = questions.findById(note.questionId)
            if (question != null) {
                WrongNoteEntry(
                    note = note,
                    title = question.prompt,
                    answerNumber = question.answerIndex + 1,
                )
            } else {
                val exam = exams.findById(note.questionId)
                WrongNoteEntry(
                    note = note,
                    title = exam?.title ?: note.questionId,
                    answerNumber = exam?.answerNumber,
                )
            }
        }
}
