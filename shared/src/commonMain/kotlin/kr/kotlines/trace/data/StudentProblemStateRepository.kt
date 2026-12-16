package kr.kotlines.trace.data

import kr.kotlines.trace.domain.StudentProblemStatus

/** 기기 로컬의 학생 상태. 행이 없으면 안 풂이다. 화면은 아직 부르지 않는다. */
interface StudentProblemStateRepository {
    suspend fun read(questionId: String): StudentProblemStatus
    suspend fun save(questionId: String, status: StudentProblemStatus)
}
