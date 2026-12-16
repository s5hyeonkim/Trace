package kr.kotlines.trace.domain

import kotlinx.serialization.Serializable

/** 문항이 어떻게 풀리는지. 배점의 2·3·4점과는 별개다. */
@Serializable
enum class QuestionKind {
    /** 5지선다. */
    MULTIPLE_CHOICE,

    /** 답만 입력. */
    SHORT_ANSWER,

    /** 풀이를 쓴다. 점수는 채점 기준표로 센다. */
    ESSAY,
}

/** 해설 화면에서 한 줄씩 재생하는 단계. 손글씨 획은 두지 않는다. */
@Serializable
data class ExplanationStep(
    val index: Int,
    val text: String,
)

/** 서술형 채점 기준 한 줄. 한 줄은 2점이다. */
@Serializable
data class EssayCriterion(
    val index: Int,
    val text: String,
    val points: Int = 2,
)

/**
 * 서술형 채점 기준표.
 * 정답 4점과 단계 2~4개(각 2점)를 더하면 8~12점이다.
 */
@Serializable
data class EssayRubric(
    val answerPoints: Int = 4,
    val criteria: List<EssayCriterion>,
) {
    val maxPoints: Int get() = answerPoints + criteria.sumOf { it.points }

    init {
        require(answerPoints == 4) { "essay answer is 4 points" }
        require(criteria.size in 2..4) { "essay rubric has 2 to 4 steps" }
        require(criteria.all { it.points == 2 }) { "each essay step is 2 points" }
        require(maxPoints in 8..12) { "essay total is 8 to 12" }
    }
}

@Serializable
data class EssayGrade(
    val questionId: String,
    val awardedPoints: Int,
    val maxPoints: Int,
    val answerAwarded: Boolean,
)

/** 소단원 격자에서 학생에게 보이는 풀이 상태. 어려움 표시는 여기 넣지 않는다. */
@Serializable
enum class StudentProblemStatus {
    NOT_ATTEMPTED,
    CORRECT,
    WRONG,
}

/** 풀이 상태와 어려움 표시. 행이 없으면 안 풂이고 어려움이 아니다. */
@Serializable
data class StudentProblemState(
    val status: StudentProblemStatus,
    val markedDifficult: Boolean,
)

@Serializable
data class Question(
    val id: String,
    val subjectId: String,
    val unitId: String,
    val subunitId: String,
    /** 소단원 안 배포 번호. 빈 번호는 건너뛴다. */
    val number: Int,
    val problemTypeId: String,
    val baseProblemId: String,
    val kind: QuestionKind,
    /**
     * 객관식·주관식은 2, 3, 4.
     * 서술형은 기준표 합계(8, 10, 12).
     */
    val points: Int,
    val prompt: String,
    val choices: List<String> = emptyList(),
    val answerIndex: Int? = null,
    val shortAnswer: String? = null,
    val essayRubric: EssayRubric? = null,
    /** 해설 화면에서만 보여 준다. */
    val intent: String,
    val steps: List<ExplanationStep>,
    val contentTier: ContentTier = ContentTier.CONTENT_PUBLIC,
    val source: String = "original",
) {
    /** 지금 객관식 화면이 읽는 줄 단위 해설. */
    val explanation: String get() = steps.sortedBy { it.index }.joinToString("\n") { it.text }

    init {
        require(number >= 1) { "number must be at least 1: $id" }
        require(intent.isNotBlank()) { "intent must not be blank: $id" }
        require(steps.isNotEmpty()) { "explanation steps must not be empty: $id" }
        when (kind) {
            QuestionKind.MULTIPLE_CHOICE -> {
                require(choices.size == 5) { "multiple choice has 5 choices: $id" }
                require(answerIndex in choices.indices) { "answerIndex out of range: $id" }
                require(points in CHOICE_POINTS) { "choice points are 2, 3, or 4: $id" }
                require(shortAnswer == null && essayRubric == null) { "choice has no short answer or rubric: $id" }
            }
            QuestionKind.SHORT_ANSWER -> {
                require(choices.isEmpty() && answerIndex == null) { "short answer has no choices: $id" }
                require(!shortAnswer.isNullOrBlank()) { "short answer must not be blank: $id" }
                require(points in CHOICE_POINTS) { "short answer points are 2, 3, or 4: $id" }
                require(essayRubric == null) { "short answer has no rubric: $id" }
            }
            QuestionKind.ESSAY -> {
                require(choices.isEmpty() && answerIndex == null && shortAnswer == null) {
                    "essay has no choices or short answer: $id"
                }
                val rubric = requireNotNull(essayRubric) { "essay needs a rubric: $id" }
                require(points == rubric.maxPoints) { "essay points follow the rubric: $id" }
            }
        }
    }

    fun grade(selectedIndex: Int): GradeResult {
        require(kind == QuestionKind.MULTIPLE_CHOICE) { "grade(index) is for multiple choice: $id" }
        val correct = answerIndex!!
        return GradeResult(
            questionId = id,
            selectedIndex = selectedIndex,
            correctIndex = correct,
            isCorrect = selectedIndex == correct,
        )
    }

    fun gradeShort(answer: String): GradeResult {
        require(kind == QuestionKind.SHORT_ANSWER) { "gradeShort is for short answer: $id" }
        val correct = shortAnswer!!
        val given = answer.filterNot { it.isWhitespace() }
        val expected = correct.filterNot { it.isWhitespace() }
        return GradeResult(
            questionId = id,
            selectedIndex = -1,
            correctIndex = -1,
            isCorrect = given == expected,
        )
    }

    fun gradeEssay(answerCorrect: Boolean, metCriteria: Set<Int>): EssayGrade {
        require(kind == QuestionKind.ESSAY) { "gradeEssay is for essay: $id" }
        val rubric = essayRubric!!
        val known = rubric.criteria.map { it.index }.toSet()
        require(metCriteria.all { it in known }) { "unknown essay criterion: $id" }
        val stepPoints = rubric.criteria.filter { it.index in metCriteria }.sumOf { it.points }
        val answerPoints = if (answerCorrect) rubric.answerPoints else 0
        return EssayGrade(
            questionId = id,
            awardedPoints = answerPoints + stepPoints,
            maxPoints = rubric.maxPoints,
            answerAwarded = answerCorrect,
        )
    }

    companion object {
        private val CHOICE_POINTS = setOf(2, 3, 4)
    }
}

@Serializable
data class ProblemType(
    val id: String,
    val subjectId: String,
    val name: String,
    val achievementStandard: String,
)

@Serializable
data class BaseProblem(
    val id: String,
    val problemTypeId: String,
    val statement: String,
)

@Serializable
data class Subunit(
    val id: String,
    val unitId: String,
    val name: String,
)

data class GradeResult(
    val questionId: String,
    val selectedIndex: Int,
    val correctIndex: Int,
    val isCorrect: Boolean,
)
