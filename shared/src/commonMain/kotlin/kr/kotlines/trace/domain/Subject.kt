package kr.kotlines.trace.domain

data class CurriculumUnit(
    val id: String,
    val name: String,
)

data class Subject(
    val id: String,
    val name: String,
    val units: List<CurriculumUnit>,
) {
    val isAvailable: Boolean get() = units.isNotEmpty()
}

object SubjectCatalog {
    const val MATH = "math"
    const val KOREAN = "korean"
    const val ENGLISH = "english"

    const val MATH_ALGEBRA = "math-algebra"
    const val MATH_CALCULUS_1 = "math-calculus-1"

    val math = Subject(
        id = MATH,
        name = "수학",
        units = listOf(
            CurriculumUnit(MATH_ALGEBRA, "대수"),
            CurriculumUnit(MATH_CALCULUS_1, "미적분Ⅰ"),
        ),
    )
    val korean = Subject(id = KOREAN, name = "국어", units = emptyList())
    val english = Subject(id = ENGLISH, name = "영어", units = emptyList())

    val all: List<Subject> = listOf(korean, math, english)

    fun find(subjectId: String): Subject? = all.firstOrNull { it.id == subjectId }
}
