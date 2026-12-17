package kr.kotlines.trace.ui

import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.Subject

/** 잔디 칸. 푼 문항 수로 나눈다. */
enum class GrassLevel {
    None,
    Low,
    Mid,
    High,
}

data class HomeUnit(
    val subjectId: String,
    val unitId: String,
    val subjectName: String,
    val unitName: String,
    val detail: String? = null,
)

data class TodayProblem(
    val questionId: String,
    val subjectId: String,
    val unitId: String,
    val unitName: String,
    val points: Int,
    val prompt: String,
    val solved: Boolean = false,
)

/**
 * 홈 샘플. 잔디·최근 단원·오늘의 문제는 저장하지 않는다.
 * 단원 검색은 카탈로그 단원 이름만 본다. 단원이 없는 과목은 나오지 않는다.
 */
object HomeBoard {
    const val WEEKS = 8
    const val DAYS = 7

    val weekdayLabels: List<String> = listOf("월", "화", "수", "목", "금", "토", "일")

    fun grassLevel(solvedCount: Int): GrassLevel = when {
        solvedCount <= 0 -> GrassLevel.None
        solvedCount <= 2 -> GrassLevel.Low
        solvedCount <= 4 -> GrassLevel.Mid
        else -> GrassLevel.High
    }

    /** 월요일 시작, 오래된 주가 위. 화면 샘플이라 오늘 날짜와 무관하다. */
    fun sampleGrass(): List<Int> = List(WEEKS * DAYS) { index ->
        val week = index / DAYS
        val day = index % DAYS
        if (day == 6) 0 else (week + day) % 6
    }

    fun recentUnits(subjects: List<Subject>): List<HomeUnit> =
        subjects.flatMap { subject -> subject.toHomeUnits() }

    fun todayProblems(questions: List<Question>, subjects: List<Subject>): List<TodayProblem> {
        val units = subjects.flatMap { it.toHomeUnits() }.associateBy { it.unitId }
        return questions
            .filter { it.kind == QuestionKind.MULTIPLE_CHOICE }
            .mapNotNull { question ->
                val unit = units[question.unitId] ?: return@mapNotNull null
                TodayProblem(
                    questionId = question.id,
                    subjectId = question.subjectId,
                    unitId = question.unitId,
                    unitName = unit.unitName,
                    points = question.points,
                    prompt = question.prompt,
                )
            }
    }

    fun searchUnits(query: String, subjects: List<Subject>): List<HomeUnit> {
        val text = query.trim()
        if (text.isEmpty()) return emptyList()
        return subjects.flatMap { subject ->
            subject.toHomeUnits().filter { it.unitName.contains(text, ignoreCase = true) }
        }
    }

    private fun Subject.toHomeUnits(): List<HomeUnit> = units.map { unit ->
        HomeUnit(
            subjectId = id,
            unitId = unit.id,
            subjectName = name,
            unitName = unit.name,
        )
    }
}
