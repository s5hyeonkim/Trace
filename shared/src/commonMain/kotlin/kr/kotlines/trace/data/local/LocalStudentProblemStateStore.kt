package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.StudentProblemStateRepository
import kr.kotlines.trace.domain.StudentProblemState
import kr.kotlines.trace.domain.StudentProblemStatus

class LocalStudentProblemStateStore(
    private val dao: StudentProblemStateDao,
) : StudentProblemStateRepository {
    override suspend fun read(questionId: String): StudentProblemState {
        val row = dao.find(questionId) ?: return StudentProblemState(
            status = StudentProblemStatus.NOT_ATTEMPTED,
            markedDifficult = false,
        )
        return StudentProblemState(
            status = StudentProblemStatus.valueOf(row.status),
            markedDifficult = row.markedDifficult,
        )
    }

    override suspend fun save(questionId: String, state: StudentProblemState, updatedAt: Long) {
        dao.upsert(state.toEntity(questionId, updatedAt))
    }

    override suspend fun setMarkedDifficult(questionId: String, markedDifficult: Boolean, updatedAt: Long) {
        save(questionId, read(questionId).copy(markedDifficult = markedDifficult), updatedAt)
    }

    override suspend fun attemptedQuestionIds(): Set<String> =
        dao.attemptedQuestionIds(StudentProblemStatus.NOT_ATTEMPTED.name).toSet()
}
