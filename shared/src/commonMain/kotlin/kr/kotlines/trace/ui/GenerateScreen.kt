package kr.kotlines.trace.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kr.kotlines.trace.domain.GENERATE_POINTS
import kr.kotlines.trace.domain.ProblemType
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.TypeGenerateCount
import kr.kotlines.trace.domain.canStartGenerate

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
) {
    val countByType = counts.associateBy { it.problemTypeId }
    val visibleTypes = types.filter { it.unitId in selectedUnitIds }
    val canStart = canStartGenerate(enabledTypeIds.intersect(visibleTypes.map { it.id }.toSet()), selectedUnitIds, selectedPoints)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
    ) {
        item {
            Text("문제 뽑기", style = TraceType.title2, color = TraceColors.textPrimary)
            Text(
                "대단원과 유형, 배점을 고르면 안 푼 문항만 뽑습니다.",
                style = TraceType.body3,
                color = TraceColors.textSecondary,
            )
        }
        item { Text("대단원", style = TraceType.title3, color = TraceColors.textPrimary) }
        subject.courses.forEach { course ->
            item {
                Text(course.name, style = TraceType.body3, color = TraceColors.textSecondary)
            }
            items(course.units, key = { it.id }) { unit ->
                GenerateCheckRow(
                    checked = unit.id in selectedUnitIds,
                    title = unit.name,
                    detail = null,
                    onToggle = { onToggleUnit(unit.id) },
                )
            }
        }
        item { Text("유형", style = TraceType.title3, color = TraceColors.textPrimary) }
        if (selectedUnitIds.isEmpty()) {
            item {
                Text("대단원을 고르면 유형이 나옵니다.", style = TraceType.body2, color = TraceColors.textSecondary)
            }
        } else if (visibleTypes.isEmpty()) {
            item {
                Text("고른 대단원에 유형이 아직 없습니다.", style = TraceType.body2, color = TraceColors.textSecondary)
            }
        } else {
            items(visibleTypes, key = { it.id }) { type ->
                val count = countByType[type.id]
                GenerateCheckRow(
                    checked = type.id in enabledTypeIds,
                    title = type.name,
                    detail = "${count?.total ?: 0}문항 · 안 푼 ${count?.unsolved ?: 0}",
                    onToggle = { onToggleType(type.id) },
                )
            }
        }
        item { Text("난이도", style = TraceType.title3, color = TraceColors.textPrimary) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GENERATE_POINTS.forEach { points ->
                    GenerateCheckRow(
                        checked = points in selectedPoints,
                        title = "${points}점",
                        detail = null,
                        onToggle = { onTogglePoints(points) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (shortage) {
            item {
                Text(
                    kr.kotlines.trace.domain.GENERATE_SHORTAGE,
                    style = TraceType.body2,
                    color = TraceColors.warning,
                )
            }
        }
        item {
            TraceButton(
                text = "연습 시작",
                enabled = canStart,
                size = TraceButtonSize.Large,
                modifier = Modifier.fillMaxWidth(),
                onClick = onStartPractice,
            )
        }
        item {
            TraceButton(
                text = "시험 보기 시작",
                enabled = canStart,
                size = TraceButtonSize.Large,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                onClick = onStartExam,
            )
        }
    }
}

@Composable
private fun GenerateCheckRow(
    checked: Boolean,
    title: String,
    detail: String?,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth().clickable(onClick = onToggle),
        colors = CardDefaults.outlinedCardColors(containerColor = TraceColors.card),
        border = BorderStroke(1.dp, TraceColors.border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = checked, onCheckedChange = null)
            Column(Modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp)) {
                Text(title, style = TraceType.body1, color = TraceColors.textPrimary)
                if (detail != null) {
                    Text(detail, style = TraceType.caption1, color = TraceColors.textSecondary)
                }
            }
        }
    }
}
