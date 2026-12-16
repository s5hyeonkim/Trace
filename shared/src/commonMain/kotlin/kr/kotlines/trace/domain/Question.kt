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

/** 주관식 답을 어떻게 비교할지. 기본은 값 비교다. */
@Serializable
enum class ShortAnswerMatch {
    /** 정수·분수·소수를 같은 수로 본다. 1/2, 0.5, 2/4. */
    VALUE,

    /** 공백을 지운 글자가 같아야 한다. 기약분수, 유리화. */
    FORM,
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
    /** 주관식 비교. 값 비교가 기본이고, 꼴을 요구하면 형태 비교다. */
    val shortAnswerMatch: ShortAnswerMatch = ShortAnswerMatch.VALUE,
    /** 같은 답의 다른 표기. √, π의 값 비교는 이 목록으로 받는다. */
    val acceptedAnswers: List<String> = emptyList(),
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
                require(shortAnswerMatch == ShortAnswerMatch.VALUE && acceptedAnswers.isEmpty()) {
                    "choice has no short-answer match: $id"
                }
            }
            QuestionKind.SHORT_ANSWER -> {
                require(choices.isEmpty() && answerIndex == null) { "short answer has no choices: $id" }
                require(!shortAnswer.isNullOrBlank()) { "short answer must not be blank: $id" }
                require(points in CHOICE_POINTS) { "short answer points are 2, 3, or 4: $id" }
                require(essayRubric == null) { "short answer has no rubric: $id" }
                require(acceptedAnswers.all { it.isNotBlank() }) { "accepted answer must not be blank: $id" }
            }
            QuestionKind.ESSAY -> {
                require(choices.isEmpty() && answerIndex == null && shortAnswer == null) {
                    "essay has no choices or short answer: $id"
                }
                require(shortAnswerMatch == ShortAnswerMatch.VALUE && acceptedAnswers.isEmpty()) {
                    "essay has no short-answer match: $id"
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
        val targets = listOf(shortAnswer!!) + acceptedAnswers
        val given = answer.withoutSpaces()
        val correct = when (shortAnswerMatch) {
            ShortAnswerMatch.FORM -> targets.any { it.withoutSpaces() == given }
            ShortAnswerMatch.VALUE -> matchesShortValue(given, targets)
        }
        return GradeResult(
            questionId = id,
            selectedIndex = -1,
            correctIndex = -1,
            isCorrect = correct,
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

private fun String.withoutSpaces(): String = filterNot { it.isWhitespace() }

/** 정수·소수·분수만 수로 본다. √, π는 글자 비교로 남긴다. */
private fun matchesShortValue(given: String, targets: List<String>): Boolean {
    val givenNumber = parseRational(given)
    if (givenNumber != null && targets.any { parseRational(it) == givenNumber }) return true
    return targets.any { it.withoutSpaces() == given }
}

private data class Rational(val numerator: Long, val denominator: Long)

private fun parseRational(raw: String): Rational? {
    val text = raw.withoutSpaces()
    if (text.isEmpty()) return null
    val slash = text.indexOf('/')
    if (slash >= 0) {
        if (text.indexOf('/', slash + 1) >= 0) return null
        val numerator = text.substring(0, slash).toLongOrNull() ?: return null
        val denominator = text.substring(slash + 1).toLongOrNull() ?: return null
        return reduce(numerator, denominator)
    }
    if (text.count { it == '.' } > 1) return null
    if ('.' !in text) return reduce(text.toLongOrNull() ?: return null, 1)
    val negative = text.startsWith('-')
    val body = text.removePrefix("-").removePrefix("+")
    val parts = body.split('.')
    if (parts.size != 2) return null
    if (parts.any { part -> part.any { !it.isDigit() } }) return null
    if (parts[0].isEmpty() && parts[1].isEmpty()) return null
    val whole = parts[0].ifEmpty { "0" }.toLongOrNull() ?: return null
    val fraction = parts[1]
    var denominator = 1L
    repeat(fraction.length) {
        if (denominator > Long.MAX_VALUE / 10) return null
        denominator *= 10
    }
    val fractionValue = fraction.ifEmpty { "0" }.toLongOrNull() ?: return null
    if (whole > Long.MAX_VALUE / denominator) return null
    val magnitude = whole * denominator + fractionValue
    if (magnitude < 0) return null
    return reduce(if (negative) -magnitude else magnitude, denominator)
}

private fun reduce(numerator: Long, denominator: Long): Rational? {
    if (denominator == 0L) return null
    val numeratorAbs = absLong(numerator) ?: return null
    val denominatorAbs = absLong(denominator) ?: return null
    val divisor = gcd(numeratorAbs, denominatorAbs)
    val negative = (numerator < 0) xor (denominator < 0)
    val reduced = numeratorAbs / divisor
    return Rational(if (negative) -reduced else reduced, denominatorAbs / divisor)
}

private fun gcd(a: Long, b: Long): Long {
    var x = a
    var y = b
    while (y != 0L) {
        val remainder = x % y
        x = y
        y = remainder
    }
    return x
}

private fun absLong(value: Long): Long? = when {
    value == Long.MIN_VALUE -> null
    value < 0 -> -value
    else -> value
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
