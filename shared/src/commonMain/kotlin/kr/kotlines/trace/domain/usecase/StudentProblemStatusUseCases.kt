package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.StudentProblemStateRepository
import kr.kotlines.trace.domain.StudentProblemStatus

class ReadStudentProblemStatus(
    private val states: StudentProblemStateRepository,
) {
    suspend operator fun invoke(questionId: String): StudentProblemStatus = states.read(questionId)
}

class SaveStudentProblemStatus(
    private val states: StudentProblemStateRepository,
) {
    suspend operator fun invoke(questionId: String, status: StudentProblemStatus) {
        states.save(questionId, status)
    }
}
