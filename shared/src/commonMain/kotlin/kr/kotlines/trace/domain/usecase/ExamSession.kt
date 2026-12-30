package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.domain.DraftAnswerWrite
import kr.kotlines.trace.domain.ExamSessionState
import kr.kotlines.trace.domain.GradedAnswerWrite
import kr.kotlines.trace.domain.GradedBy
import kr.kotlines.trace.domain.GradedSession
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.SessionAnswer
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SessionStatus
import kr.kotlines.trace.domain.elapsedSessionSec
import kr.kotlines.trace.domain.examQuestionSlots
import kr.kotlines.trace.domain.examTimeLimitSec
import kr.kotlines.trace.domain.jumpToOrder
import kr.kotlines.trace.domain.moveBy
import kr.kotlines.trace.domain.remainingExamSec
import kr.kotlines.trace.domain.tick
import kr.kotlines.trace.domain.updateCurrent
import kr.kotlines.trace.domain.withIndex

class LoadExamSession(
    private val catalog: CatalogQuestionRepository,
    private val records: LearningRecordRepository,
    private val now: () -> Long = { epochMillis() },
) {
    suspend fun open(
        sessionId: String?,
        subjectId: String,
        unitId: String?,
        startQuestionId: String?,
    ): ExamSessionState? {
        val id = sessionId ?: startPractice(subjectId, unitId) ?: return null
        return read(id, startQuestionId)
    }

    suspend fun read(sessionId: String, startQuestionId: String? = null): ExamSessionState? {
        val session = records.session(sessionId) ?: return null
        val items = records.items(sessionId)
        val questions = items.mapNotNull { item ->
            catalog.findById(item.questionId)?.let { item.questionId to it }
        }.toMap()
        val answers = records.answers(sessionId).associateBy { it.sessionItemId }
        val slots = examQuestionSlots(items, questions, answers)
        val startIndex = startQuestionId?.let { id ->
            slots.indexOfFirst { it.questionId == id }.takeIf { it >= 0 }
        } ?: 0
        val questionList = slots.mapNotNull { questions[it.questionId] }
        val limit = if (session.mode == SessionMode.Exam) examTimeLimitSec(questionList) else null
        val at = now()
        return ExamSessionState(
            sessionId = session.id,
            mode = session.mode,
            status = session.status,
            questions = slots,
            currentIndex = startIndex.coerceIn(0, (slots.size - 1).coerceAtLeast(0)),
            startedAt = session.startedAt,
            timeLimitSec = limit,
            remainingSec = limit?.let { remainingExamSec(session.startedAt, it, at) },
            elapsedSec = session.elapsedSec ?: elapsedSessionSec(session.startedAt, at),
            currentQuestion = slots.getOrNull(startIndex)?.let { questions[it.questionId] },
        ).withCurrentQuestion(questions)
    }

    private suspend fun startPractice(subjectId: String, unitId: String?): String? {
        val questions = catalog.publicQuestions(subjectId, unitId)
        if (questions.isEmpty()) return null
        return records.startSession(
            mode = SessionMode.Practice,
            configJson = "{}",
            questionIds = questions.map { it.id },
            startedAt = now(),
        )
    }
}

class SaveExamAnswer(
    private val records: LearningRecordRepository,
    private val now: () -> Long = { epochMillis() },
) {
    suspend fun choice(state: ExamSessionState, choiceNo: Int): ExamSessionState =
        save(state) { it.copy(choiceNo = choiceNo, answeredAt = now()) }

    suspend fun shortAnswer(state: ExamSessionState, text: String): ExamSessionState =
        save(state) { it.copy(shortAnswer = text, answeredAt = now()) }

    suspend fun essayText(state: ExamSessionState, text: String): ExamSessionState =
        save(state) { it.copy(essayText = text, answeredAt = now()) }

    suspend fun toggleDifficult(state: ExamSessionState): ExamSessionState =
        save(state) { it.copy(markedDifficult = !it.markedDifficult, answeredAt = it.answeredAt ?: now()) }

    suspend fun persistTime(state: ExamSessionState): ExamSessionState {
        val slot = state.current ?: return state
        if (state.status != SessionStatus.InProgress) return state
        records.saveDraftAnswer(slot.toDraft(now()))
        return state
    }

    private suspend fun save(
        state: ExamSessionState,
        transform: (kr.kotlines.trace.domain.ExamQuestionSlot) -> kr.kotlines.trace.domain.ExamQuestionSlot,
    ): ExamSessionState {
        if (state.status != SessionStatus.InProgress) return state
        val slot = state.current ?: return state
        if (state.mode == SessionMode.Practice && slot.graded) return state
        val next = state.updateCurrent(transform)
        val updated = next.current ?: return state
        records.saveDraftAnswer(updated.toDraft(now()))
        return next
    }
}

class MoveExamQuestion(
    private val catalog: CatalogQuestionRepository,
    private val save: SaveExamAnswer,
) {
    suspend fun prev(state: ExamSessionState): ExamSessionState = go(state, state.moveBy(-1))

    suspend fun next(state: ExamSessionState): ExamSessionState = go(state, state.moveBy(1))

    suspend fun jump(state: ExamSessionState, orderNo: Int): ExamSessionState =
        go(state, state.jumpToOrder(orderNo))

    private suspend fun go(state: ExamSessionState, moved: ExamSessionState): ExamSessionState {
        save.persistTime(state)
        val question = moved.current?.let { catalog.findById(it.questionId) }
        return moved.copy(currentQuestion = question, confirmingSubmit = false)
    }
}

class TickExamSession(
    private val save: SaveExamAnswer,
) {
    suspend operator fun invoke(
        state: ExamSessionState,
        now: Long,
        inForeground: Boolean,
        deltaSec: Int,
    ): ExamSessionState {
        val ticked = state.tick(now, inForeground, deltaSec)
        if (inForeground && deltaSec > 0) save.persistTime(ticked)
        return ticked
    }
}

class GradePracticeQuestion(
    private val catalog: CatalogQuestionRepository,
    private val records: LearningRecordRepository,
    private val now: () -> Long = { epochMillis() },
) {
    suspend operator fun invoke(state: ExamSessionState): ExamSessionState {
        if (state.mode != SessionMode.Practice || state.status != SessionStatus.InProgress) return state
        val slot = state.current ?: return state
        if (slot.graded) return state
        val question = catalog.findById(slot.questionId) ?: return state
        val at = now()
        if (question.kind == QuestionKind.ESSAY) {
            records.saveDraftAnswer(
                DraftAnswerWrite(
                    sessionItemId = slot.sessionItemId,
                    questionId = slot.questionId,
                    essayText = slot.essayText,
                    markedDifficult = slot.markedDifficult,
                    answeredAt = slot.answeredAt ?: at,
                    timeSpentSec = slot.timeSpentSec,
                ),
            )
            return state.copy(currentQuestion = question)
        }
        val write = gradePractice(question, slot, at) ?: return state
        records.recordGradedAnswer(write)
        return state.updateCurrent {
            it.copy(
                graded = write.gradedAt != null,
                isCorrect = write.isCorrect,
                score = write.score,
                answeredAt = write.answeredAt,
            )
        }.copy(currentQuestion = question)
    }
}

class SubmitExamSession(
    private val records: LearningRecordRepository,
    private val catalog: CatalogQuestionRepository,
    private val now: () -> Long = { epochMillis() },
) {
    suspend operator fun invoke(state: ExamSessionState): GradedSession? {
        if (state.mode != SessionMode.Exam || state.status != SessionStatus.InProgress) return null
        val at = now()
        val answers = records.answers(state.sessionId).associateBy { it.sessionItemId }
        val payload = state.questions.map { slot ->
            val saved = answers[slot.sessionItemId]
            SessionAnswer(
                sessionItemId = slot.sessionItemId,
                choiceNo = saved?.choiceNo ?: slot.choiceNo,
                shortAnswer = saved?.shortAnswer ?: slot.shortAnswer,
                essayText = saved?.essayText ?: slot.essayText,
                markedDifficult = saved?.markedDifficult ?: slot.markedDifficult,
                timeSpentSec = slot.timeSpentSec,
                answeredAt = saved?.answeredAt ?: slot.answeredAt,
            )
        }
        return GradeExamSession(records, catalog) { at }.invoke(
            sessionId = state.sessionId,
            answers = payload,
            elapsedSec = elapsedSessionSec(state.startedAt, at),
        )
    }
}

private suspend fun ExamSessionState.withCurrentQuestion(
    questions: Map<String, Question>,
): ExamSessionState = copy(currentQuestion = current?.let { questions[it.questionId] })

private fun kr.kotlines.trace.domain.ExamQuestionSlot.toDraft(now: Long): DraftAnswerWrite =
    DraftAnswerWrite(
        sessionItemId = sessionItemId,
        questionId = questionId,
        choiceNo = choiceNo,
        shortAnswer = shortAnswer,
        essayText = essayText,
        markedDifficult = markedDifficult,
        answeredAt = answeredAt ?: now,
        timeSpentSec = timeSpentSec,
    )

private fun gradePractice(
    question: Question,
    slot: kr.kotlines.trace.domain.ExamQuestionSlot,
    at: Long,
): GradedAnswerWrite? {
    val answeredAt = slot.answeredAt ?: at
    return when (question.kind) {
        QuestionKind.MULTIPLE_CHOICE -> {
            val choice = slot.choiceNo ?: return null
            val hit = question.grade(choice - 1).isCorrect
            GradedAnswerWrite(
                sessionItemId = slot.sessionItemId,
                questionId = question.id,
                problemTypeId = question.problemTypeId,
                choiceNo = choice,
                markedDifficult = slot.markedDifficult,
                isCorrect = hit,
                score = if (hit) question.points else 0,
                gradedBy = GradedBy.Auto,
                answeredAt = answeredAt,
                gradedAt = at,
                timeSpentSec = slot.timeSpentSec,
            )
        }
        QuestionKind.SHORT_ANSWER -> {
            val text = slot.shortAnswer ?: return null
            val hit = question.gradeShort(text).isCorrect
            GradedAnswerWrite(
                sessionItemId = slot.sessionItemId,
                questionId = question.id,
                problemTypeId = question.problemTypeId,
                shortAnswer = text,
                markedDifficult = slot.markedDifficult,
                isCorrect = hit,
                score = if (hit) question.points else 0,
                gradedBy = GradedBy.Auto,
                answeredAt = answeredAt,
                gradedAt = at,
                timeSpentSec = slot.timeSpentSec,
            )
        }
        QuestionKind.ESSAY -> GradedAnswerWrite(
            sessionItemId = slot.sessionItemId,
            questionId = question.id,
            problemTypeId = question.problemTypeId,
            essayText = slot.essayText,
            markedDifficult = slot.markedDifficult,
            isCorrect = null,
            score = null,
            gradedBy = null,
            answeredAt = answeredAt,
            gradedAt = null,
            timeSpentSec = slot.timeSpentSec,
        )
    }
}
