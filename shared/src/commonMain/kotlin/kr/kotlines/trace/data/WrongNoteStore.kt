package kr.kotlines.trace.data

import kr.kotlines.trace.domain.GradeResult

/** TODO: 영구 저장(SQLDelight / DataStore 등) 구현으로 교체. */
interface WrongNoteStore {
    fun record(result: GradeResult)
    fun wrongQuestionIds(): List<String>
    fun clear(questionId: String)
}

class InMemoryWrongNoteStore : WrongNoteStore {
    private val ids = linkedSetOf<String>()

    override fun record(result: GradeResult) {
        if (result.isCorrect) ids.remove(result.questionId) else ids.add(result.questionId)
    }

    override fun wrongQuestionIds(): List<String> = ids.toList()

    override fun clear(questionId: String) {
        ids.remove(questionId)
    }
}
