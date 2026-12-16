package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.StudentProblemStateRepository
import kr.kotlines.trace.domain.StudentProblemStatus

class RoomStudentProblemStateStore(
    private val dao: StudentProblemStateDao,
) : StudentProblemStateRepository {
    override suspend fun read(questionId: String): StudentProblemStatus {
        val row = dao.find(questionId) ?: return StudentProblemStatus.NOT_ATTEMPTED
        return StudentProblemStatus.valueOf(row.status)
    }

    override suspend fun save(questionId: String, status: StudentProblemStatus) {
        dao.upsert(status.toEntity(questionId))
    }
}
