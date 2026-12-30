package kr.kotlines.trace.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** 객관식·주관식 배점. 서술형 8·10·12점은 이 고르기에 넣지 않는다. */
val GENERATE_POINTS: List<Int> = listOf(2, 3, 4)

const val GENERATE_SHORTAGE: String = "고른 조건에 맞는 안 푼 문항이 없습니다."

/** 종류마다 고를 수 있는 문항 수. */
const val GENERATE_KIND_MIN: Int = 0
const val GENERATE_KIND_MAX: Int = 30

/** 예상 시간(분). 객관식 2, 주관식 3, 서술형 6. */
const val GENERATE_MINUTES_MULTIPLE_CHOICE: Int = 2
const val GENERATE_MINUTES_SHORT_ANSWER: Int = 3
const val GENERATE_MINUTES_ESSAY: Int = 6

@Serializable
data class GenerateKindCounts(
    val multipleChoice: Int = 0,
    val shortAnswer: Int = 0,
    val essay: Int = 0,
) {
    val total: Int get() = multipleChoice + shortAnswer + essay

    fun clamped(): GenerateKindCounts = GenerateKindCounts(
        multipleChoice = clampGenerateKindCount(multipleChoice),
        shortAnswer = clampGenerateKindCount(shortAnswer),
        essay = clampGenerateKindCount(essay),
    )

    fun of(kind: QuestionKind): Int = when (kind) {
        QuestionKind.MULTIPLE_CHOICE -> multipleChoice
        QuestionKind.SHORT_ANSWER -> shortAnswer
        QuestionKind.ESSAY -> essay
    }
}

/**
 * 문제 범위.
 * [UnsolvedOnly]가 기본이다. [IncludeSolved]는 푼 문항도 앞에서부터 넣는다.
 * [FillWithSolved]는 안 푼 문항을 먼저 넣고, 모자라면 푼 문항으로 채운다.
 */
@Serializable
enum class GenerateSolvedPolicy {
    UnsolvedOnly,
    IncludeSolved,
    FillWithSolved,
}

@Serializable
data class GenerateSessionConfig(
    val unitIds: List<String>,
    val problemTypeIds: List<String>,
    val points: List<Int>,
    val unsolvedOnly: Boolean = true,
    val kindCounts: GenerateKindCounts? = null,
    val solvedPolicy: GenerateSolvedPolicy = GenerateSolvedPolicy.UnsolvedOnly,
    val fillWithSolved: Boolean = false,
) {
    fun toJson(): String = generateJson.encodeToString(this)

    companion object {
        fun fromJson(raw: String): GenerateSessionConfig = generateJson.decodeFromString(serializer(), raw)
    }
}

private val generateJson = Json { ignoreUnknownKeys = true }

data class TypeGenerateCount(
    val problemTypeId: String,
    val total: Int,
    val unsolved: Int,
)

data class UnitGenerateCount(
    val unitId: String,
    val total: Int,
    val unsolved: Int,
)

data class KindGenerateCount(
    val kind: QuestionKind,
    val total: Int,
    val unsolved: Int,
)

data class GenerateSummary(
    val multipleChoice: Int,
    val shortAnswer: Int,
    val essay: Int,
    val total: Int,
    val estimatedMinutes: Int,
)

fun clampGenerateKindCount(count: Int): Int = count.coerceIn(GENERATE_KIND_MIN, GENERATE_KIND_MAX)

fun generateSummary(counts: GenerateKindCounts): GenerateSummary {
    val clamped = counts.clamped()
    return GenerateSummary(
        multipleChoice = clamped.multipleChoice,
        shortAnswer = clamped.shortAnswer,
        essay = clamped.essay,
        total = clamped.total,
        estimatedMinutes = clamped.multipleChoice * GENERATE_MINUTES_MULTIPLE_CHOICE +
            clamped.shortAnswer * GENERATE_MINUTES_SHORT_ANSWER +
            clamped.essay * GENERATE_MINUTES_ESSAY,
    )
}

fun generateSolvedPolicy(unsolvedOnly: Boolean, fillWithSolved: Boolean): GenerateSolvedPolicy = when {
    !unsolvedOnly -> GenerateSolvedPolicy.IncludeSolved
    fillWithSolved -> GenerateSolvedPolicy.FillWithSolved
    else -> GenerateSolvedPolicy.UnsolvedOnly
}

/** 고른 대단원의 유형마다 공개 문항 수와 안 푼 수. 배점 필터는 뽑을 때만 쓴다. */
fun typeGenerateCounts(
    types: List<ProblemType>,
    questions: List<Question>,
    attemptedQuestionIds: Set<String>,
    unitIds: Set<String>,
): List<TypeGenerateCount> {
    val visible = types.filter { it.unitId in unitIds }
    return visible.map { type ->
        val ofType = questions.filter { it.problemTypeId == type.id }
        TypeGenerateCount(
            problemTypeId = type.id,
            total = ofType.size,
            unsolved = ofType.count { it.id !in attemptedQuestionIds },
        )
    }
}

/** 대단원마다 공개 문항 수와 안 푼 수. 시안의 "58문항"에 쓴다. */
fun unitGenerateCounts(
    unitIds: List<String>,
    questions: List<Question>,
    attemptedQuestionIds: Set<String>,
): List<UnitGenerateCount> =
    unitIds.map { unitId ->
        val ofUnit = questions.filter { it.unitId == unitId }
        UnitGenerateCount(
            unitId = unitId,
            total = ofUnit.size,
            unsolved = ofUnit.count { it.id !in attemptedQuestionIds },
        )
    }

/**
 * 고른 대단원·켜진 유형·배점에 맞는 종류별 공개 문항 수.
 * 서술형은 2·3·4점 고르기에 넣지 않는다.
 */
fun kindGenerateCounts(
    questions: List<Question>,
    attemptedQuestionIds: Set<String>,
    unitIds: Set<String>,
    problemTypeIds: Set<String>,
    points: Set<Int>,
): List<KindGenerateCount> =
    QuestionKind.entries.map { kind ->
        val ofKind = matchingGenerateQuestions(
            questions = questions,
            unitIds = unitIds,
            problemTypeIds = problemTypeIds,
            points = points,
            kind = kind,
        )
        KindGenerateCount(
            kind = kind,
            total = ofKind.size,
            unsolved = ofKind.count { it.id !in attemptedQuestionIds },
        )
    }

/**
 * 고른 대단원·켜진 유형·배점에 맞는 공개 문항.
 * [unsolvedOnly]이면 맞음·틀림이 있는 문항은 뺀다. 순서는 받은 목록 그대로다.
 */
fun pickGenerateQuestions(
    questions: List<Question>,
    attemptedQuestionIds: Set<String>,
    unitIds: Set<String>,
    problemTypeIds: Set<String>,
    points: Set<Int>,
    unsolvedOnly: Boolean = true,
): List<Question> {
    if (unitIds.isEmpty() || problemTypeIds.isEmpty() || points.isEmpty()) return emptyList()
    return questions.filter { question ->
        question.unitId in unitIds &&
            question.problemTypeId in problemTypeIds &&
            question.points in points &&
            (!unsolvedOnly || question.id !in attemptedQuestionIds)
    }
}

/**
 * 종류별 개수만큼 뽑는다. 객관식·주관식은 고른 배점만, 서술형은 배점 고르기와 따로 본다.
 * 요청한 수를 채우지 못하면 빈 목록이다. 순서는 받은 목록 그대로다.
 */
fun pickGenerateQuestionsByKind(
    questions: List<Question>,
    attemptedQuestionIds: Set<String>,
    unitIds: Set<String>,
    problemTypeIds: Set<String>,
    points: Set<Int>,
    kindCounts: GenerateKindCounts,
    solvedPolicy: GenerateSolvedPolicy = GenerateSolvedPolicy.UnsolvedOnly,
): List<Question> {
    if (unitIds.isEmpty() || problemTypeIds.isEmpty() || points.isEmpty()) return emptyList()
    val counts = kindCounts.clamped()
    if (counts.total == 0) return emptyList()
    val picked = mutableListOf<Question>()
    for (kind in QuestionKind.entries) {
        val need = counts.of(kind)
        if (need == 0) continue
        val pool = matchingGenerateQuestions(questions, unitIds, problemTypeIds, points, kind)
        val chosen = takeBySolvedPolicy(pool, attemptedQuestionIds, need, solvedPolicy) ?: return emptyList()
        picked += chosen
    }
    val pickedIds = picked.map { it.id }.toSet()
    return questions.filter { it.id in pickedIds }
}

fun canStartGenerate(
    enabledTypeIds: Set<String>,
    selectedUnitIds: Set<String>,
    selectedPoints: Set<Int>,
    kindCounts: GenerateKindCounts? = null,
): Boolean {
    if (enabledTypeIds.isEmpty() || selectedUnitIds.isEmpty() || selectedPoints.isEmpty()) return false
    if (kindCounts != null && kindCounts.clamped().total == 0) return false
    return true
}

private fun matchingGenerateQuestions(
    questions: List<Question>,
    unitIds: Set<String>,
    problemTypeIds: Set<String>,
    points: Set<Int>,
    kind: QuestionKind,
): List<Question> =
    questions.filter { question ->
        question.unitId in unitIds &&
            question.problemTypeId in problemTypeIds &&
            question.kind == kind &&
            (kind == QuestionKind.ESSAY || question.points in points)
    }

private fun takeBySolvedPolicy(
    pool: List<Question>,
    attemptedQuestionIds: Set<String>,
    need: Int,
    solvedPolicy: GenerateSolvedPolicy,
): List<Question>? {
    val unsolved = pool.filter { it.id !in attemptedQuestionIds }
    val solved = pool.filter { it.id in attemptedQuestionIds }
    val chosen = when (solvedPolicy) {
        GenerateSolvedPolicy.UnsolvedOnly -> unsolved.take(need)
        GenerateSolvedPolicy.IncludeSolved -> pool.take(need)
        GenerateSolvedPolicy.FillWithSolved -> {
            val fromUnsolved = unsolved.take(need)
            if (fromUnsolved.size == need) fromUnsolved
            else fromUnsolved + solved.take(need - fromUnsolved.size)
        }
    }
    return chosen.takeIf { it.size == need }
}
