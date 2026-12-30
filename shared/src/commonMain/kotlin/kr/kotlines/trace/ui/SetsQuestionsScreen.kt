package kr.kotlines.trace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.SETS_PRACTICE_COUNT
import kr.kotlines.trace.domain.SetsQuestionCell
import kr.kotlines.trace.domain.SetsQuestionList
import kr.kotlines.trace.domain.StudentProblemStatus

/**
 * 유형(또는 대단원 전체)의 문항 번호 목록. 시안 "유형 · 문항 번호 목록"(Subunit)을 따른다.
 * 상단 바는 화면을 띄우는 쪽(TraceApp)이 유형 이름으로 단다.
 * 칸을 눌러 고르고, "범위 선택"을 켜면 시작·끝 번호 사이를 한 번에 고른다(최대 30).
 */
@Composable
fun SetsQuestionsScreen(
    list: SetsQuestionList,
    onStart: (selectedQuestionIds: Set<String>) -> Unit,
) {
    var filter by remember(list) { mutableStateOf(QuestionFilter.All) }
    var rangeMode by remember(list) { mutableStateOf(true) }
    var anchor by remember(list) { mutableStateOf<Int?>(null) }
    var picked by remember(list) { mutableStateOf<List<Int>>(emptyList()) }

    val cells = list.cells
    val numbers = cells.map { it.number }
    val todo = cells.count { it.status == StudentProblemStatus.NOT_ATTEMPTED }
    val visible = cells.filter { filter.keeps(it) }

    fun tap(number: Int) {
        if (!rangeMode) {
            picked = if (number in picked) picked - number else (picked + number).sorted()
            return
        }
        val start = anchor
        if (start == null) {
            anchor = number
            picked = listOf(number)
        } else {
            val lo = minOf(start, number)
            val hi = maxOf(start, number)
            picked = numbers.filter { it in lo..hi }.take(MAX_RANGE)
            anchor = null
        }
    }

    Column(Modifier.fillMaxSize().background(TraceColors.background)) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { SummaryCard(list) }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    QuestionFilter.entries.forEach { f ->
                        FilterChip(
                            label = "${f.label} ${cells.count { f.keeps(it) }}",
                            on = filter == f,
                            onClick = { filter = f },
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    FilterChip(
                        label = "범위 선택",
                        on = rangeMode,
                        onColor = TraceColors.primary,
                        onClick = {
                            rangeMode = !rangeMode
                            anchor = null
                        },
                    )
                }
            }
            items(visible, key = { it.questionId }) { cell ->
                NumberCell(cell = cell, on = cell.number in picked, onClick = { tap(cell.number) })
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    "번호는 문항이 올라온 순서예요. 내려간 문항 번호는 건너뛰어요. 객, 주, 서는 유형이고 옆의 숫자는 배점(난이도)이에요.",
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp),
                    style = TraceType.micro,
                    color = TraceColors.textMuted,
                )
            }
        }
        BottomSelection(
            label = selectionLabel(picked, anchor, rangeMode, numbers),
            hasSelection = picked.isNotEmpty(),
            onClear = {
                picked = emptyList()
                anchor = null
            },
            ctaLabel = when {
                picked.isNotEmpty() -> "${picked.size}문항 풀기"
                todo > 0 -> "안 푼 문제부터 ${minOf(SETS_PRACTICE_COUNT, todo)}문항"
                else -> "틀린 문제 다시 풀기"
            },
            enabled = cells.isNotEmpty(),
            onStart = {
                val ids = cells.filter { it.number in picked }.map { it.questionId }.toSet()
                onStart(ids)
            },
        )
    }
}

private const val MAX_RANGE = 30

private enum class QuestionFilter(val label: String) {
    All("전체"),
    Todo("안 푼"),
    Wrong("틀린"),
    ;

    fun keeps(cell: SetsQuestionCell): Boolean = when (this) {
        All -> true
        Todo -> cell.status == StudentProblemStatus.NOT_ATTEMPTED
        Wrong -> cell.status == StudentProblemStatus.WRONG
    }
}

private fun selectionLabel(picked: List<Int>, anchor: Int?, rangeMode: Boolean, numbers: List<Int>): String {
    if (anchor != null) return "${anchor}번부터 골랐어요. 끝 번호를 눌러 주세요"
    if (picked.isEmpty()) return if (rangeMode) "시작 번호와 끝 번호를 차례로 눌러요" else "풀 번호를 눌러 고르세요"
    val contiguous = picked.size > 1 &&
        numbers.indexOf(picked.last()) - numbers.indexOf(picked.first()) == picked.size - 1
    val range = if (contiguous) {
        "${picked.first()}~${picked.last()}번"
    } else {
        picked.take(4).joinToString(", ") + (if (picked.size > 4) " 외" else "") + "번"
    }
    return "$range, ${picked.size}문항 골랐어요"
}

@Composable
private fun SummaryCard(list: SetsQuestionList) {
    val ratio = if (list.total == 0) 0f else list.solved.toFloat() / list.total
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TraceColors.card)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "${list.solved} / ${list.total}문항 풀었어요",
                modifier = Modifier.weight(1f),
                style = TraceType.body2,
                fontWeight = FontWeight.ExtraBold,
                color = TraceColors.textPrimary,
            )
            Text("틀린 문항 ${list.wrong}개", style = TraceType.caption2, color = TraceColors.textMuted)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(TraceColors.divider),
        ) {
            Box(Modifier.fillMaxWidth(ratio).fillMaxHeight().background(TraceColors.primary))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Legend(fill = TraceColors.correctSoft, line = TraceColors.correct, label = "맞음")
            Legend(fill = TraceColors.wrongSoft, line = TraceColors.wrong, label = "틀림")
            Legend(fill = TraceColors.card, line = TraceColors.border, label = "안 풂")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(DifficultDot))
                Text(" 어려움", style = TraceType.micro, color = TraceColors.textSecondary)
            }
        }
    }
}

@Composable
private fun Legend(fill: Color, line: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(fill)
                .border(1.dp, line, RoundedCornerShape(3.dp)),
        )
        Text(" $label", style = TraceType.micro, color = TraceColors.textSecondary)
    }
}

@Composable
private fun FilterChip(label: String, on: Boolean, onClick: () -> Unit, onColor: Color = TraceColors.textPrimary) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        Modifier
            .heightIn(min = 44.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { selected = on },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .height(32.dp)
                .clip(shape)
                .then(
                    if (on) Modifier.background(onColor)
                    else Modifier.background(TraceColors.card).border(1.dp, TraceColors.border, shape),
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label,
                style = TraceType.caption1,
                fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                color = if (on) Color.White else TraceColors.textPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun NumberCell(cell: SetsQuestionCell, on: Boolean, onClick: () -> Unit) {
    val look = when (cell.status) {
        StudentProblemStatus.CORRECT -> CellLook(TraceColors.correctSoft, TraceColors.correctFill, RightSub, "✓", TraceColors.correct, "맞음")
        StudentProblemStatus.WRONG -> CellLook(TraceColors.wrongSoft, TraceColors.wrongFill, WrongSub, "✗", TraceColors.wrong, "틀림")
        StudentProblemStatus.NOT_ATTEMPTED -> CellLook(TraceColors.card, TraceColors.border, TraceColors.textMuted, null, TraceColors.textMuted, "안 풂")
    }
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .height(56.dp)
            .clip(shape)
            .then(
                if (on) Modifier.background(TraceColors.primary)
                else Modifier.background(look.fill).border(1.dp, look.line, shape),
            )
            .clickable(role = Role.Checkbox, onClick = onClick)
            .semantics {
                selected = on
                contentDescription = "${cell.number}번, ${look.name}" + (if (cell.markedDifficult) ", 어려움 표시" else "")
            },
    ) {
        Column(
            Modifier.fillMaxSize().padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "${cell.number}",
                style = TraceType.body2,
                fontWeight = FontWeight.ExtraBold,
                color = if (on) Color.White else TraceColors.textPrimary,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val sub = if (on) OnSub else look.sub
                Text(kindShort(cell.kind), style = TraceType.micro, color = sub)
                Text("${cell.points}점", style = TraceType.micro, color = sub)
            }
        }
        if (look.mark != null && !on) {
            Text(
                look.mark,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 5.dp, top = 3.dp),
                style = TraceType.micro,
                fontWeight = FontWeight.ExtraBold,
                color = look.markColor,
            )
        }
        if (cell.markedDifficult) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 5.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(DifficultDot),
            )
        }
    }
}

private data class CellLook(
    val fill: Color,
    val line: Color,
    val sub: Color,
    val mark: String?,
    val markColor: Color,
    val name: String,
)

private fun kindShort(kind: QuestionKind): String = when (kind) {
    QuestionKind.MULTIPLE_CHOICE -> "객"
    QuestionKind.SHORT_ANSWER -> "주"
    QuestionKind.ESSAY -> "서"
}

@Composable
private fun BottomSelection(
    label: String,
    hasSelection: Boolean,
    onClear: () -> Unit,
    ctaLabel: String,
    enabled: Boolean,
    onStart: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(TraceColors.card)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(QuestionsBarLine))
        Column(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, modifier = Modifier.weight(1f), style = TraceType.caption1, color = TraceColors.textSecondary)
                if (hasSelection) {
                    Box(
                        Modifier
                            .heightIn(min = 44.dp)
                            .clickable(role = Role.Button, onClick = onClear)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("선택 해제", style = TraceType.caption1, fontWeight = FontWeight.Bold, color = TraceColors.primary)
                    }
                }
            }
            TraceButton(
                text = ctaLabel,
                onClick = onStart,
                enabled = enabled,
                size = TraceButtonSize.Large,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** 어려움 점. 시안 `#B8AE6A`. */
private val DifficultDot = Color(0xFFB8AE6A)
private val RightSub = Color(0xFF4C7A5A)
private val WrongSub = Color(0xFF5E4766)
private val OnSub = Color(0xFFC3DEEE)

/** 아래 고정 줄 위 선. 시안 `#E2DFD9`. */
private val QuestionsBarLine = Color(0xFFE2DFD9)
