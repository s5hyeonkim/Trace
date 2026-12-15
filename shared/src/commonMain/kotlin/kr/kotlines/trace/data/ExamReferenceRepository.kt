package kr.kotlines.trace.data

import kr.kotlines.trace.domain.ExamQuestionRef

/** 기출 메타. 화면은 아직 이 저장소를 부르지 않는다. */
interface ExamReferenceRepository {
    suspend fun all(): List<ExamQuestionRef>
    suspend fun findById(id: String): ExamQuestionRef?
}
