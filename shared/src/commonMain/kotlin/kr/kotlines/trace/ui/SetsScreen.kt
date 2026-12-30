package kr.kotlines.trace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kr.kotlines.trace.domain.SetsGrade
import kr.kotlines.trace.domain.SetsGradeOption
import kr.kotlines.trace.domain.SetsTypeProgress
import kr.kotlines.trace.domain.SetsUnitProgress

/**
 * 시험지 탭. 시안 "시험지 탭 · 학년과 단원 선택"(Sets)을 따른다.
 * 위 흰 띠에 학년(4칸)과 과목 칩, 그 아래 대단원 고르기, 고른 대단원의 유형 진도, 아래 "선택한 단원으로 문제 뽑기".
 * 과목 칩은 [units]의 과목(`courseId`)으로 묶어 만든다. 문항이 없는 학년은 "준비 중" 안내만 보인다.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetsScreen(
    grades: List<SetsGradeOption>,
    selectedGrade: SetsGrade,
    onSelectGrade: (SetsGrade) -> Unit,
    units: List<SetsUnitProgress>,
    selectedCourseId: String?,
    onSelectCourse: (String) -> Unit,
    selectedUnitIds: Set<String>,
    onToggleUnit: (String) -> Unit,
    types: List<SetsTypeProgress>,
    onOpenType: (SetsTypeProgress) -> Unit,
    onGenerate: () -> Unit,
) {
    val ready = grades.firstOrNull { it.grade == selectedGrade }?.ready == true
    val courses = units.map { it.courseId to it.courseName }.distinct()
    val courseId = selectedCourseId?.takeIf { id -> courses.any { it.first == id } } ?: courses.firstOrNull()?.first
    val courseUnits = units.filter { it.courseId == courseId }
    val picked = courseUnits.filter { it.unitId in selectedUnitIds }
    val allOn = courseUnits.isNotEmpty() && picked.size == courseUnits.size
    val pickedTypes = types.filter { type -> picked.any { it.unitId == type.unitId } }

    Column(Modifier.fillMaxSize().background(TraceColors.background)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(TraceColors.card)
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "시험지",
                    modifier = Modifier.weight(1f),
                    style = TraceType.title2,
                    fontWeight = FontWeight.ExtraBold,
                    color = TraceColors.textPrimary,
                )
                Text("2022 개정 교육과정 기준", style = TraceType.caption2, color = TraceColors.textMuted)
            }
            GradeSegment(grades, selectedGrade, onSelectGrade)
            if (ready && courses.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    courses.forEach { (id, name) ->
                        DarkChip(label = name, on = id == courseId, onClick = { onSelectCourse(id) })
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            if (!ready) {
                item {
                    NotReadyCard(grades.firstOrNull { it.grade == selectedGrade }?.grade?.label ?: "")
                }
            } else {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("단원 ", style = TraceType.body3, fontWeight = FontWeight.ExtraBold, color = TraceColors.textPrimary)
                        Text(
                            "${picked.size}개 선택",
                            style = TraceType.body3,
                            fontWeight = FontWeight.ExtraBold,
                            color = TraceColors.primary,
                        )
                        Spacer(Modifier.weight(1f))
                        TextAction(if (allOn) "전체 해제" else "전체 선택") {
                            courseUnits.filter { (it.unitId in selectedUnitIds) == allOn }.forEach { onToggleUnit(it.unitId) }
                        }
                    }
                }
                item {
                    WhiteList {
                        courseUnits.forEachIndexed { index, unit ->
                            UnitRow(
                                unit = unit,
                                on = unit.unitId in selectedUnitIds,
                                showLine = index < courseUnits.lastIndex,
                                onToggle = { onToggleUnit(unit.unitId) },
                            )
                        }
                    }
                }
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            "유형",
                            modifier = Modifier.weight(1f),
                            style = TraceType.body3,
                            fontWeight = FontWeight.ExtraBold,
                            color = TraceColors.textPrimary,
                        )
                        if (pickedTypes.isNotEmpty()) {
                            Text("${pickedTypes.size}개", style = TraceType.caption2, color = TraceColors.textMuted)
                        }
                    }
                }
                item {
                    WhiteList {
                        if (pickedTypes.isEmpty()) {
                            Text(
                                "단원을 고르면 유형이 나와요",
                                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 16.dp),
                                style = TraceType.caption1,
                                color = TraceColors.textMuted,
                            )
                        } else {
                            pickedTypes.forEachIndexed { index, type ->
                                TypeProgressRow(
                                    type = type,
                                    showLine = index < pickedTypes.lastIndex,
                                    onClick = { onOpenType(type) },
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            val enabled = ready && picked.isNotEmpty()
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (enabled) TraceColors.primary else OffButton)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onGenerate),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "선택한 단원으로 문제 뽑기",
                    style = TraceType.body1,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun GradeSegment(
    grades: List<SetsGradeOption>,
    current: SetsGrade,
    onSelect: (SetsGrade) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SegmentTrack)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        grades.forEach { option ->
            val on = option.grade == current
            Box(
                Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (on) TraceColors.card else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(option.grade) }
                    .semantics { selected = on },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    option.grade.label,
                    style = TraceType.caption1,
                    fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Normal,
                    color = if (on) TraceColors.textPrimary else TraceColors.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DarkChip(label: String, on: Boolean, onClick: () -> Unit) {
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
                .height(36.dp)
                .clip(shape)
                .then(
                    if (on) Modifier.background(TraceColors.textPrimary)
                    else Modifier.background(TraceColors.card).border(1.dp, TraceColors.border, shape),
                )
                .padding(horizontal = 14.dp),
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
private fun NotReadyCard(gradeLabel: String) {
    Column(
        Modifier
            .padding(start = 16.dp, end = 16.dp, top = 14.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TraceColors.card)
            .padding(horizontal = 16.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            "$gradeLabel 문제는 준비 중이에요",
            style = TraceType.body2,
            fontWeight = FontWeight.ExtraBold,
            color = TraceColors.textPrimary,
        )
        Text(
            "지금은 고2 · 고3·N수 수능 과목(대수, 미적분Ⅰ, 확률과 통계)을 풀 수 있어요",
            style = TraceType.caption1,
            color = TraceColors.textMuted,
        )
    }
}

@Composable
private fun TextAction(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = TraceType.caption1, fontWeight = FontWeight.Bold, color = TraceColors.primary)
    }
}

@Composable
private fun WhiteList(content: @Composable () -> Unit) {
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TraceColors.card),
    ) { content() }
}

@Composable
private fun UnitRow(unit: SetsUnitProgress, on: Boolean, showLine: Boolean, onToggle: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(if (on) SelectedRow else TraceColors.card)
                .clickable(role = Role.Checkbox, onClick = onToggle)
                .semantics {
                    stateDescription = if (on) "선택됨" else "선택 안 됨"
                    contentDescription = "${unit.unitName}, ${unit.total}문항 중 ${unit.solved}문항 풀었음"
                }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .then(
                        if (on) Modifier.background(TraceColors.primary)
                        else Modifier.border(1.5.dp, OffBox, RoundedCornerShape(6.dp)),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (on) Icon(SetsCheck, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.White)
            }
            Text(
                unit.unitName,
                modifier = Modifier.weight(1f),
                style = TraceType.body2,
                fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                color = TraceColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text("${unit.solved}/${unit.total}", style = TraceType.caption2, color = TraceColors.textMuted)
        }
        if (showLine) Box(Modifier.fillMaxWidth().height(1.dp).background(TraceColors.divider))
    }
}

@Composable
private fun TypeProgressRow(type: SetsTypeProgress, showLine: Boolean, onClick: () -> Unit) {
    val ratio = if (type.total == 0) 0f else type.solved.toFloat() / type.total
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = "${type.name}, ${type.total}문항 중 ${type.solved}문항 풀었음" }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        type.name,
                        modifier = Modifier.weight(1f),
                        style = TraceType.body3,
                        fontWeight = FontWeight.Bold,
                        color = if (type.isWhole) TraceColors.textSecondary else TraceColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        type.unitName,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(TraceColors.divider)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        style = TraceType.micro,
                        fontWeight = FontWeight.Bold,
                        color = TraceColors.textSecondary,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("${type.solved}", style = TraceType.caption2, fontWeight = FontWeight.Bold, color = TraceColors.textPrimary)
                    Text("/${type.total}", style = TraceType.caption2, color = TraceColors.textMuted)
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(TraceColors.divider),
                ) {
                    Box(Modifier.fillMaxWidth(ratio).fillMaxHeight().background(TraceColors.primary))
                }
            }
            Icon(SetsChevron, contentDescription = null, modifier = Modifier.size(16.dp), tint = TraceColors.cloudCover)
        }
        if (showLine) Box(Modifier.fillMaxWidth().height(1.dp).background(TraceColors.divider))
    }
}

/** 학년 칸 바탕. 시안 `#E2DFD9`. */
private val SegmentTrack = Color(0xFFE2DFD9)

/** 고른 대단원 줄 바탕. 시안 `#EEF6FA`. */
private val SelectedRow = Color(0xFFEEF6FA)

/** 꺼진 체크 상자 테두리, 꺼진 버튼. 시안 `#B3AEA9`. */
private val OffBox = Color(0xFFB3AEA9)
private val OffButton = Color(0xFFB3AEA9)

private val SetsCheck: ImageVector = setsLine("SetsCheck", 3.5f) {
    moveTo(5f, 12f); lineTo(10f, 17f); lineTo(19f, 7f)
}

private val SetsChevron: ImageVector = setsLine("SetsChevron", 2f) {
    moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
}

internal fun setsLine(
    name: String,
    width: Float,
    block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    )
}.build()
