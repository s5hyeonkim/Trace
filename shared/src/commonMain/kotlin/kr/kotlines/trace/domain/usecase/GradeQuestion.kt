package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.domain.GradeResult
import kr.kotlines.trace.domain.Question

/** 채점 결과만 돌려준다. 해설은 담지 않는다. */
class GradeQuestion {
    operator fun invoke(question: Question, selectedIndex: Int): GradeResult =
        question.grade(selectedIndex)
}
