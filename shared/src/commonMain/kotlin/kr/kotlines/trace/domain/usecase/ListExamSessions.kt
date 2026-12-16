package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.ExamReferenceRepository
import kr.kotlines.trace.data.ExamSession

class ListExamSessions(
    private val exams: ExamReferenceRepository,
) {
    suspend operator fun invoke(): List<ExamSession> =
        exams.all()
            .map { ExamSession(it.year, it.examType) }
            .distinct()
            .sortedWith(compareByDescending<ExamSession> { it.year }.thenBy { it.examType.ordinal })
}
