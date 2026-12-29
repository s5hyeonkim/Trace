package kr.kotlines.trace.domain

data class CurriculumUnit(
    val id: String,
    val name: String,
)

/** 수능 과목. 대수, 미적분Ⅰ, 확률과 통계. */
data class Course(
    val id: String,
    val name: String,
    val units: List<CurriculumUnit>,
)

data class Subject(
    val id: String,
    val name: String,
    val courses: List<Course>,
) {
    val units: List<CurriculumUnit> get() = courses.flatMap { it.units }
    val isAvailable: Boolean get() = units.isNotEmpty()
}

object SubjectCatalog {
    const val MATH = "math"
    const val KOREAN = "korean"
    const val ENGLISH = "english"

    const val MATH_ALGEBRA = "math-algebra"
    const val MATH_CALCULUS_1 = "math-calculus-1"
    const val MATH_PROBABILITY_STATISTICS = "math-probability-statistics"

    const val MATH_ALGEBRA_EXP_LOG = "math-algebra-exp-log"
    const val MATH_ALGEBRA_TRIG = "math-algebra-trig"
    const val MATH_ALGEBRA_SEQUENCE = "math-algebra-sequence"
    const val MATH_CALCULUS_1_LIMIT = "math-calculus-1-limit"
    const val MATH_CALCULUS_1_DIFF = "math-calculus-1-diff"
    const val MATH_CALCULUS_1_INTEGRAL = "math-calculus-1-integral"
    const val MATH_PROBABILITY_COUNTING = "math-probability-counting"
    const val MATH_PROBABILITY_PROBABILITY = "math-probability-probability"
    const val MATH_PROBABILITY_STATS = "math-probability-stats"

    val math = Subject(
        id = MATH,
        name = "수학",
        courses = listOf(
            Course(
                id = MATH_ALGEBRA,
                name = "대수",
                units = listOf(
                    CurriculumUnit(MATH_ALGEBRA_EXP_LOG, "지수함수와 로그함수"),
                    CurriculumUnit(MATH_ALGEBRA_TRIG, "삼각함수"),
                    CurriculumUnit(MATH_ALGEBRA_SEQUENCE, "수열"),
                ),
            ),
            Course(
                id = MATH_CALCULUS_1,
                name = "미적분Ⅰ",
                units = listOf(
                    CurriculumUnit(MATH_CALCULUS_1_LIMIT, "함수의 극한과 연속"),
                    CurriculumUnit(MATH_CALCULUS_1_DIFF, "미분"),
                    CurriculumUnit(MATH_CALCULUS_1_INTEGRAL, "적분"),
                ),
            ),
            Course(
                id = MATH_PROBABILITY_STATISTICS,
                name = "확률과 통계",
                units = listOf(
                    CurriculumUnit(MATH_PROBABILITY_COUNTING, "경우의 수"),
                    CurriculumUnit(MATH_PROBABILITY_PROBABILITY, "확률"),
                    CurriculumUnit(MATH_PROBABILITY_STATS, "통계"),
                ),
            ),
        ),
    )
    val korean = Subject(id = KOREAN, name = "국어", courses = emptyList())
    val english = Subject(id = ENGLISH, name = "영어", courses = emptyList())

    val all: List<Subject> = listOf(korean, math, english)

    fun find(subjectId: String): Subject? = all.firstOrNull { it.id == subjectId }
}
