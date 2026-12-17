package kr.kotlines.trace.data

import kr.kotlines.trace.domain.StudentProblemState

/** 기기 로컬의 학생 상태. 행이 없으면 안 풂이고 어려움이 아니다. 화면은 아직 부르지 않는다. */
interface StudentProblemStateRepository {
    suspend fun read(questionId: String): StudentProblemState
    suspend fun save(questionId: String, state: StudentProblemState, updatedAt: Long)
    suspend fun setMarkedDifficult(questionId: String, markedDifficult: Boolean, updatedAt: Long)
}
