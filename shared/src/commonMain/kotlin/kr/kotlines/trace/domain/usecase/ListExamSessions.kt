package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.ExamSession
import kr.kotlines.trace.data.local.ExamRefStore

class ListExamSessions(
    private val exams: ExamRefStore,
) {
    suspend operator fun invoke(): List<ExamSession> =
        exams.all()
            .map { ExamSession(it.year, it.examType) }
            .distinct()
            .sortedWith(compareByDescending<ExamSession> { it.year }.thenBy { it.examType.ordinal })
}
