package kr.kotlines.trace.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    gradeLabel: String?,
    total: Int,
    thisWeek: Int,
    streak: Int,
    grass: List<Int>,
    recentUnits: List<HomeUnit>,
    resumeTitle: String?,
    onResume: (() -> Unit)?,
    todayProblems: List<TodayProblem>,
    query: TextFieldState,
    searchResults: List<HomeUnit>,
    onOpenUnit: (HomeUnit) -> Unit,
    onOpenProblem: (TodayProblem) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
    ) {
        item {
            Text("홈", style = TraceType.title2, color = TraceColors.textPrimary)
            if (gradeLabel != null) {
                Text(gradeLabel, style = TraceType.body3, color = TraceColors.textSecondary)
            }
        }
        item {
            SectionTitle("잔디")
            Text(
                "누적 $total · 이번 주 $thisWeek · 연속 ${streak}일",
                style = TraceType.caption1,
                color = TraceColors.textSecondary,
            )
            Text(
                "최근 ${grass.size / HomeBoard.DAYS}주 · 월요일부터",
                style = TraceType.caption2,
                color = TraceColors.textMuted,
            )
            GrassGrid(grass, Modifier.padding(top = 8.dp))
            GrassLegend(Modifier.padding(top = 8.dp))
        }
        if (resumeTitle != null && onResume != null) {
            item { SectionTitle("이어서 풀기") }
            item {
                HomeCard(onResume) {
                    Text(
                        resumeTitle,
                        style = TraceType.body1,
                        color = TraceColors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        item { SectionTitle("최근 단원") }
        if (recentUnits.isEmpty()) {
            item { EmptyLine("최근 단원이 없습니다.") }
        } else {
            items(recentUnits, key = { "recent-${it.unitId}" }) { unit ->
                UnitCard(unit, onClick = { onOpenUnit(unit) })
            }
        }
        item { SectionTitle("오늘의 문제") }
        if (todayProblems.isEmpty()) {
            item { EmptyLine("오늘의 문제가 없습니다.") }
        } else {
            items(todayProblems, key = { it.questionId }) { problem ->
                ProblemCard(problem, onClick = { onOpenProblem(problem) })
            }
        }
        item {
            SectionTitle("단원 검색")
            SearchField(query)
        }
        if (query.text.isNotBlank() && searchResults.isEmpty()) {
            item { EmptyLine("해당하는 단원이 없습니다.") }
        } else {
            items(searchResults, key = { "search-${it.unitId}" }) { unit ->
                UnitCard(unit, onClick = { onOpenUnit(unit) })
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = TraceType.title3, color = TraceColors.textPrimary)
}

@Composable
private fun EmptyLine(text: String) {
    Text(text, style = TraceType.body3, color = TraceColors.textSecondary)
}

@Composable
private fun GrassGrid(counts: List<Int>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            HomeBoard.weekdayLabels.forEach { label ->
                Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    Text(
                        label,
                        style = TraceType.micro,
                        color = TraceColors.textMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        counts.chunked(HomeBoard.DAYS).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                week.forEach { count ->
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(grassColor(HomeBoard.grassLevel(count))),
                    )
                }
            }
        }
    }
}

@Composable
private fun GrassLegend(modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        LegendItem(GrassLevel.None, "없음")
        LegendItem(GrassLevel.Low, "조금")
        LegendItem(GrassLevel.Mid, "보통")
        LegendItem(GrassLevel.High, "많음")
    }
}

@Composable
private fun LegendItem(level: GrassLevel, label: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(grassColor(level)),
        )
        Text(label, style = TraceType.micro, color = TraceColors.textMuted)
    }
}

private fun grassColor(level: GrassLevel) = when (level) {
    GrassLevel.None -> TraceColors.border
    GrassLevel.Low -> TraceColors.primarySoft
    GrassLevel.Mid -> TraceColors.chart
    GrassLevel.High -> TraceColors.primary
}

@Composable
private fun SearchField(query: TextFieldState) {
    BasicTextField(
        state = query,
        textStyle = TraceType.body2.copy(color = TraceColors.textPrimary),
        cursorBrush = SolidColor(TraceColors.primary),
        lineLimits = TextFieldLineLimits.SingleLine,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, TraceColors.border, RoundedCornerShape(12.dp))
            .background(TraceColors.card)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        decorator = TextFieldDecorator { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (query.text.isEmpty()) {
                    Text("단원 이름", style = TraceType.body2, color = TraceColors.textMuted)
                }
                inner()
            }
        },
    )
}

@Composable
private fun UnitCard(unit: HomeUnit, onClick: () -> Unit) {
    HomeCard(onClick) {
        Text(unit.unitName, style = TraceType.title3, color = TraceColors.textPrimary)
        Text(
            unit.detail ?: unit.subjectName,
            style = TraceType.body3,
            color = TraceColors.textSecondary,
        )
    }
}

@Composable
private fun ProblemCard(problem: TodayProblem, onClick: () -> Unit) {
    HomeCard(onClick) {
        Text(
            problem.prompt,
            style = TraceType.body1,
            color = TraceColors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            "${problem.unitName} · ${problem.points}점" + if (problem.solved) " · 풀었어요" else "",
            style = TraceType.caption1,
            color = TraceColors.textSecondary,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun HomeCard(onClick: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = TraceColors.card),
        border = BorderStroke(1.dp, TraceColors.border),
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = content,
        )
    }
}
