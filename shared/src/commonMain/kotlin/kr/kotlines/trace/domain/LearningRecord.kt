package kr.kotlines.trace.domain

enum class SessionMode(val stored: String) {
    Practice("practice"),
    Exam("exam"),
    Quick("quick"),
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
    /** 간편 채점은 학생이 적은 초. 연습·시험 보기는 앱이 잰 초. */
    val elapsedSec: Int? = null,
    val explanationUnlockedUntil: Long? = null,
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
    /** 연습·시험 보기에서 그 문항이 화면에 떠 있던 시간의 합. 간편 채점은 없다. */
    val timeSpentSec: Int? = null,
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

/** 공개 문항 하나와 그 유형. 안 푼 수를 셀 때 쓴다. */
data class QuestionTypeRef(
    val questionId: String,
    val problemTypeId: String,
)

data class TypeUnsolvedCount(
    val problemTypeId: String,
    val count: Int,
)

/** 세션 한 문항의 제출 답. 객관식 [choiceNo]는 1부터다. 서술형은 자기 채점이다. */
data class SessionAnswer(
    val sessionItemId: String,
    val choiceNo: Int? = null,
    val shortAnswer: String? = null,
    val essayText: String? = null,
    val essayAnswerCorrect: Boolean? = null,
    val metCriteria: Set<Int> = emptySet(),
    val markedDifficult: Boolean = false,
    val timeSpentSec: Int? = null,
    val answeredAt: Long? = null,
)

/** 채점 전 답. 문항 상태와 오답 행은 바꾸지 않는다. */
data class DraftAnswerWrite(
    val sessionItemId: String,
    val questionId: String,
    val choiceNo: Int? = null,
    val shortAnswer: String? = null,
    val essayText: String? = null,
    val markedDifficult: Boolean = false,
    val answeredAt: Long,
    val timeSpentSec: Int? = null,
)

/** 기기에 저장된 답. 채점 전이면 [gradedAt]이 없다. */
data class SavedAnswer(
    val sessionItemId: String,
    val questionId: String,
    val choiceNo: Int? = null,
    val shortAnswer: String? = null,
    val essayText: String? = null,
    val markedDifficult: Boolean = false,
    val isCorrect: Boolean? = null,
    val score: Int? = null,
    val gradedBy: GradedBy? = null,
    val answeredAt: Long,
    val gradedAt: Long? = null,
    val timeSpentSec: Int? = null,
) {
    val hasAnswer: Boolean
        get() = choiceNo != null || !shortAnswer.isNullOrBlank() || !essayText.isNullOrBlank()

    val graded: Boolean get() = gradedAt != null
}

data class GradedSession(
    val sessionId: String,
    /** 서술형이 자기 채점 전이면 null이다. 화면은 그때 총점을 "서술형 대기"로 보여 준다. */
    val score: Int?,
    val maxScore: Int,
)
