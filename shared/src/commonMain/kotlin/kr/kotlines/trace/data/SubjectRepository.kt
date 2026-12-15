package kr.kotlines.trace.data

import kr.kotlines.trace.domain.Subject

/** 과목·단원. 화면은 아직 이 저장소를 부르지 않는다. */
interface SubjectRepository {
    suspend fun all(): List<Subject>
}
