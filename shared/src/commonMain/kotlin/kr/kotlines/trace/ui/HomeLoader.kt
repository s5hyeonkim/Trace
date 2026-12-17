package kr.kotlines.trace.ui

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.usecase.HomeLearningQueries
import kotlin.math.roundToInt

data class HomeSnapshot(
    val total: Int,
    val thisWeek: Int,
    val streak: Int,
    val grass: List<Int>,
    val recentUnits: List<HomeUnit>,
    val resumeSubjectId: String?,
    val resumeUnitId: String?,
    val resumeQuestionId: String?,
    val resumeTitle: String?,
    val todayProblems: List<TodayProblem>,
)

suspend fun loadHome(
    learning: HomeLearningQueries,
    catalog: CatalogQuestionRepository,
    gradeOffset: Int,
): HomeSnapshot {
    val counts = learning.practiceCounts()
    val units = SubjectCatalog.all.flatMap { subject ->
        subject.units.map { unit ->
            unit.id to HomeUnit(subject.id, unit.id, subject.name, unit.name)
        }
    }.toMap()
    val recent = learning.unitShares().mapNotNull { share ->
        val unit = units[share.unitId] ?: return@mapNotNull null
        unit.copy(detail = "${share.count}문항 · ${(share.ratio * 100).roundToInt()}%")
    }
    val questions = catalog.publicQuestions(SubjectCatalog.MATH, null).associateBy { it.id }
    val today = learning.today(gradeOffset).mapNotNull { pick ->
        val question = questions[pick.questionId] ?: catalog.findById(pick.questionId) ?: return@mapNotNull null
        val unit = units[question.unitId]
        TodayProblem(
            questionId = question.id,
            subjectId = question.subjectId,
            unitId = question.unitId,
            unitName = unit?.unitName ?: question.unitId,
            points = question.points,
            prompt = question.prompt,
            solved = pick.solved,
        )
    }
    val resume = learning.resume()
    val nextId = resume?.nextQuestionId
    val nextQuestion = nextId?.let { questions[it] ?: catalog.findById(it) }
    return HomeSnapshot(
        total = counts.total,
        thisWeek = counts.thisWeek,
        streak = learning.streak(),
        grass = learning.dailyCounts(),
        recentUnits = recent,
        resumeSubjectId = nextQuestion?.subjectId,
        resumeUnitId = nextQuestion?.unitId,
        resumeQuestionId = nextId,
        resumeTitle = nextQuestion?.prompt,
        todayProblems = today,
    )
}
