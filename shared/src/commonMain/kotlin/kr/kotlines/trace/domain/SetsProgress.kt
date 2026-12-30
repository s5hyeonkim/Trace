package kr.kotlines.trace.domain

/** 시험지 탭 학년. 문항이 있는 학년만 [ready]다. */
enum class SetsGrade(val id: String, val label: String) {
    Middle3("middle3", "중3"),
    First("first", "고1"),
    Second("second", "고2"),
    Graduate("graduate", "고3·N수"),
}

data class SetsGradeOption(
    val grade: SetsGrade,
    val ready: Boolean,
)

data class SetsSubjectOption(
    val id: String,
    val name: String,
    val ready: Boolean,
)

data class SetsUnitProgress(
    val unitId: String,
    val unitName: String,
    val courseId: String,
    val courseName: String,
    val solved: Int,
    val total: Int,
)

data class SetsTypeProgress(
    val typeId: String?,
    val name: String,
    val unitId: String,
    val unitName: String,
    val solved: Int,
    val total: Int,
    val isWhole: Boolean,
)

data class SetsQuestionCell(
    val questionId: String,
    val number: Int,
    val status: StudentProblemStatus,
    val markedDifficult: Boolean,
    val kind: QuestionKind,
    val points: Int,
)

data class SetsQuestionList(
    val cells: List<SetsQuestionCell>,
    val solved: Int,
    val total: Int,
    val wrong: Int,
)

const val SETS_WHOLE_UNIT_NAME: String = "대단원 전체"
const val SETS_PRACTICE_COUNT: Int = 10

/** 수능 수학 문항이 있으면 고2와 고3·N수만 연다. 중3·고1은 아직 문항이 없다. */
fun setsGradeOptions(hasHighSchoolQuestions: Boolean): List<SetsGradeOption> =
    SetsGrade.entries.map { grade ->
        SetsGradeOption(
            grade = grade,
            ready = hasHighSchoolQuestions && (grade == SetsGrade.Second || grade == SetsGrade.Graduate),
        )
    }

fun isSolved(status: StudentProblemStatus): Boolean =
    status == StudentProblemStatus.CORRECT || status == StudentProblemStatus.WRONG

fun unitProgress(
    units: List<Pair<CurriculumUnit, Course>>,
    questions: List<Question>,
    states: Map<String, StudentProblemState>,
): List<SetsUnitProgress> =
    units.map { (unit, course) ->
        val ofUnit = questions.filter { it.unitId == unit.id }
        SetsUnitProgress(
            unitId = unit.id,
            unitName = unit.name,
            courseId = course.id,
            courseName = course.name,
            solved = ofUnit.count { isSolved(states.of(it.id).status) },
            total = ofUnit.size,
        )
    }

fun typeProgress(
    units: List<CurriculumUnit>,
    types: List<ProblemType>,
    questions: List<Question>,
    states: Map<String, StudentProblemState>,
): List<SetsTypeProgress> =
    units.flatMap { unit ->
        val unitTypes = types.filter { it.unitId == unit.id }
        if (unitTypes.isEmpty()) {
            val ofUnit = questions.filter { it.unitId == unit.id }
            listOf(
                SetsTypeProgress(
                    typeId = null,
                    name = SETS_WHOLE_UNIT_NAME,
                    unitId = unit.id,
                    unitName = unit.name,
                    solved = ofUnit.count { isSolved(states.of(it.id).status) },
                    total = ofUnit.size,
                    isWhole = true,
                ),
            )
        } else {
            unitTypes.map { type ->
                val ofType = questions.filter { it.problemTypeId == type.id }
                SetsTypeProgress(
                    typeId = type.id,
                    name = type.name,
                    unitId = unit.id,
                    unitName = unit.name,
                    solved = ofType.count { isSolved(states.of(it.id).status) },
                    total = ofType.size,
                    isWhole = false,
                )
            }
        }
    }

fun questionList(
    questions: List<Question>,
    states: Map<String, StudentProblemState>,
): SetsQuestionList {
    val cells = questions.sortedBy { it.number }.map { question ->
        val state = states.of(question.id)
        SetsQuestionCell(
            questionId = question.id,
            number = question.number,
            status = state.status,
            markedDifficult = state.markedDifficult,
            kind = question.kind,
            points = question.points,
        )
    }
    return SetsQuestionList(
        cells = cells,
        solved = cells.count { isSolved(it.status) },
        total = cells.size,
        wrong = cells.count { it.status == StudentProblemStatus.WRONG },
    )
}

/**
 * 고른 문항이 있으면 그 문항을 목록 순서대로 쓴다.
 * 없으면 안 푼 문항을 앞에서 [SETS_PRACTICE_COUNT]개, 다 풀었으면 틀린 문항.
 */
fun setsPracticeQuestionIds(
    pool: List<Question>,
    selectedQuestionIds: Set<String>,
    states: Map<String, StudentProblemState>,
): List<String> {
    val ordered = pool.sortedBy { it.number }
    if (selectedQuestionIds.isNotEmpty()) {
        return ordered.filter { it.id in selectedQuestionIds }.map { it.id }
    }
    val unsolved = ordered.filter { !isSolved(states.of(it.id).status) }.map { it.id }
    if (unsolved.isNotEmpty()) return unsolved.take(SETS_PRACTICE_COUNT)
    return ordered.filter { states.of(it.id).status == StudentProblemStatus.WRONG }.map { it.id }
}

private fun Map<String, StudentProblemState>.of(questionId: String): StudentProblemState =
    this[questionId] ?: StudentProblemState(StudentProblemStatus.NOT_ATTEMPTED, markedDifficult = false)
