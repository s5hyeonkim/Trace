package kr.kotlines.trace.data

import kr.kotlines.trace.domain.ExamQuestionRef
import kr.kotlines.trace.domain.ExamType
import kr.kotlines.trace.domain.SubjectCatalog

/**
 * 구조 확인용 자리표시 항목. 정답과 공식 URL은 확인 전이라 입력하지 않았다.
 *
 * TODO: 평가원 공식 자료 URL 패턴을 확인한 뒤 officialUrl을 채운다(추측 금지).
 * TODO: 공식 정답표를 확인한 뒤 answerNumber를 채운다.
 */
object SampleExamRefs {
    val all: List<ExamQuestionRef> = listOf(
        ExamQuestionRef(
            year = 2026,
            examType = ExamType.SUNEUNG,
            subjectId = SubjectCatalog.MATH,
            number = 1,
            explanation = "(샘플) 자체 해설 미작성",
        ),
        ExamQuestionRef(
            year = 2026,
            examType = ExamType.SUNEUNG,
            subjectId = SubjectCatalog.MATH,
            number = 2,
            explanation = "(샘플) 자체 해설 미작성",
        ),
        ExamQuestionRef(
            year = 2026,
            examType = ExamType.JUNE_MOCK,
            subjectId = SubjectCatalog.MATH,
            number = 1,
            explanation = "(샘플) 자체 해설 미작성",
        ),
    )
}
