package kr.kotlines.trace.domain

import kotlinx.serialization.Serializable

@Serializable
enum class ExamType(val label: String) {
    SUNEUNG("수능"),
    JUNE_MOCK("6월 모평"),
    SEPTEMBER_MOCK("9월 모평"),
}

/**
 * 평가원 시험 문항에 대한 메타데이터 참조.
 *
 * 문제 본문·지문·이미지·선지 원문은 저작권상 앱에 저장하지 않는다. 필드를 추가할 때도
 * 원문을 담는 필드를 두지 말 것. 원문은 [officialUrl]을 외부 브라우저로 열어 확인한다.
 */
@Serializable
data class ExamQuestionRef(
    val year: Int,
    val examType: ExamType,
    val subjectId: String,
    val number: Int,
    /** null 이면 정답 미입력 상태이며 채점하지 않는다. */
    val answerNumber: Int? = null,
    /** 직접 작성한 해설. 원문 문구를 옮겨 적지 않는다. */
    val explanation: String = "",
    /** 공식 원문 URL(https). 확인되지 않았으면 null. */
    val officialUrl: String? = null,
) {
    init {
        require(number > 0) { "number must be positive" }
        require(answerNumber == null || answerNumber > 0) { "answerNumber must be positive" }
        require(officialUrl == null || officialUrl.startsWith("https://")) {
            "officialUrl must be https"
        }
    }

    val id: String get() = "exam-$year-${examType.name.lowercase()}-$subjectId-$number"

    val sessionLabel: String get() = "${year}학년도 ${examType.label}"

    val title: String
        get() = "$sessionLabel ${SubjectCatalog.find(subjectId)?.name ?: subjectId} ${number}번"

    fun grade(selectedNumber: Int): ExamGradeOutcome {
        val answer = answerNumber ?: return ExamGradeOutcome.AnswerNotEntered
        return ExamGradeOutcome.Graded(
            GradeResult(
                questionId = id,
                selectedIndex = selectedNumber - 1,
                correctIndex = answer - 1,
                isCorrect = selectedNumber == answer,
            ),
        )
    }
}

sealed interface ExamGradeOutcome {
    data class Graded(val result: GradeResult) : ExamGradeOutcome
    data object AnswerNotEntered : ExamGradeOutcome
}
