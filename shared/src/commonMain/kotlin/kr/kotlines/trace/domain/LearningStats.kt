package kr.kotlines.trace.domain

/** 홈이 읽을 집계. 시각은 한국 표준시다. */
object LearningStats {
    const val TODAY_COUNT: Int = 3

    fun counts(gradedAt: List<Long>, now: Long): PracticeCounts {
        val weekStart = KoreaTime.startOfWeek(now)
        return PracticeCounts(
            total = gradedAt.size,
            thisWeek = gradedAt.count { it in weekStart..now },
        )
    }

    /** 이번 주 포함 월요일 기준 4주. 비율은 그 구간의 채점 문항 수에서 단원이 차지하는 몫이다. */
    fun unitShares(rows: List<UnitGraded>, now: Long): List<UnitShare> {
        val start = KoreaTime.startOfWeek(now) - 3 * 7 * KoreaTime.DAY_MILLIS
        val inWindow = rows.filter { it.gradedAt in start..now }
        val total = inWindow.size
        return inWindow
            .groupBy { it.unitId }
            .entries
            .sortedBy { it.key }
            .map { (unitId, items) ->
                UnitShare(
                    unitId = unitId,
                    count = items.size,
                    ratio = if (total == 0) 0.0 else items.size.toDouble() / total,
                )
            }
    }

    /** 오래된 주가 앞이다. 오늘이 수요일이면 그 주 목·금·토·일은 0이다. */
    fun dailyCounts(gradedAt: List<Long>, now: Long): List<Int> {
        val start = KoreaTime.startOfWeek(now) - (KoreaTime.HOME_WEEKS - 1) * 7 * KoreaTime.DAY_MILLIS
        val counts = IntArray(KoreaTime.HOME_WEEKS * 7)
        for (at in gradedAt) {
            if (at !in start..now) continue
            val index = ((KoreaTime.startOfDay(at) - start) / KoreaTime.DAY_MILLIS).toInt()
            if (index in counts.indices) counts[index]++
        }
        return counts.toList()
    }

    /** 오늘 채점이 없으면 어제까지 이어진 일수를 유지한다. */
    fun streak(gradedAt: List<Long>, now: Long): Int {
        val days = gradedAt.filter { it <= now }.map { KoreaTime.day(it) }.toSet()
        var day = KoreaTime.day(now)
        if (day !in days) day = KoreaTime.previousDay(day)
        var count = 0
        while (day in days) {
            count++
            day = KoreaTime.previousDay(day)
        }
        return count
    }

    fun resume(
        sessions: List<ExamSession>,
        itemsBySession: Map<String, List<SessionItem>>,
        answeredItemIds: Set<String>,
    ): ResumePoint? {
        val session = sessions
            .filter { it.status == SessionStatus.InProgress }
            .maxByOrNull { it.startedAt }
            ?: return null
        val next = itemsBySession[session.id]
            .orEmpty()
            .sortedBy { it.orderNo }
            .firstOrNull { it.id !in answeredItemIds }
        return ResumePoint(session.id, next?.questionId)
    }

    /** 요청한 유형 순서대로. 다 풀었거나 문항이 없어도 0으로 남긴다. */
    fun unsolvedByType(
        questions: List<QuestionTypeRef>,
        attemptedQuestionIds: Set<String>,
        problemTypeIds: List<String>,
    ): List<TypeUnsolvedCount> =
        problemTypeIds.distinct().map { typeId ->
            TypeUnsolvedCount(
                problemTypeId = typeId,
                count = questions.count { it.problemTypeId == typeId && it.questionId !in attemptedQuestionIds },
            )
        }

    /**
     * 같은 날짜와 학년 오프셋은 항상 같은 문항이다.
     * 학년 오프셋은 [kr.kotlines.trace.ui.SchoolGrade] 선언 순서다.
     */
    fun todayPicks(
        orderedQuestionIds: List<String>,
        epochDay: Long,
        gradeOffset: Int,
        solvedQuestionIds: Set<String>,
        count: Int = TODAY_COUNT,
    ): List<TodayPick> {
        if (orderedQuestionIds.isEmpty()) return emptyList()
        val start = (epochDay + gradeOffset).mod(orderedQuestionIds.size.toLong()).toInt()
        val take = minOf(count, orderedQuestionIds.size)
        return List(take) { step ->
            val questionId = orderedQuestionIds[(start + step) % orderedQuestionIds.size]
            TodayPick(questionId, solved = questionId in solvedQuestionIds)
        }
    }
}
