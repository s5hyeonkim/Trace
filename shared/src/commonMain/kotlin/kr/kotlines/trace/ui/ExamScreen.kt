package kr.kotlines.trace.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kr.kotlines.trace.domain.ExamSessionState
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SessionStatus

/**
 * 시험 보기·연습 세션. 시안 화면은 #28에서 이 상태와 콜백만 받아 그린다.
 * 여기서는 상태를 확인할 수 있게 문항, 답, 이동, 제출만 둔다.
 */
@Composable
fun ExamScreen(
    state: ExamSessionState,
    onChoice: (Int) -> Unit,
    onShortAnswer: (String) -> Unit,
    onEssayText: (String) -> Unit,
    onToggleDifficult: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onJump: (Int) -> Unit,
    onGradePractice: () -> Unit,
    onRequestSubmit: () -> Unit,
    onConfirmSubmit: () -> Unit,
    onCancelSubmit: () -> Unit,
) {
    val question = state.currentQuestion
    val slot = state.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (question == null || slot == null) {
            Text("풀 문항이 없습니다.", style = TraceType.body1, color = TraceColors.textPrimary)
            return@Column
        }
        Text(
            "${slot.label} · ${state.answeredCount} / ${state.total}",
            style = TraceType.title3,
            color = TraceColors.textPrimary,
        )
        if (state.mode == SessionMode.Exam) {
            Text(
                "남은 시간 ${state.remainingSec ?: 0}초",
                style = TraceType.body2,
                color = TraceColors.textSecondary,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.questions.forEach { item ->
                Text(
                    item.label,
                    modifier = Modifier.clickable { onJump(item.orderNo) }.padding(4.dp),
                    style = TraceType.caption1,
                    color = if (item.orderNo == slot.orderNo) TraceColors.primary else TraceColors.textSecondary,
                )
            }
        }
        Text(question.prompt, style = TraceType.title3, color = TraceColors.textPrimary)
        val locked = state.mode == SessionMode.Practice && slot.graded
        when (question.kind) {
            QuestionKind.MULTIPLE_CHOICE -> question.choices.forEachIndexed { index, choice ->
                val choiceNo = index + 1
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = !locked) { onChoice(choiceNo) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = slot.choiceNo == choiceNo, onClick = null)
                    Text("$choiceNo. $choice", modifier = Modifier.padding(start = 8.dp), style = TraceType.body1)
                }
            }
            QuestionKind.SHORT_ANSWER -> OutlinedTextField(
                value = slot.shortAnswer.orEmpty(),
                onValueChange = onShortAnswer,
                enabled = !locked,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("답") },
            )
            QuestionKind.ESSAY -> OutlinedTextField(
                value = slot.essayText.orEmpty(),
                onValueChange = onEssayText,
                enabled = !locked,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("풀이") },
            )
        }
        Text(
            if (slot.markedDifficult) "어려움 표시 끄기" else "어려움 표시",
            modifier = Modifier.clickable(onClick = onToggleDifficult),
            style = TraceType.body2,
            color = TraceColors.primary,
        )
        if (state.mode == SessionMode.Practice && slot.graded) {
            val title = when (slot.isCorrect) {
                true -> "정답"
                false -> "오답"
                null -> "서술형 채점 대기"
            }
            Text(title, style = TraceType.title3, color = TraceColors.textPrimary)
            Text(question.explanation, style = TraceType.body2, color = TraceColors.textPrimary)
        }
        if (state.mode == SessionMode.Practice && !slot.graded && state.status == SessionStatus.InProgress) {
            TraceButton(text = "채점", size = TraceButtonSize.Large, onClick = onGradePractice)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TraceButton(text = "이전", enabled = state.canGoPrev, onClick = onPrev)
            TraceButton(text = "다음", enabled = state.canGoNext, onClick = onNext)
        }
        if (state.mode == SessionMode.Exam && state.status == SessionStatus.InProgress) {
            if (state.confirmingSubmit) {
                Text(
                    "안 푼 문항 ${state.unansweredCount}개",
                    style = TraceType.body2,
                    color = TraceColors.textPrimary,
                )
                TraceButton(text = "제출", size = TraceButtonSize.Large, onClick = onConfirmSubmit)
                TraceButton(text = "계속 풀기", onClick = onCancelSubmit)
            } else {
                TraceButton(text = "제출", size = TraceButtonSize.Large, onClick = onRequestSubmit)
            }
        }
        if (state.status != SessionStatus.InProgress) {
            Text(
                if (state.questions.any { it.kind == QuestionKind.ESSAY && !it.graded }) {
                    "서술형 채점 대기"
                } else {
                    "제출했습니다"
                },
                style = TraceType.body1,
                color = TraceColors.textPrimary,
            )
        }
    }
}
