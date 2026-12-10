package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.ExamSession
import kr.kotlines.trace.data.local.ExamRefStore
import kr.kotlines.trace.domain.ExamQuestionRef
import kr.kotlines.trace.domain.SubjectCatalog

/** 지금은 수학 참조만 돌려준다. */
class ListExamQuestions(
    private val exams: ExamRefStore,
) {
    suspend operator fun invoke(session: ExamSession): List<ExamQuestionRef> =
        exams.all()
            .filter {
                it.year == session.year &&
                    it.examType == session.examType &&
                    it.subjectId == SubjectCatalog.MATH
            }
            .sortedBy { it.number }
}
