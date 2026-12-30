package kr.kotlines.trace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kr.kotlines.trace.domain.usecase.epochMillis

/**
 * 홈. 시안 "홈"(Main)을 따른다.
 * 위에서부터 로고 줄, 누적 카드(이번 주, 4주 단원 막대, 이어서 풀기), 풀이 기록(잔디), 오늘의 문제, Quick 1문제.
 * 오늘의 문제 학년 고르기, AI 관리·알림 버튼 동작은 넘겨받을 때만 붙는다(기본값이면 학년 칩 숨김).
 * [gradeLabel]은 예전 호출과 맞추려고 남겨 둔 것으로, 시안에는 쓰지 않는다.
 */
@OptIn(ExperimentalLayoutApi::class)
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
    now: Long = epochMillis(),
    dailyGrade: SchoolGrade? = null,
    myGrade: SchoolGrade? = null,
    onDailyGrade: ((SchoolGrade) -> Unit)? = null,
    onOpenStore: () -> Unit = {},
    onOpenAlerts: () -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        item { HomeHeader(onOpenStore, onOpenAlerts) }
        item {
            SummaryCard(
                total = total,
                thisWeek = thisWeek,
                mix = HomeLook.unitMix(recentUnits),
                resumeTitle = resumeTitle,
                onResume = onResume,
            )
        }
        item { GrassCard(grass, now, streak) }
        item {
            TodayCard(
                problem = todayProblems.firstOrNull(),
                dateLabel = HomeLook.todayLabel(now),
                dailyGrade = dailyGrade ?: myGrade,
                myGrade = myGrade,
                onDailyGrade = onDailyGrade,
                onOpenProblem = onOpenProblem,
            )
        }
        item { QuickCard(query, searchResults, onOpenUnit) }
    }
}

// 로고 줄

@Composable
private fun HomeHeader(onOpenStore: () -> Unit, onOpenAlerts: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            TraceLogo(size = 28.dp, background = TraceColors.primary, mark = TraceColors.card)
            Spacer(Modifier.width(8.dp))
            Text(
                "Trace",
                style = TraceType.title2,
                color = TraceColors.textPrimary,
                letterSpacing = (-0.6).sp,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            RoundIconButton(HomeIcons.Store, "AI 관리", onOpenStore)
            RoundIconButton(HomeIcons.Bell, "알림", onOpenAlerts)
        }
    }
}

@Composable
private fun RoundIconButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(TraceColors.card)
            .clickable(onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = TraceColors.textPrimary)
    }
}

// 누적 카드

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryCard(
    total: Int,
    thisWeek: Int,
    mix: List<UnitMixPart>,
    resumeTitle: String?,
    onResume: (() -> Unit)?,
) {
    Column(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(TraceColors.primary)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "지금까지 푼 문항",
                modifier = Modifier.weight(1f),
                style = TraceType.caption1,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.9f),
            )
            Text(
                "이번 주 +$thisWeek",
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = TraceType.caption2,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "$total",
                color = Color.White,
                fontFamily = TraceType.display.fontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 40.sp,
                lineHeight = 40.sp,
                letterSpacing = (-1).sp,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "문항",
                modifier = Modifier.padding(bottom = 3.dp),
                style = TraceType.title2,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("최근 4주 푼 단원", style = TraceType.caption2, color = Color.White.copy(alpha = 0.85f))
            if (mix.isEmpty()) {
                Text(
                    "최근 4주에 푼 문항이 없어요",
                    style = TraceType.caption1,
                    color = Color.White.copy(alpha = 0.85f),
                )
            } else {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .semantics {
                            contentDescription = "최근 4주 푼 단원: " +
                                mix.joinToString(", ") { "${it.name} ${percent(it.share)}" }
                        },
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    mix.forEachIndexed { index, part ->
                        Box(
                            Modifier
                                .weight(part.share.toFloat().coerceAtLeast(0.001f))
                                .height(10.dp)
                                .background(mixColor(index, part)),
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    mix.forEachIndexed { index, part ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(mixColor(index, part)))
                            Spacer(Modifier.width(5.dp))
                            Text(part.name, style = TraceType.caption2, color = Color.White, maxLines = 1)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                percent(part.share),
                                style = TraceType.caption2,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
        if (resumeTitle != null && onResume != null) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.22f)))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(TraceColors.card)
                    .clickable(onClick = onResume)
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    resumeTitle,
                    modifier = Modifier.weight(1f),
                    style = TraceType.body2,
                    fontWeight = FontWeight.Bold,
                    color = TraceColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(8.dp))
                Row(
                    Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(TraceColors.primary)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        "이어서 풀기",
                        style = TraceType.body3,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Icon(HomeIcons.Arrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                }
            }
        }
    }
}

/** 시안의 4주 막대 색. 진한 바탕 위에서 서로 구별되는 밝은 색만 쓴다. */
private val MixPalette = listOf(
    TraceColors.goldenMist,
    Color.White,
    Color(0xFFA6CDE5),
    TraceColors.veiledVista,
    TraceColors.wrongFill,
    Color(0xFF5E9CC2),
)

private fun mixColor(index: Int, part: UnitMixPart): Color =
    if (part.isEtc) Color.White.copy(alpha = 0.4f) else MixPalette[index % MixPalette.size]

private fun percent(share: Double): String = "${(share * 100 + 0.5).toInt()}%"

// 풀이 기록

/** 시안의 잔디 단계 색. 0은 빈 칸, 4가 메인 색. */
private val GrassColors = listOf(
    Color(0xFFE9E6E0),
    Color(0xFFC3DEEE),
    TraceColors.chart,
    Color(0xFF4A8DB8),
    TraceColors.primary,
)

private val Cell = 13.dp
private val Gap = 3.dp

@Composable
private fun GrassCard(grass: List<Int>, now: Long, streak: Int) {
    val cells = remember(grass, now) { HomeLook.grassCells(grass, now) }
    var selected by remember(cells) { mutableStateOf<Int?>(null) }
    HomeCard(Modifier.padding(top = 14.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("풀이 기록", Modifier.weight(1f), style = TraceType.title3, color = TraceColors.textPrimary)
            Text(
                "${streak}일 연속",
                style = TraceType.caption1,
                fontWeight = FontWeight.Bold,
                color = TraceColors.primary,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Column(
                Modifier.width(14.dp).padding(top = Cell + Gap),
                verticalArrangement = Arrangement.spacedBy(Gap),
            ) {
                listOf("월", "", "수", "", "금", "", "").forEach { label ->
                    Box(Modifier.height(Cell), contentAlignment = Alignment.CenterStart) {
                        if (label.isNotEmpty()) GrassText(label)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Gap)) {
                    HomeLook.monthLabels(cells).forEach { label ->
                        Box(Modifier.width(Cell).height(Cell)) {
                            if (label.isNotEmpty()) {
                                Box(Modifier.wrapContentWidth(Alignment.Start, unbounded = true)) {
                                    GrassText(label)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Gap)) {
                    cells.chunked(7).forEachIndexed { week, days ->
                        Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
                            days.forEachIndexed { day, cell ->
                                val index = week * 7 + day
                                GrassSquare(
                                    cell = cell,
                                    isSelected = selected == index,
                                    onClick = { selected = index },
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                selected?.let { HomeLook.cellLabel(cells[it]) } ?: "날짜를 누르면 푼 문항 수가 보여요",
                modifier = Modifier.weight(1f),
                style = TraceType.caption2,
                color = TraceColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("적게", style = TraceType.caption2, color = TraceColors.textSecondary)
                GrassColors.forEach { color ->
                    Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(color))
                }
                Text("많이", style = TraceType.caption2, color = TraceColors.textSecondary)
            }
        }
    }
}

@Composable
private fun GrassText(text: String) {
    Text(
        text,
        style = TraceType.micro,
        lineHeight = 13.sp,
        color = TraceColors.textMuted,
        maxLines = 1,
        softWrap = false,
    )
}

@Composable
private fun GrassSquare(cell: GrassCell, isSelected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(3.dp)
    var modifier = Modifier.size(Cell).clip(shape)
    if (!cell.isFuture) {
        modifier = modifier
            .background(GrassColors[cell.step])
            .clickable(onClick = onClick)
            .semantics { contentDescription = HomeLook.cellLabel(cell) }
    }
    if (isSelected) modifier = modifier.border(1.5.dp, TraceColors.textPrimary, shape)
    Box(modifier)
}

// 오늘의 문제

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodayCard(
    problem: TodayProblem?,
    dateLabel: String,
    dailyGrade: SchoolGrade?,
    myGrade: SchoolGrade?,
    onDailyGrade: ((SchoolGrade) -> Unit)?,
    onOpenProblem: (TodayProblem) -> Unit,
) {
    HomeCard(Modifier.padding(top = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                Text("오늘의 문제", style = TraceType.title3, color = TraceColors.textPrimary)
                Spacer(Modifier.width(8.dp))
                Text(
                    dateLabel,
                    modifier = Modifier.padding(bottom = 2.dp),
                    style = TraceType.caption2,
                    color = TraceColors.textSecondary,
                )
            }
            if (dailyGrade != null && onDailyGrade != null) GradePicker(dailyGrade, myGrade, onDailyGrade)
        }
        if (problem == null) {
            Text("오늘의 문제가 아직 없어요", style = TraceType.body3, color = TraceColors.textSecondary)
        } else {
            Text(problem.prompt, style = TraceType.body2, color = TraceColors.textPrimary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                FlowRow(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Tag(problem.unitName)
                    Tag("${problem.points}점")
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TraceColors.textPrimary)
                        .clickable { onOpenProblem(problem) }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (problem.solved) "해설 보기" else "풀어보기",
                        style = TraceType.body2,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun Tag(text: String) {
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

/** 오늘의 문제 학년. 기본은 내 학년이고, 고른 학년은 다음 날 기억하지 않는다. */
@Composable
private fun GradePicker(selected: SchoolGrade, myGrade: SchoolGrade?, onSelect: (SchoolGrade) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .height(32.dp)
                .clip(RoundedCornerShape(999.dp))
                .border(1.dp, TraceColors.border, RoundedCornerShape(999.dp))
                .background(TraceColors.card)
                .clickable { open = true }
                .padding(start = 12.dp, end = 10.dp)
                .semantics { contentDescription = "오늘의 문제 학년 ${selected.label}" },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                selected.label,
                style = TraceType.caption1,
                fontWeight = FontWeight.Bold,
                color = TraceColors.textPrimary,
            )
            Icon(HomeIcons.ChevronDown, contentDescription = null, modifier = Modifier.size(14.dp), tint = TraceColors.textPrimary)
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            containerColor = TraceColors.card,
        ) {
            SchoolGrade.entries.forEach { grade ->
                DropdownMenuItem(
                    text = {
                        Text(
                            grade.label + if (grade == myGrade) " (내 학년)" else "",
                            style = TraceType.body3,
                            fontWeight = if (grade == selected) FontWeight.Bold else FontWeight.Normal,
                            color = TraceColors.textPrimary,
                        )
                    },
                    onClick = {
                        open = false
                        onSelect(grade)
                    },
                )
            }
        }
    }
}

// Quick 1문제

@Composable
private fun QuickCard(query: TextFieldState, results: List<HomeUnit>, onOpenUnit: (HomeUnit) -> Unit) {
    var picked by remember { mutableStateOf<HomeUnit?>(null) }
    val text = query.text.toString()
    val chosen = picked?.takeIf { it.unitName == text }
    val showResults = text.isNotBlank() && chosen == null
    HomeCard(Modifier.padding(top = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(HomeIcons.Bolt, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Unspecified)
            Text("Quick 1문제 풀러가기", style = TraceType.title3, color = TraceColors.textPrimary)
        }
        SearchField(query)
        if (showResults) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, TraceColors.divider, RoundedCornerShape(12.dp)),
            ) {
                if (results.isEmpty()) {
                    Text(
                        "찾는 단원이 없어요",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        style = TraceType.caption1,
                        color = TraceColors.textMuted,
                    )
                } else {
                    results.take(5).forEachIndexed { index, unit ->
                        if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(TraceColors.divider))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clickable {
                                    picked = unit
                                    query.setTextAndPlaceCursorAtEnd(unit.unitName)
                                }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                unit.unitName,
                                modifier = Modifier.weight(1f),
                                style = TraceType.body3,
                                fontWeight = FontWeight.Bold,
                                color = TraceColors.textPrimary,
                            )
                            Text(unit.subjectName, style = TraceType.caption2, color = TraceColors.textMuted)
                        }
                    }
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (chosen != null) TraceColors.primary else QuickOff)
                .clickable(enabled = chosen != null) { chosen?.let(onOpenUnit) },
            contentAlignment = Alignment.Center,
        ) {
            Text("문제 풀러가기", style = TraceType.body2, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
    }
}

/** 단원을 고르기 전 버튼 색. */
private val QuickOff = Color(0xFFB3AEA9)

@Composable
private fun SearchField(query: TextFieldState) {
    val active = query.text.isNotEmpty()
    BasicTextField(
        state = query,
        textStyle = TraceType.body2.copy(color = TraceColors.textPrimary),
        cursorBrush = SolidColor(TraceColors.primary),
        lineLimits = TextFieldLineLimits.SingleLine,
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.5.dp, if (active) TraceColors.primary else TraceColors.border, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp)
            .semantics { contentDescription = "단원 검색" },
        decorator = TextFieldDecorator { inner ->
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Icon(HomeIcons.Search, contentDescription = null, modifier = Modifier.size(18.dp), tint = TraceColors.textMuted)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (!active) {
                        Text("단원 검색 (예: 미분, 수열)", style = TraceType.body2, color = TraceColors.textMuted, maxLines = 1)
                    }
                    inner()
                }
            }
        },
    )
}

// 공통

@Composable
private fun HomeCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(TraceColors.card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/** 홈에서만 쓰는 아이콘. 24 격자, 시안의 선을 그대로 옮겼다. */
private object HomeIcons {
    val Store: ImageVector = line("Store") {
        moveTo(4f, 9f); lineTo(5.5f, 4f); lineTo(18.5f, 4f); lineTo(20f, 9f)
        moveTo(4f, 9f); lineTo(20f, 9f); lineTo(20f, 11f)
        arcToRelative(3f, 3f, 0f, false, true, -5.3f, 1.9f)
        arcTo(3f, 3f, 0f, false, true, 12f, 14f)
        arcToRelative(3f, 3f, 0f, false, true, -2.7f, -1.1f)
        arcTo(3f, 3f, 0f, false, true, 4f, 11f)
        close()
        moveTo(5f, 13.5f); lineTo(5f, 20f); lineTo(19f, 20f); lineTo(19f, 13.5f)
    }

    val Bell: ImageVector = line("Bell") {
        moveTo(6f, 8f)
        arcToRelative(6f, 6f, 0f, false, true, 12f, 0f)
        curveToRelative(0f, 7f, 3f, 9f, 3f, 9f)
        lineTo(3f, 17f)
        reflectiveCurveToRelative(3f, -2f, 3f, -9f)
        moveTo(10.3f, 21f)
        arcToRelative(1.94f, 1.94f, 0f, false, false, 3.4f, 0f)
    }

    val Arrow: ImageVector = line("Arrow", width = 2.4f) {
        moveTo(5f, 12f); lineTo(19f, 12f)
        moveTo(13f, 6f); lineTo(19f, 12f); lineTo(13f, 18f)
    }

    val ChevronDown: ImageVector = line("ChevronDown", width = 2.4f) {
        moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f)
    }

    val Search: ImageVector = line("Search", width = 2f) {
        moveTo(18f, 11f)
        arcToRelative(7f, 7f, 0f, true, true, -14f, 0f)
        arcToRelative(7f, 7f, 0f, true, true, 14f, 0f)
        moveTo(20f, 20f); lineTo(16f, 16f)
    }

    /** 노란 번개, 선은 글자색. */
    val Bolt: ImageVector = ImageVector.Builder(
        name = "Bolt",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = SolidColor(TraceColors.goldenMist),
            stroke = SolidColor(TraceColors.textPrimary),
            strokeLineWidth = 1.6f,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(13f, 2f); lineTo(4f, 14f); lineTo(11f, 14f); lineTo(10f, 22f)
            lineTo(19f, 10f); lineTo(12f, 10f); close()
        }
    }.build()

    private fun line(
        name: String,
        width: Float = 2f,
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
}
