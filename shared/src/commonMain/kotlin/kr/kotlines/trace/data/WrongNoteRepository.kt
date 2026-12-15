package kr.kotlines.trace.data

import kr.kotlines.trace.domain.WrongNote

/** 기기 로컬 오답 행. 반 id는 없다. 화면은 아직 이 저장소를 부르지 않는다. */
interface WrongNoteRepository {
    suspend fun localNotes(): List<WrongNote>
    suspend fun recordLocal(questionId: String, problemTypeId: String?, correct: Boolean, recordedAt: Long)
}
