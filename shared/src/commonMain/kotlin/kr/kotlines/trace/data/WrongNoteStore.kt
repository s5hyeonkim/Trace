package kr.kotlines.trace.data

import kr.kotlines.trace.domain.GradeResult

/** 화면이 아직 쓰는 메모리 저장. 재시작 후 유지는 [kr.kotlines.trace.data.local.LocalWrongNoteStore]. */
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
