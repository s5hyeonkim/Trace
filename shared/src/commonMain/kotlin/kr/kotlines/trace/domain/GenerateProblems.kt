package kr.kotlines.trace.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** 객관식·주관식 배점. 서술형 8·10·12점은 이 고르기에 넣지 않는다. */
val GENERATE_POINTS: List<Int> = listOf(2, 3, 4)

const val GENERATE_SHORTAGE: String = "고른 조건에 맞는 안 푼 문항이 없습니다."

@Serializable
data class GenerateSessionConfig(
    val unitIds: List<String>,
    val problemTypeIds: List<String>,
    val points: List<Int>,
    val unsolvedOnly: Boolean = true,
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

fun canStartGenerate(enabledTypeIds: Set<String>, selectedUnitIds: Set<String>, selectedPoints: Set<Int>): Boolean =
    enabledTypeIds.isNotEmpty() && selectedUnitIds.isNotEmpty() && selectedPoints.isNotEmpty()
