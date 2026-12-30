package kr.kotlines.trace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kr.kotlines.trace.domain.CurriculumUnit
import kr.kotlines.trace.domain.GENERATE_POINTS
import kr.kotlines.trace.domain.GENERATE_KIND_MAX
import kr.kotlines.trace.domain.GENERATE_KIND_MIN
import kr.kotlines.trace.domain.GENERATE_SHORTAGE
import kr.kotlines.trace.domain.GenerateKindCounts
import kr.kotlines.trace.domain.GenerateSolvedPolicy
import kr.kotlines.trace.domain.GenerateSummary
import kr.kotlines.trace.domain.KindGenerateCount
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.UnitGenerateCount
import kr.kotlines.trace.domain.clampGenerateKindCount
import kr.kotlines.trace.domain.ProblemType
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.TypeGenerateCount
import kr.kotlines.trace.domain.canStartGenerate

/**
 * 단원별 문제 뽑기. 시안 "단원별 문제 뽑기"(Generate)를 따른다.
 * 위에서부터 단원 고르기(과목마다 2열), 유형 켜고 끄기(F-GEN-08), 난이도(배점), 아래 고정 줄에 요약과 연습·시험 보기.
 * 종류별 개수, 총 문항과 예상 시간, 문제 범위, 대단원별 문항 수는 넘겨받을 때만 보인다(기본값이면 숨김).
 */
@Composable
fun GenerateScreen(
    subject: Subject,
    types: List<ProblemType>,
    counts: List<TypeGenerateCount>,
    selectedUnitIds: Set<String>,
    enabledTypeIds: Set<String>,
    selectedPoints: Set<Int>,
    shortage: Boolean,
    onToggleUnit: (String) -> Unit,
    onToggleType: (String) -> Unit,
    onTogglePoints: (Int) -> Unit,
    onStartPractice: () -> Unit,
    onStartExam: () -> Unit,
    unitCounts: List<UnitGenerateCount> = emptyList(),
    kindCounts: GenerateKindCounts? = null,
    kindAvailable: List<KindGenerateCount> = emptyList(),
    onChangeKindCount: ((QuestionKind, Int) -> Unit)? = null,
    summary: GenerateSummary? = null,
    solvedPolicy: GenerateSolvedPolicy = GenerateSolvedPolicy.UnsolvedOnly,
    onChangeSolvedPolicy: ((GenerateSolvedPolicy) -> Unit)? = null,
    onFillWithSolved: (() -> Unit)? = null,
) {
    val totalByUnit = unitCounts.associate { it.unitId to it.total }
    val countByType = counts.associateBy { it.problemTypeId }
    val visibleTypes = types.filter { it.unitId in selectedUnitIds }
    val onTypeIds = enabledTypeIds.intersect(visibleTypes.map { it.id }.toSet())
    val canStart = canStartGenerate(onTypeIds, selectedUnitIds, selectedPoints)
    val unsolved = visibleTypes.filter { it.id in onTypeIds }.sumOf { countByType[it.id]?.unsolved ?: 0 }
    val allUnits = subject.courses.flatMap { it.units }
    val allOn = allUnits.isNotEmpty() && allUnits.all { it.id in selectedUnitIds }

    Column(Modifier.fillMaxSize().background(TraceColors.background)) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            item {
                Text(
                    "단원별 문제 뽑기",
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 4.dp),
                    style = TraceType.title2,
                    fontWeight = FontWeight.ExtraBold,
                    color = TraceColors.textPrimary,
                )
            }
            item {
                SectionHeader(
                    title = "단원 선택",
                    badge = "${selectedUnitIds.size}개",
                    action = if (allOn) "전체 해제" else "전체 선택",
                    onAction = {
                        allUnits
                            .filter { (it.id in selectedUnitIds) == allOn }
                            .forEach { onToggleUnit(it.id) }
                    },
                )
            }
            subject.courses.forEach { course ->
                item(key = "course-${course.id}") {
                    Column(
                        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            course.name,
                            modifier = Modifier.padding(start = 4.dp),
                            style = TraceType.caption2,
                            fontWeight = FontWeight.Bold,
                            color = TraceColors.textMuted,
                        )
                        course.units.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                pair.forEach { unit ->
                                    UnitChip(
                                        unit = unit,
                                        total = totalByUnit[unit.id],
                                        checked = unit.id in selectedUnitIds,
                                        onToggle = { onToggleUnit(unit.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            item {
                SectionHeader(
                    title = "유형",
                    badge = if (visibleTypes.isEmpty()) null else "${onTypeIds.size} / ${visibleTypes.size}개 켬",
                )
            }
            item {
                WhiteCard {
                    when {
                        selectedUnitIds.isEmpty() -> EmptyLine("단원을 고르면 유형이 나와요")
                        visibleTypes.isEmpty() -> EmptyLine("고른 단원에 유형이 아직 없어요")
                        else -> visibleTypes.forEachIndexed { index, type ->
                            val count = countByType[type.id]
                            TypeRow(
                                type = type,
                                unitName = allUnits.firstOrNull { it.id == type.unitId }?.name,
                                total = count?.total ?: 0,
                                unsolved = count?.unsolved ?: 0,
                                on = type.id in enabledTypeIds,
                                showLine = index < visibleTypes.lastIndex,
                                onToggle = { onToggleType(type.id) },
                            )
                        }
                    }
                }
            }
            if (kindCounts != null && onChangeKindCount != null) {
                item {
                    Column(Modifier.padding(top = 14.dp)) {
                        WhiteCard {
                            KIND_ROWS.forEachIndexed { index, row ->
                                val unsolvedOfKind = kindAvailable.firstOrNull { it.kind == row.kind }?.unsolved
                                KindCounterRow(
                                    label = row.label,
                                    hint = row.hint + (unsolvedOfKind?.let { " · 안 푼 ${it}개" } ?: ""),
                                    value = kindCounts.of(row.kind),
                                    showLine = index < KIND_ROWS.lastIndex,
                                    onChange = { onChangeKindCount(row.kind, clampGenerateKindCount(it)) },
                                )
                            }
                        }
                    }
                }
            }
            item {
                Row(
                    Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        "난이도",
                        modifier = Modifier.padding(end = 4.dp),
                        style = TraceType.caption1,
                        fontWeight = FontWeight.Bold,
                        color = TraceColors.textSecondary,
                    )
                    GENERATE_POINTS.forEach { points ->
                        PointChip(
                            label = "${points}점",
                            on = points in selectedPoints,
                            onClick = { onTogglePoints(points) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            item {
                if (onChangeSolvedPolicy != null) {
                    ScopeSegment(solvedPolicy, onChangeSolvedPolicy)
                } else {
                    Text(
                        "아직 안 푼 문항에서만 뽑아요",
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp),
                        style = TraceType.caption2,
                        color = TraceColors.textMuted,
                    )
                }
            }
        }
        BottomBar(
            unsolved = unsolved,
            summary = summary,
            onFillWithSolved = onFillWithSolved,
            shortage = shortage,
            canStart = canStart,
            onStartPractice = onStartPractice,
            onStartExam = onStartExam,
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    badge: String?,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = TraceType.title3, fontWeight = FontWeight.ExtraBold, color = TraceColors.textPrimary)
        if (badge != null) {
            Spacer(Modifier.width(6.dp))
            Text(badge, style = TraceType.caption1, fontWeight = FontWeight.Bold, color = TraceColors.primary)
        }
        Spacer(Modifier.weight(1f))
        if (action != null && onAction != null) {
            Box(
                Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(action, style = TraceType.caption1, fontWeight = FontWeight.Bold, color = TraceColors.primary)
            }
        }
    }
}

@Composable
private fun UnitChip(
    unit: CurriculumUnit,
    total: Int?,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .height(44.dp)
            .clip(shape)
            .background(if (checked) TraceColors.primarySoft else TraceColors.card)
            .border(if (checked) 1.5.dp else 1.dp, if (checked) TraceColors.primary else TraceColors.divider, shape)
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .semantics { stateDescription = if (checked) "선택됨" else "선택 안 됨" }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CheckBox(checked)
        Text(
            unit.name,
            modifier = Modifier.weight(1f),
            style = TraceType.caption1,
            fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
            color = TraceColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (total != null) {
            Text("${total}문항", style = TraceType.micro, color = TraceColors.textMuted, maxLines = 1)
        }
    }
}

@Composable
private fun CheckBox(checked: Boolean) {
    val shape = RoundedCornerShape(5.dp)
    Box(
        Modifier
            .size(18.dp)
            .clip(shape)
            .then(
                if (checked) Modifier.background(TraceColors.primary)
                else Modifier.border(1.5.dp, OffBox, shape),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) Icon(CheckMark, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.White)
    }
}

@Composable
private fun WhiteCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TraceColors.card)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        content = content,
    )
}

@Composable
private fun EmptyLine(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        style = TraceType.caption1,
        color = TraceColors.textMuted,
    )
}

@Composable
private fun TypeRow(
    type: ProblemType,
    unitName: String?,
    total: Int,
    unsolved: Int,
    on: Boolean,
    showLine: Boolean,
    onToggle: () -> Unit,
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clickable(role = Role.Switch, onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    type.name,
                    style = TraceType.body2,
                    fontWeight = FontWeight.Bold,
                    color = if (on) TraceColors.textPrimary else TraceColors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOfNotNull(unitName, "안 푼 $unsolved / $total").joinToString(" · "),
                    style = TraceType.micro,
                    color = TraceColors.textMuted,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = on,
                onCheckedChange = { onToggle() },
                modifier = Modifier.semantics { contentDescription = type.name },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = TraceColors.primary,
                    checkedBorderColor = TraceColors.primary,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = TraceColors.border,
                    uncheckedBorderColor = TraceColors.border,
                ),
            )
        }
        if (showLine) Box(Modifier.fillMaxWidth().height(1.dp).background(TraceColors.divider))
    }
}

@Composable
private fun PointChip(label: String, on: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier
            .height(44.dp)
            .clickable(role = Role.Checkbox, onClick = onClick)
            .semantics { selected = on },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(shape)
                .then(
                    if (on) Modifier.background(TraceColors.textPrimary)
                    else Modifier.background(TraceColors.card).border(1.dp, TraceColors.border, shape),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label,
                style = TraceType.caption1,
                fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                color = if (on) Color.White else TraceColors.textPrimary,
            )
        }
    }
}

@Composable
private fun BottomBar(
    unsolved: Int,
    summary: GenerateSummary?,
    onFillWithSolved: (() -> Unit)?,
    shortage: Boolean,
    canStart: Boolean,
    onStartPractice: () -> Unit,
    onStartExam: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(TraceColors.card)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(BarLine))
        Column(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (shortage) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        GENERATE_SHORTAGE,
                        modifier = Modifier.weight(1f),
                        style = TraceType.caption1,
                        color = TraceColors.danger,
                    )
                    if (onFillWithSolved != null) {
                        Box(
                            Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(role = Role.Button, onClick = onFillWithSolved)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "푼 문제로 채우기",
                                style = TraceType.caption1,
                                fontWeight = FontWeight.Bold,
                                color = TraceColors.primary,
                            )
                        }
                    }
                }
            } else if (summary != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("총 ", style = TraceType.caption1, color = TraceColors.textSecondary)
                    Text(
                        "${summary.total}문항",
                        style = TraceType.caption1,
                        fontWeight = FontWeight.Bold,
                        color = TraceColors.textPrimary,
                    )
                    Text(", 예상 ${summary.estimatedMinutes}분", style = TraceType.caption1, color = TraceColors.textSecondary)
                    Spacer(Modifier.weight(1f))
                    SmallPill("객관식 ${summary.multipleChoice}")
                    Spacer(Modifier.width(4.dp))
                    SmallPill("주관식 ${summary.shortAnswer}")
                    Spacer(Modifier.width(4.dp))
                    SmallPill("서술형 ${summary.essay}")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("켠 유형의 안 푼 문항 ", style = TraceType.caption1, color = TraceColors.textSecondary)
                    Text(
                        "${unsolved}개",
                        style = TraceType.caption1,
                        fontWeight = FontWeight.Bold,
                        color = TraceColors.textPrimary,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlineButton("연습 모드", enabled = canStart, onClick = onStartPractice, modifier = Modifier.weight(1f))
                TraceButton(
                    text = "시험 보기",
                    enabled = canStart,
                    size = TraceButtonSize.Large,
                    onClick = onStartExam,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun OutlineButton(text: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .height(52.dp)
            .clip(shape)
            .border(1.dp, TraceColors.border, shape)
            .background(TraceColors.card)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = TraceType.body2,
            fontWeight = FontWeight.Bold,
            color = if (enabled) TraceColors.textPrimary else TraceColors.textMuted,
        )
    }
}

private data class KindRow(val kind: QuestionKind, val label: String, val hint: String)

private val KIND_ROWS = listOf(
    KindRow(QuestionKind.MULTIPLE_CHOICE, "객관식", "5지선다, 자동 채점"),
    KindRow(QuestionKind.SHORT_ANSWER, "주관식", "답만 입력하면 자동 채점"),
    KindRow(QuestionKind.ESSAY, "서술형", "풀이를 쓰고 제출 후 직접 채점"),
)

@Composable
private fun KindCounterRow(
    label: String,
    hint: String,
    value: Int,
    showLine: Boolean,
    onChange: (Int) -> Unit,
) {
    Column {
        Row(
            Modifier.fillMaxWidth().height(58.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = TraceType.body2, fontWeight = FontWeight.Bold, color = TraceColors.textPrimary)
                Text(hint, style = TraceType.micro, color = TraceColors.textMuted, maxLines = 1)
            }
            StepButton("−", "$label 줄이기", enabled = value > GENERATE_KIND_MIN) { onChange(value - 1) }
            Text(
                "$value",
                modifier = Modifier.width(28.dp),
                style = TraceType.body1,
                fontWeight = FontWeight.ExtraBold,
                color = TraceColors.textPrimary,
                textAlign = TextAlign.Center,
            )
            StepButton("+", "$label 늘리기", enabled = value < GENERATE_KIND_MAX) { onChange(value + 1) }
        }
        if (showLine) Box(Modifier.fillMaxWidth().height(1.dp).background(TraceColors.divider))
    }
}

@Composable
private fun StepButton(symbol: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .size(44.dp)
            .clip(shape)
            .border(1.dp, TraceColors.border, shape)
            .background(TraceColors.card)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            symbol,
            style = TraceType.title3,
            color = if (enabled) TraceColors.textPrimary else TraceColors.textMuted,
        )
    }
}

@Composable
private fun ScopeSegment(policy: GenerateSolvedPolicy, onChange: (GenerateSolvedPolicy) -> Unit) {
    Row(
        Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("문제 범위", style = TraceType.caption1, fontWeight = FontWeight.Bold, color = TraceColors.textSecondary)
        Row(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(BarLine)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            listOf(
                GenerateSolvedPolicy.UnsolvedOnly to "안 푼 문제만",
                GenerateSolvedPolicy.IncludeSolved to "푼 문제 포함",
            ).forEach { (value, label) ->
                val on = policy == value || (value == GenerateSolvedPolicy.UnsolvedOnly && policy == GenerateSolvedPolicy.FillWithSolved)
                Box(
                    Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (on) TraceColors.card else Color.Transparent)
                        .clickable(role = Role.RadioButton) { onChange(value) }
                        .semantics { selected = on },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = TraceType.caption1,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        color = if (on) TraceColors.textPrimary else TraceColors.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallPill(text: String) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(TraceColors.divider)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        style = TraceType.micro,
        fontWeight = FontWeight.Bold,
        color = TraceColors.textSecondary,
        maxLines = 1,
    )
}

/** 꺼진 체크 상자 테두리. 시안 `#B3AEA9`. */
private val OffBox = Color(0xFFB3AEA9)

/** 아래 고정 줄 위 선. 시안 `#E2DFD9`. */
private val BarLine = Color(0xFFE2DFD9)

private val CheckMark: ImageVector = ImageVector.Builder(
    name = "CheckMark",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 3.5f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(5f, 12f); lineTo(10f, 17f); lineTo(19f, 7f)
    }
}.build()
