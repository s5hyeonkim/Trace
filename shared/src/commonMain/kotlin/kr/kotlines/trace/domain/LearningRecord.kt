package kr.kotlines.trace.domain

enum class SessionMode(val stored: String) {
    Practice("practice"),
    Exam("exam"),
    ;

    companion object {
        fun fromStored(value: String): SessionMode = entries.first { it.stored == value }
    }
}

enum class SessionStatus(val stored: String) {
    InProgress("in_progress"),
    Submitted("submitted"),
    Graded("graded"),
    ;

    companion object {
        fun fromStored(value: String): SessionStatus = entries.first { it.stored == value }
    }
}

enum class GradedBy(val stored: String) {
    Auto("auto"),
    Self("self"),
    ;

    companion object {
        fun fromStored(value: String): GradedBy = entries.first { it.stored == value }
    }
}

data class ExamSession(
    val id: String,
    val mode: SessionMode,
    val configJson: String,
    val status: SessionStatus,
    val startedAt: Long,
    val submittedAt: Long?,
    val score: Int?,
    val maxScore: Int?,
)

data class SessionItem(
    val id: String,
    val sessionId: String,
    val questionId: String,
    val orderNo: Int,
)

/** 한 세션 문항의 답. 채점 전이면 [gradedAt]이 없다. 객관식 [choiceNo]는 1부터다. */
data class GradedAnswerWrite(
    val sessionItemId: String,
    val questionId: String,
    val problemTypeId: String?,
    val choiceNo: Int? = null,
    val shortAnswer: String? = null,
    val essayText: String? = null,
    val markedDifficult: Boolean = false,
    val isCorrect: Boolean? = null,
    val score: Int? = null,
    val gradedBy: GradedBy? = null,
    val answeredAt: Long,
    val gradedAt: Long? = null,
)

data class PracticeCounts(
    val total: Int,
    val thisWeek: Int,
)

data class UnitShare(
    val unitId: String,
    val count: Int,
    val ratio: Double,
)

data class ResumePoint(
    val sessionId: String,
    val nextQuestionId: String?,
)

data class TodayPick(
    val questionId: String,
    val solved: Boolean,
)

data class UnitGraded(
    val unitId: String,
    val gradedAt: Long,
)
