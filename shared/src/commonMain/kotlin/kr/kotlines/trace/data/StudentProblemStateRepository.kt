package kr.kotlines.trace.data

import kr.kotlines.trace.domain.StudentProblemState

/** 기기 로컬의 학생 상태. 행이 없으면 안 풂이고 어려움이 아니다. 화면은 아직 부르지 않는다. */
interface StudentProblemStateRepository {
    suspend fun read(questionId: String): StudentProblemState
    suspend fun save(questionId: String, state: StudentProblemState, updatedAt: Long)
    suspend fun setMarkedDifficult(questionId: String, markedDifficult: Boolean, updatedAt: Long)

    /** 맞음·틀림이 있는 문항. 행이 없거나 안 풀었으면 빠진다. */
    suspend fun attemptedQuestionIds(): Set<String>

    /** 요청한 문항의 상태. 행이 없으면 안 풂이고 어려움이 아니다. */
    suspend fun states(questionIds: List<String>): Map<String, StudentProblemState>
}
