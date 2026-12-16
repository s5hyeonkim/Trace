package kr.kotlines.trace.domain

import kotlinx.serialization.Serializable

@Serializable
data class Question(
    val id: String,
    val subjectId: String,
    val unitId: String,
    val achievementStandard: String,
    val prompt: String,
    val choices: List<String>,
    val answerIndex: Int,
    val explanation: String,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val source: String = "original",
    val contentTier: ContentTier = ContentTier.CONTENT_PUBLIC,
) {
    init {
        require(choices.isNotEmpty()) { "choices must not be empty: $id" }
        require(answerIndex in choices.indices) { "answerIndex out of range: $id" }
    }

    fun grade(selectedIndex: Int): GradeResult =
        GradeResult(
            questionId = id,
            selectedIndex = selectedIndex,
            correctIndex = answerIndex,
            isCorrect = selectedIndex == answerIndex,
        )
}

@Serializable
enum class Difficulty { EASY, MEDIUM, HARD }

data class GradeResult(
    val questionId: String,
    val selectedIndex: Int,
    val correctIndex: Int,
    val isCorrect: Boolean,
)
