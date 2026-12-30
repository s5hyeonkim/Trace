package kr.kotlines.trace.domain

/** 시험 보기 제한 시간. 예상 시간과 같이 객 2분, 주 3분, 서 6분이다. */
fun examTimeLimitSec(questions: List<Question>): Int =
    questions.sumOf { question ->
        when (question.kind) {
            QuestionKind.MULTIPLE_CHOICE -> GENERATE_MINUTES_MULTIPLE_CHOICE
            QuestionKind.SHORT_ANSWER -> GENERATE_MINUTES_SHORT_ANSWER
            QuestionKind.ESSAY -> GENERATE_MINUTES_ESSAY
        }
    } * 60

fun remainingExamSec(startedAt: Long, timeLimitSec: Int, now: Long): Int {
    val elapsed = ((now - startedAt) / 1_000L).toInt().coerceAtLeast(0)
    return (timeLimitSec - elapsed).coerceAtLeast(0)
}

fun elapsedSessionSec(startedAt: Long, now: Long): Int =
    ((now - startedAt) / 1_000L).toInt().coerceAtLeast(0)

fun addVisibleTime(currentSec: Int, deltaSec: Int, inForeground: Boolean): Int =
    if (!inForeground || deltaSec <= 0) currentSec else currentSec + deltaSec

data class ExamQuestionSlot(
    val sessionItemId: String,
    val questionId: String,
    val orderNo: Int,
    val number: Int,
    val kind: QuestionKind,
    val points: Int,
    /** 서술형만 서1, 서2. 다른 종류는 세션 번호. */
    val label: String,
    val choiceNo: Int? = null,
    val shortAnswer: String? = null,
    val essayText: String? = null,
    val markedDifficult: Boolean = false,
    val timeSpentSec: Int = 0,
    val answeredAt: Long? = null,
    val graded: Boolean = false,
    val isCorrect: Boolean? = null,
    val score: Int? = null,
) {
    val hasAnswer: Boolean
        get() = choiceNo != null || !shortAnswer.isNullOrBlank() || !essayText.isNullOrBlank()
}

data class ExamSessionState(
    val sessionId: String,
    val mode: SessionMode,
    val status: SessionStatus,
    val questions: List<ExamQuestionSlot>,
    val currentIndex: Int,
    val startedAt: Long,
    val timeLimitSec: Int?,
    val remainingSec: Int?,
    val elapsedSec: Int,
    val confirmingSubmit: Boolean = false,
    val currentQuestion: Question? = null,
) {
    val current: ExamQuestionSlot? get() = questions.getOrNull(currentIndex)
    val total: Int get() = questions.size
    val answeredCount: Int get() = questions.count { it.hasAnswer }
    val unansweredCount: Int get() = total - answeredCount
    val canGoPrev: Boolean get() = currentIndex > 0
    val canGoNext: Boolean get() = currentIndex < questions.lastIndex
    val practiceGraded: Boolean get() = mode == SessionMode.Practice && current?.graded == true
    val essayPending: Boolean
        get() = current?.kind == QuestionKind.ESSAY && current?.graded != true && status != SessionStatus.InProgress
}

fun examQuestionSlots(
    items: List<SessionItem>,
    questions: Map<String, Question>,
    answers: Map<String, SavedAnswer>,
): List<ExamQuestionSlot> {
    var essayNo = 0
    return items.sortedBy { it.orderNo }.mapIndexed { index, item ->
        val question = questions[item.questionId]
        val answer = answers[item.id]
        val kind = question?.kind ?: QuestionKind.MULTIPLE_CHOICE
        val label = if (kind == QuestionKind.ESSAY) {
            essayNo += 1
            "서$essayNo"
        } else {
            "${index + 1}"
        }
        ExamQuestionSlot(
            sessionItemId = item.id,
            questionId = item.questionId,
            orderNo = item.orderNo,
            number = question?.number ?: (index + 1),
            kind = kind,
            points = question?.points ?: 0,
            label = label,
            choiceNo = answer?.choiceNo,
            shortAnswer = answer?.shortAnswer,
            essayText = answer?.essayText,
            markedDifficult = answer?.markedDifficult ?: false,
            timeSpentSec = answer?.timeSpentSec ?: 0,
            answeredAt = answer?.answeredAt,
            graded = answer?.graded == true,
            isCorrect = answer?.isCorrect,
            score = answer?.score,
        )
    }
}

fun ExamSessionState.withIndex(index: Int): ExamSessionState {
    if (questions.isEmpty()) return copy(currentIndex = 0, currentQuestion = null)
    val next = index.coerceIn(0, questions.lastIndex)
    return copy(currentIndex = next)
}

fun ExamSessionState.moveBy(delta: Int): ExamSessionState = withIndex(currentIndex + delta)

fun ExamSessionState.jumpToOrder(orderNo: Int): ExamSessionState {
    val index = questions.indexOfFirst { it.orderNo == orderNo }
    return if (index < 0) this else withIndex(index)
}

fun ExamSessionState.updateCurrent(transform: (ExamQuestionSlot) -> ExamQuestionSlot): ExamSessionState {
    val slot = current ?: return this
    val updated = questions.toMutableList()
    updated[currentIndex] = transform(slot)
    return copy(questions = updated)
}

fun ExamSessionState.tick(now: Long, inForeground: Boolean, deltaSec: Int): ExamSessionState {
    val timed = if (inForeground && deltaSec > 0) {
        updateCurrent { it.copy(timeSpentSec = addVisibleTime(it.timeSpentSec, deltaSec, true)) }
    } else {
        this
    }
    val remaining = timeLimitSec?.let { remainingExamSec(startedAt, it, now) }
    return timed.copy(
        remainingSec = remaining,
        elapsedSec = elapsedSessionSec(startedAt, now),
    )
}

fun ExamSessionState.shouldAutoSubmit(): Boolean =
    mode == SessionMode.Exam &&
        status == SessionStatus.InProgress &&
        remainingSec == 0
