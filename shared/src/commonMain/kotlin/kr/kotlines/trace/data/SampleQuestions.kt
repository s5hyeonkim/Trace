package kr.kotlines.trace.data

import kr.kotlines.trace.domain.BaseProblem
import kr.kotlines.trace.domain.ContentTier
import kr.kotlines.trace.domain.EssayCriterion
import kr.kotlines.trace.domain.EssayRubric
import kr.kotlines.trace.domain.ExplanationStep
import kr.kotlines.trace.domain.ProblemType
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.ShortAnswerMatch
import kr.kotlines.trace.domain.Subunit
import kr.kotlines.trace.domain.SubjectCatalog

/** 직접 작성한 예시. 기출·사설 문제 원문이 아니다. */
object SampleQuestions {
    val subunits: List<Subunit> = listOf(
        Subunit(id = "sub-al-log", unitId = SubjectCatalog.MATH_ALGEBRA, name = "로그"),
        Subunit(id = "sub-ca-deriv", unitId = SubjectCatalog.MATH_CALCULUS_1, name = "미분계수"),
    )

    val problemTypes: List<ProblemType> = listOf(
        ProblemType(
            id = "pt-al-log",
            subjectId = SubjectCatalog.MATH,
            name = "로그의 뜻과 성질",
            achievementStandard = "12대수01-04",
        ),
        ProblemType(
            id = "pt-ca-deriv-def",
            subjectId = SubjectCatalog.MATH,
            name = "미분계수",
            achievementStandard = "12미적Ⅰ-02-01",
        ),
    )

    val baseProblems: List<BaseProblem> = listOf(
        BaseProblem(
            id = "bp-log-value",
            problemTypeId = "pt-al-log",
            statement = "로그의 값을 거듭제곱으로 돌려 계산한다.",
        ),
        BaseProblem(
            id = "bp-log-reason",
            problemTypeId = "pt-al-log",
            statement = "로그 값이 되는 이유를 단계로 적는다.",
        ),
        BaseProblem(
            id = "bp-deriv-value",
            problemTypeId = "pt-ca-deriv-def",
            statement = "다항함수의 미분계수를 구한다.",
        ),
    )

    val all: List<Question> = listOf(
        Question(
            id = "sample-algebra-001",
            subjectId = SubjectCatalog.MATH,
            unitId = SubjectCatalog.MATH_ALGEBRA,
            subunitId = "sub-al-log",
            number = 1,
            problemTypeId = "pt-al-log",
            baseProblemId = "bp-log-value",
            kind = QuestionKind.MULTIPLE_CHOICE,
            points = 2,
            prompt = "log₂ 8 + 2³ 의 값은?",
            choices = listOf("9", "10", "11", "12", "13"),
            answerIndex = 2,
            intent = "로그 값을 지수로 되돌리고 거듭제곱과 더한다.",
            steps = listOf(
                ExplanationStep(1, "log₂ 8 = 3 이다."),
                ExplanationStep(2, "2³ = 8 이므로 3 + 8 = 11 이다."),
            ),
        ),
        Question(
            id = "sample-algebra-003",
            subjectId = SubjectCatalog.MATH,
            unitId = SubjectCatalog.MATH_ALGEBRA,
            subunitId = "sub-al-log",
            number = 3,
            problemTypeId = "pt-al-log",
            baseProblemId = "bp-log-value",
            kind = QuestionKind.MULTIPLE_CHOICE,
            points = 3,
            prompt = "log₂ 4 의 값은?",
            choices = listOf("1", "2", "3", "4", "5"),
            answerIndex = 1,
            intent = "같은 기반 문제에서 밑과 진수를 바꾼 쌍둥이다.",
            steps = listOf(ExplanationStep(1, "2² = 4 이므로 log₂ 4 = 2 이다.")),
        ),
        Question(
            id = "sample-algebra-essay",
            subjectId = SubjectCatalog.MATH,
            unitId = SubjectCatalog.MATH_ALGEBRA,
            subunitId = "sub-al-log",
            number = 5,
            problemTypeId = "pt-al-log",
            baseProblemId = "bp-log-reason",
            kind = QuestionKind.ESSAY,
            points = 8,
            prompt = "log₂ 8 = 3 인 이유를 적으시오.",
            essayRubric = EssayRubric(
                criteria = listOf(
                    EssayCriterion(1, "8을 2의 거듭제곱으로 나타낸다."),
                    EssayCriterion(2, "지수가 3임을 적는다."),
                ),
            ),
            intent = "로그의 정의를 단계로 쓰는지 본다.",
            steps = listOf(
                ExplanationStep(1, "8 = 2³ 이다."),
                ExplanationStep(2, "따라서 log₂ 8 = 3 이다."),
            ),
        ),
        Question(
            id = "sample-calculus1-001",
            subjectId = SubjectCatalog.MATH,
            unitId = SubjectCatalog.MATH_CALCULUS_1,
            subunitId = "sub-ca-deriv",
            number = 1,
            problemTypeId = "pt-ca-deriv-def",
            baseProblemId = "bp-deriv-value",
            kind = QuestionKind.MULTIPLE_CHOICE,
            points = 2,
            prompt = "함수 f(x) = x² + 2x 에 대하여 f'(1) 의 값은?",
            choices = listOf("1", "2", "3", "4", "5"),
            answerIndex = 3,
            intent = "다항함수를 미분한 뒤 값을 대입한다.",
            steps = listOf(
                ExplanationStep(1, "f'(x) = 2x + 2 이다."),
                ExplanationStep(2, "f'(1) = 4 이다."),
            ),
        ),
        Question(
            id = "sample-calculus1-003",
            subjectId = SubjectCatalog.MATH,
            unitId = SubjectCatalog.MATH_CALCULUS_1,
            subunitId = "sub-ca-deriv",
            number = 3,
            problemTypeId = "pt-ca-deriv-def",
            baseProblemId = "bp-deriv-value",
            kind = QuestionKind.SHORT_ANSWER,
            points = 4,
            prompt = "함수 f(x) = x² + 2x 에 대하여 f'(1) 의 값을 적으시오.",
            shortAnswer = "4",
            shortAnswerMatch = ShortAnswerMatch.VALUE,
            intent = "같은 기반 문제의 답을 객관식 없이 적는다.",
            steps = listOf(ExplanationStep(1, "f'(1) = 4 이다.")),
            contentTier = ContentTier.CONTENT_PUBLIC,
        ),
    )
}
