package kr.kotlines.trace.data

import kr.kotlines.trace.domain.Difficulty
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.SubjectCatalog

/** 직접 작성한 예시 문항. 기출·사설 문제 원문이 아니다. */
object SampleQuestions {
    val all: List<Question> = listOf(
        Question(
            id = "sample-algebra-001",
            subjectId = SubjectCatalog.MATH,
            unitId = SubjectCatalog.MATH_ALGEBRA,
            achievementStandard = "지수와 로그의 뜻을 알고 값을 계산한다. (TODO: 교육과정 성취기준 코드 확인)",
            prompt = "log₂ 8 + 2³ 의 값은?",
            choices = listOf("9", "10", "11", "12", "13"),
            answerIndex = 2,
            explanation = "log₂ 8 = 3, 2³ = 8 이므로 3 + 8 = 11 이다.",
            difficulty = Difficulty.EASY,
        ),
        Question(
            id = "sample-calculus1-001",
            subjectId = SubjectCatalog.MATH,
            unitId = SubjectCatalog.MATH_CALCULUS_1,
            achievementStandard = "다항함수의 미분계수를 구한다. (TODO: 교육과정 성취기준 코드 확인)",
            prompt = "함수 f(x) = x² + 2x 에 대하여 f'(1) 의 값은?",
            choices = listOf("1", "2", "3", "4", "5"),
            answerIndex = 3,
            explanation = "f'(x) = 2x + 2 이므로 f'(1) = 4 이다.",
            difficulty = Difficulty.EASY,
        ),
    )
}
