package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.domain.KoreaTime
import kr.kotlines.trace.domain.LearningStats
import kr.kotlines.trace.domain.PracticeCounts
import kr.kotlines.trace.domain.ResumePoint
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.TodayPick
import kr.kotlines.trace.domain.UnitShare

/** 홈 화면이 부를 집계. 화면 연결은 #25다. */
class HomeLearningQueries(
    private val records: LearningRecordRepository,
    private val catalog: CatalogQuestionRepository,
    private val now: () -> Long = { epochMillis() },
) {
    suspend fun practiceCounts(): PracticeCounts = LearningStats.counts(records.gradedAtMillis(), now())

    suspend fun unitShares(): List<UnitShare> = LearningStats.unitShares(records.gradedByUnit(), now())

    suspend fun dailyCounts(): List<Int> = LearningStats.dailyCounts(records.gradedAtMillis(), now())

    suspend fun streak(): Int = LearningStats.streak(records.gradedAtMillis(), now())

    suspend fun resume(): ResumePoint? = records.resume()

    suspend fun today(gradeOffset: Int): List<TodayPick> {
        val at = now()
        val ids = catalog.publicQuestions(SubjectCatalog.MATH, null)
            .sortedWith(compareBy({ it.unitId }, { it.number }, { it.id }))
            .map { it.id }
        return LearningStats.todayPicks(
            orderedQuestionIds = ids,
            epochDay = KoreaTime.epochDay(at),
            gradeOffset = gradeOffset,
            solvedQuestionIds = records.solvedQuestionIdsOn(KoreaTime.day(at)),
        )
    }
}
