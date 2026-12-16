package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.StudentProblemStateRepository
import kr.kotlines.trace.domain.StudentProblemState

class ReadStudentProblemStatus(
    private val states: StudentProblemStateRepository,
) {
    suspend operator fun invoke(questionId: String): StudentProblemState = states.read(questionId)
}

class SaveStudentProblemStatus(
    private val states: StudentProblemStateRepository,
) {
    suspend operator fun invoke(questionId: String, state: StudentProblemState) {
        states.save(questionId, state)
    }
}

class SetMarkedDifficult(
    private val states: StudentProblemStateRepository,
) {
    suspend operator fun invoke(questionId: String, markedDifficult: Boolean) {
        states.setMarkedDifficult(questionId, markedDifficult)
    }
}
