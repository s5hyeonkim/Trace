package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.domain.ExamGradeOutcome
import kr.kotlines.trace.domain.ExamQuestionRef

/** 기출 참조의 채점만 호출한다. 정답이 없으면 채점하지 않는다. */
class GradeExamRef {
    operator fun invoke(ref: ExamQuestionRef, selectedNumber: Int): ExamGradeOutcome =
        ref.grade(selectedNumber)
}
