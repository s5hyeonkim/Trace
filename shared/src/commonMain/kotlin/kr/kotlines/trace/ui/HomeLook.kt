package kr.kotlines.trace.ui

import kr.kotlines.trace.domain.KoreaTime

/** 최근 4주 단원 막대의 한 칸. [share]는 0~1. */
data class UnitMixPart(
    val name: String,
    val count: Int,
    val share: Double,
    val isEtc: Boolean = false,
)

/** 잔디 한 칸. [step]은 0(안 풂)~4(많이), 오늘 뒤 날짜는 [isFuture]. */
data class GrassCell(
    val count: Int,
    val step: Int,
    val month: Int,
    val day: Int,
    val isFuture: Boolean,
)

/** 홈 시안(Main)의 표시 규칙. 저장이나 계산은 [kr.kotlines.trace.domain.LearningStats]에 있다. */
object HomeLook {
    const val MAX_MAIN_UNITS: Int = 6
    const val ETC_LIMIT: Int = 10
    const val ETC_NAME: String = "기타"

    /** 0 · 1~3 · 4~7 · 8~11 · 12 이상. */
    fun grassStep(count: Int): Int = when {
        count <= 0 -> 0
        count < 4 -> 1
        count < 8 -> 2
        count < 12 -> 3
        else -> 4
    }

    /**
     * 많이 푼 단원부터. 단원이 6개를 넘으면 10문항 이하 단원은 "기타"로 묶고,
     * 기타는 크기와 상관없이 맨 뒤에 둔다.
     */
    /**
     * 최근 4주에 채점한 문항 수. 지금은 [HomeUnit.detail]("58문항 · 34%")의 앞 숫자를 읽는다.
     * 기능 쪽에서 `HomeUnit`에 수를 따로 주면 그 값으로 바꾼다.
     */
    fun countOf(unit: HomeUnit): Int = unit.detail?.substringBefore("문항")?.trim()?.toIntOrNull() ?: 0

    fun unitMix(units: List<HomeUnit>): List<UnitMixPart> {
        val counted = units.map { it to countOf(it) }.filter { it.second > 0 }
        val total = counted.sumOf { it.second }
        if (total == 0) return emptyList()
        val grouping = counted.size > MAX_MAIN_UNITS
        val main = (if (grouping) counted.filter { it.second > ETC_LIMIT } else counted)
            .sortedByDescending { it.second }
            .map { (unit, n) -> UnitMixPart(unit.unitName, n, n.toDouble() / total) }
        val etc = if (grouping) counted.filter { it.second <= ETC_LIMIT }.sumOf { it.second } else 0
        return if (etc > 0) main + UnitMixPart(ETC_NAME, etc, etc.toDouble() / total, isEtc = true) else main
    }

    /**
     * [counts]는 오래된 주부터, 주마다 월요일부터 7칸이다([kr.kotlines.trace.domain.LearningStats.dailyCounts]).
     * 첫 칸의 날짜는 [now]가 속한 주 월요일에서 (주 수 - 1)주 전이다.
     */
    fun grassCells(counts: List<Int>, now: Long): List<GrassCell> {
        val weeks = counts.size / 7
        val start = KoreaTime.startOfWeek(now) - (weeks - 1) * 7 * KoreaTime.DAY_MILLIS
        val todayIndex = (weeks - 1) * 7 + KoreaTime.mondayIndex(now)
        return counts.mapIndexed { index, count ->
            val label = KoreaTime.day(start + index * KoreaTime.DAY_MILLIS)
            GrassCell(
                count = count,
                step = grassStep(count),
                month = label.substring(5, 7).toInt(),
                day = label.substring(8, 10).toInt(),
                isFuture = index > todayIndex,
            )
        }
    }

    /** 주마다 그 주에 1일이 있으면 "n월", 없으면 빈칸. */
    fun monthLabels(cells: List<GrassCell>): List<String> =
        cells.chunked(7).map { week -> week.firstOrNull { it.day == 1 }?.let { "${it.month}월" } ?: "" }

    fun cellLabel(cell: GrassCell): String = "${cell.month}월 ${cell.day}일에 ${cell.count}문항 풀었어요"

    fun todayLabel(now: Long): String {
        val label = KoreaTime.day(now)
        return "${label.substring(5, 7).toInt()}월 ${label.substring(8, 10).toInt()}일"
    }
}
