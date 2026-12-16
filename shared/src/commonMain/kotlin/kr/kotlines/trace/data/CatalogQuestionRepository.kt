package kr.kotlines.trace.data

import kr.kotlines.trace.domain.Question

/** 연습 목록은 공개 문항만. id 조회는 티어를 가리지 않는다. 화면은 아직 이 저장소를 부르지 않는다. */
interface CatalogQuestionRepository {
    suspend fun publicQuestions(subjectId: String, unitId: String?): List<Question>
    suspend fun findById(id: String): Question?
    suspend fun twinsOf(questionId: String): List<Question>
}
