package kr.kotlines.trace.ui

import kr.kotlines.trace.domain.Question

/** 하단 탭. AI는 plan이 없어도 항상 있다. */
enum class TraceTab(val label: String) {
    Home("홈"),
    Exam("시험지"),
    Ai("AI"),
    WrongNotes("오답노트"),
    My("마이"),
}

/** 탭 안의 화면. 루트가 아니면 탭 바를 숨긴다. */
sealed interface TraceRoute {
    data object Root : TraceRoute

    /**
     * 단원이나 문항을 지정하면 그 풀이부터 연다. 없으면 과목 전체의 첫 문항이다.
     * [sessionId]가 있으면 이미 시작한 연습·시험 보기 세션의 문항만 연다.
     */
    data class Solve(
        val subjectId: String,
        val unitId: String? = null,
        val questionId: String? = null,
        val sessionId: String? = null,
    ) : TraceRoute
}

fun solveStartIndex(questions: List<Question>, questionId: String?): Int {
    if (questionId == null) return 0
    val index = questions.indexOfFirst { it.id == questionId }
    return if (index < 0) 0 else index
}

/**
 * 탭마다 스택을 둔다.
 * 다른 탭으로 갔다가 돌아오면 그 탭의 화면이 남아 있고, 뒤로가기는 현재 탭만 한 칸 올린다.
 */
data class TraceNavigation(
    val tab: TraceTab = TraceTab.Home,
    val stacks: Map<TraceTab, List<TraceRoute>> = TraceTab.entries.associateWith { listOf(TraceRoute.Root) },
) {
    val route: TraceRoute get() = stacks.getValue(tab).last()
    val showsTabBar: Boolean get() = route is TraceRoute.Root

    fun select(tab: TraceTab): TraceNavigation = copy(tab = tab)

    fun push(route: TraceRoute): TraceNavigation {
        val stack = stacks.getValue(tab)
        return copy(stacks = stacks + (tab to (stack + route)))
    }

    fun back(): TraceNavigation {
        val stack = stacks.getValue(tab)
        if (stack.size <= 1) return this
        return copy(stacks = stacks + (tab to stack.dropLast(1)))
    }
}
