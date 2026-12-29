package kr.kotlines.trace.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.InMemoryQuestionRepository
import kr.kotlines.trace.data.InMemoryWrongNoteStore
import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.data.QuestionRepository
import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.data.StudentProblemStateRepository
import kr.kotlines.trace.data.UserProfileRepository
import kr.kotlines.trace.data.WrongNoteStore
import kr.kotlines.trace.domain.GENERATE_POINTS
import kr.kotlines.trace.domain.GradedAnswerWrite
import kr.kotlines.trace.domain.GradedBy
import kr.kotlines.trace.domain.GradeResult
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.usecase.GenerateBoard
import kr.kotlines.trace.domain.usecase.GenerateStart
import kr.kotlines.trace.domain.usecase.HomeLearningQueries
import kr.kotlines.trace.domain.usecase.LoadGenerateBoard
import kr.kotlines.trace.domain.usecase.StartGenerateSession
import kr.kotlines.trace.domain.usecase.epochMillis

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TraceApp(
    profiles: UserProfileRepository,
    learning: HomeLearningQueries? = null,
    records: LearningRecordRepository? = null,
    catalog: CatalogQuestionRepository? = null,
    states: StudentProblemStateRepository? = null,
    repository: QuestionRepository = remember {
        InMemoryQuestionRepository(
            SampleQuestions.all.filter { it.kind == QuestionKind.MULTIPLE_CHOICE },
        )
    },
    wrongNotes: WrongNoteStore = remember { InMemoryWrongNoteStore() },
) {
    var auth by remember { mutableStateOf(AuthOnboarding()) }
    var profileReady by remember { mutableStateOf(false) }
    var nav by remember { mutableStateOf(TraceNavigation()) }
    var homeSnapshot by remember { mutableStateOf<HomeSnapshot?>(null) }
    var homeReload by remember { mutableStateOf(0) }
    var solveQuestions by remember { mutableStateOf<List<Question>>(emptyList()) }
    var sessionItems by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var generateBoard by remember { mutableStateOf<GenerateBoard?>(null) }
    var selectedUnitIds by remember { mutableStateOf(SubjectCatalog.math.units.map { it.id }.toSet()) }
    var enabledTypeIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedPoints by remember { mutableStateOf(GENERATE_POINTS.toSet()) }
    var generateShortage by remember { mutableStateOf(false) }
    var generateReady by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val homeQuery = rememberTextFieldState()

    LaunchedEffect(profiles) {
        try {
            profiles.current()?.let { auth = it.toAuthOnboarding() }
        } catch (_: Throwable) {
            auth = AuthOnboarding()
        }
        profileReady = true
    }

    val route = nav.route
    LaunchedEffect(route, catalog, records) {
        val solve = route as? TraceRoute.Solve ?: return@LaunchedEffect
        val store = records
        val sessionId = solve.sessionId
        if (sessionId != null && store != null && catalog != null) {
            val items = store.items(sessionId).sortedBy { it.orderNo }
            solveQuestions = items.mapNotNull { catalog.findById(it.questionId) }
            sessionItems = items.associate { it.questionId to it.id }
            return@LaunchedEffect
        }
        val questions = catalog?.publicQuestions(solve.subjectId, solve.unitId)
            ?: repository.questionsFor(solve.subjectId, solve.unitId)
        solveQuestions = questions
        if (store != null && questions.isNotEmpty()) {
            val startedId = store.startSession(
                mode = SessionMode.Practice,
                configJson = "{}",
                questionIds = questions.map { it.id },
                startedAt = epochMillis(),
            )
            sessionItems = store.items(startedId).associate { it.questionId to it.id }
        }
    }

    LaunchedEffect(profileReady, auth.step, nav.tab, route, homeReload, catalog, states) {
        val questions = catalog
        val problemStates = states
        if (!profileReady || auth.step != AuthStep.Done || questions == null || problemStates == null) {
            return@LaunchedEffect
        }
        if (nav.tab != TraceTab.Exam || route !is TraceRoute.Root) return@LaunchedEffect
        val board = try {
            LoadGenerateBoard(questions, problemStates)()
        } catch (_: Throwable) {
            return@LaunchedEffect
        }
        generateBoard = board
        if (!generateReady) {
            enabledTypeIds = board.types.map { it.id }.toSet()
            generateReady = true
        }
    }

    LaunchedEffect(profileReady, auth.step, auth.grade, nav.tab, route, homeReload, learning, catalog) {
        val queries = learning
        val questions = catalog
        if (!profileReady || auth.step != AuthStep.Done || queries == null || questions == null) return@LaunchedEffect
        if (nav.tab != TraceTab.Home || route !is TraceRoute.Root) return@LaunchedEffect
        homeSnapshot = try {
            loadHome(queries, questions, auth.grade?.ordinal ?: 0)
        } catch (_: Throwable) {
            return@LaunchedEffect
        }
    }

    TraceTheme {
        if (!profileReady) {
            Box(Modifier.fillMaxSize().background(TraceColors.background))
            return@TraceTheme
        }
        if (auth.step != AuthStep.Done) {
            BackHandler(enabled = auth.step != AuthStep.Login) { auth = auth.back() }
            when (auth.step) {
                AuthStep.Login -> LoginScreen(
                    ageConfirmed = auth.ageConfirmed,
                    termsAccepted = auth.termsAccepted,
                    privacyAccepted = auth.privacyAccepted,
                    overseasTransferConsent = auth.overseasTransferConsent,
                    onAgeConfirmed = { auth = auth.setAgeConfirmed(it) },
                    onTermsAccepted = { auth = auth.setTermsAccepted(it) },
                    onPrivacyAccepted = { auth = auth.setPrivacyAccepted(it) },
                    onOverseasTransferConsent = { auth = auth.setOverseasTransferConsent(it) },
                    onProvider = { auth = auth.chooseProvider(it) },
                )
                AuthStep.Grade -> GradeScreen(
                    selected = auth.grade,
                    onBack = { auth = auth.back() },
                    onSelect = { auth = auth.chooseGrade(it) },
                    onContinue = { auth = auth.continueFromGrade() },
                )
                AuthStep.Ready -> ReadyScreen(
                    grade = checkNotNull(auth.grade),
                    onBack = { auth = auth.back() },
                    onStart = {
                        scope.launch {
                            val finished = auth.finish()
                            if (finished.step != AuthStep.Done) return@launch
                            profiles.save(finished.toUserProfile(epochMillis()))
                            auth = finished
                        }
                    },
                )
                AuthStep.Done -> Unit
            }
            return@TraceTheme
        }
        BackHandler(enabled = !nav.showsTabBar) { nav = nav.back() }
        Scaffold(
            containerColor = TraceColors.background,
            topBar = {
                if (route is TraceRoute.Solve) {
                    val subject = SubjectCatalog.find(route.subjectId)
                    val unitName = subject?.units?.firstOrNull { it.id == route.unitId }?.name
                    TraceTopBar(
                        title = listOfNotNull(subject?.name, unitName).joinToString(" · ").ifBlank { "풀이" },
                        onBack = { nav = nav.back() },
                    )
                }
            },
            bottomBar = {
                if (nav.showsTabBar) {
                    TraceTabBar(selected = nav.tab, onSelect = { nav = nav.select(it) })
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when {
                    route is TraceRoute.Solve -> SolveScreen(
                        subject = SubjectCatalog.find(route.subjectId),
                        questions = solveQuestions,
                        startQuestionId = route.questionId,
                        onGraded = { result, question ->
                            wrongNotes.record(result)
                            val itemId = sessionItems[result.questionId]
                            val store = records
                            if (store != null && itemId != null) {
                                scope.launch {
                                    val now = epochMillis()
                                    store.recordGradedAnswer(
                                        GradedAnswerWrite(
                                            sessionItemId = itemId,
                                            questionId = result.questionId,
                                            problemTypeId = question.problemTypeId,
                                            choiceNo = if (result.selectedIndex >= 0) result.selectedIndex + 1 else null,
                                            isCorrect = result.isCorrect,
                                            score = if (result.isCorrect) question.points else 0,
                                            gradedBy = GradedBy.Auto,
                                            answeredAt = now,
                                            gradedAt = now,
                                        ),
                                    )
                                    homeReload += 1
                                }
                            }
                        },
                    )
                    nav.tab == TraceTab.Home -> {
                        val snapshot = homeSnapshot
                        if (snapshot == null) {
                            Box(Modifier.fillMaxSize().background(TraceColors.background))
                        } else {
                            HomeScreen(
                                gradeLabel = auth.grade?.label,
                                total = snapshot.total,
                                thisWeek = snapshot.thisWeek,
                                streak = snapshot.streak,
                                grass = snapshot.grass,
                                recentUnits = snapshot.recentUnits,
                                resumeTitle = snapshot.resumeTitle,
                                onResume = snapshot.resumeQuestionId?.let { questionId ->
                                    {
                                        nav = nav.push(
                                            TraceRoute.Solve(
                                                subjectId = snapshot.resumeSubjectId ?: SubjectCatalog.MATH,
                                                unitId = snapshot.resumeUnitId,
                                                questionId = questionId,
                                            ),
                                        )
                                    }
                                },
                                todayProblems = snapshot.todayProblems,
                                query = homeQuery,
                                searchResults = HomeBoard.searchUnits(homeQuery.text.toString(), SubjectCatalog.all),
                                onOpenUnit = { unit ->
                                    nav = nav.push(TraceRoute.Solve(unit.subjectId, unit.unitId))
                                },
                                onOpenProblem = { problem ->
                                    nav = nav.push(
                                        TraceRoute.Solve(problem.subjectId, problem.unitId, problem.questionId),
                                    )
                                },
                            )
                        }
                    }
                    nav.tab == TraceTab.Exam -> {
                        val board = generateBoard
                        if (board == null) {
                            Box(Modifier.fillMaxSize().background(TraceColors.background))
                        } else {
                            GenerateScreen(
                                subject = SubjectCatalog.math,
                                types = board.types,
                                counts = board.counts(selectedUnitIds),
                                selectedUnitIds = selectedUnitIds,
                                enabledTypeIds = enabledTypeIds,
                                selectedPoints = selectedPoints,
                                shortage = generateShortage,
                                onToggleUnit = { unitId ->
                                    generateShortage = false
                                    selectedUnitIds = selectedUnitIds.toggle(unitId)
                                    val unitTypeIds = board.types.filter { it.unitId == unitId }.map { it.id }
                                    if (unitId in selectedUnitIds) {
                                        enabledTypeIds = enabledTypeIds + unitTypeIds
                                    }
                                },
                                onToggleType = { typeId ->
                                    generateShortage = false
                                    enabledTypeIds = enabledTypeIds.toggle(typeId)
                                },
                                onTogglePoints = { points ->
                                    generateShortage = false
                                    selectedPoints = selectedPoints.toggle(points)
                                },
                                onStartPractice = {
                                    startGenerate(
                                        mode = SessionMode.Practice,
                                        catalog = catalog,
                                        states = states,
                                        records = records,
                                        unitIds = selectedUnitIds,
                                        typeIds = enabledTypeIds.intersect(
                                            board.types.filter { it.unitId in selectedUnitIds }.map { it.id }.toSet(),
                                        ),
                                        points = selectedPoints,
                                        scope = scope,
                                        onShortage = { generateShortage = true },
                                        onStarted = { sessionId, firstQuestionId ->
                                            generateShortage = false
                                            nav = nav.push(
                                                TraceRoute.Solve(
                                                    subjectId = SubjectCatalog.MATH,
                                                    questionId = firstQuestionId,
                                                    sessionId = sessionId,
                                                ),
                                            )
                                        },
                                    )
                                },
                                onStartExam = {
                                    startGenerate(
                                        mode = SessionMode.Exam,
                                        catalog = catalog,
                                        states = states,
                                        records = records,
                                        unitIds = selectedUnitIds,
                                        typeIds = enabledTypeIds.intersect(
                                            board.types.filter { it.unitId in selectedUnitIds }.map { it.id }.toSet(),
                                        ),
                                        points = selectedPoints,
                                        scope = scope,
                                        onShortage = { generateShortage = true },
                                        onStarted = { sessionId, firstQuestionId ->
                                            generateShortage = false
                                            nav = nav.push(
                                                TraceRoute.Solve(
                                                    subjectId = SubjectCatalog.MATH,
                                                    questionId = firstQuestionId,
                                                    sessionId = sessionId,
                                                ),
                                            )
                                        },
                                    )
                                },
                            )
                        }
                    }
                    nav.tab == TraceTab.Ai -> TabPlaceholder(TraceTab.Ai.label)
                    nav.tab == TraceTab.WrongNotes -> WrongNoteScreen(
                        questions = wrongNotes.wrongQuestionIds().mapNotNull(repository::findById),
                    )
                    nav.tab == TraceTab.My -> TabPlaceholder(TraceTab.My.label)
                }
            }
        }
    }
}

@Composable
private fun TabPlaceholder(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(title, style = TraceType.title2, color = TraceColors.textSecondary)
    }
}

private fun <T> Set<T>.toggle(value: T): Set<T> = if (value in this) this - value else this + value

private fun startGenerate(
    mode: SessionMode,
    catalog: CatalogQuestionRepository?,
    states: StudentProblemStateRepository?,
    records: LearningRecordRepository?,
    unitIds: Set<String>,
    typeIds: Set<String>,
    points: Set<Int>,
    scope: kotlinx.coroutines.CoroutineScope,
    onShortage: () -> Unit,
    onStarted: (sessionId: String, firstQuestionId: String) -> Unit,
) {
    val questions = catalog ?: return
    val problemStates = states ?: return
    val store = records ?: return
    scope.launch {
        val result = try {
            StartGenerateSession(questions, problemStates, store)(
                mode = mode,
                unitIds = unitIds,
                problemTypeIds = typeIds,
                points = points,
                startedAt = epochMillis(),
            )
        } catch (_: Throwable) {
            return@launch
        }
        when (result) {
            GenerateStart.Shortage -> onShortage()
            GenerateStart.NoSelection -> Unit
            is GenerateStart.Started -> onStarted(result.sessionId, result.questions.first().id)
        }
    }
}

@Composable
private fun SolveScreen(
    subject: Subject?,
    questions: List<Question>,
    startQuestionId: String?,
    onGraded: (GradeResult, Question) -> Unit,
) {
    var index by remember(questions, startQuestionId) {
        mutableStateOf(solveStartIndex(questions, startQuestionId))
    }
    var selected by remember(index) { mutableStateOf<Int?>(null) }
    var result by remember(index) { mutableStateOf<GradeResult?>(null) }
    val question = questions.getOrNull(index)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (subject == null || question == null) {
            Text("풀 문항이 없습니다.", style = TraceType.body1, color = TraceColors.textPrimary)
        } else if (question.kind != QuestionKind.MULTIPLE_CHOICE) {
            Text(question.prompt, style = TraceType.title3, color = TraceColors.textPrimary)
            Text(
                "이 문항은 시험 보기 화면에서 풉니다.",
                style = TraceType.body2,
                color = TraceColors.textSecondary,
            )
            if (index < questions.lastIndex) {
                TraceButton(
                    text = "다음 문항",
                    size = TraceButtonSize.Medium,
                    onClick = { index += 1 },
                )
            }
        } else {
            Text(question.prompt, style = TraceType.title3, color = TraceColors.textPrimary)
            question.choices.forEachIndexed { i, choice ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = result == null) { selected = i },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = selected == i, onClick = null)
                    Text(
                        "${i + 1}. $choice",
                        modifier = Modifier.padding(start = 8.dp),
                        style = TraceType.body1,
                        color = TraceColors.textPrimary,
                    )
                }
            }
            val graded = result
            if (graded == null) {
                TraceButton(
                    text = "채점",
                    enabled = selected != null,
                    size = TraceButtonSize.Large,
                    onClick = {
                        val gradedResult = question.grade(selected!!)
                        result = gradedResult
                        onGraded(gradedResult, question)
                    },
                )
            } else {
                GradeBanner(
                    correct = graded.isCorrect,
                    title = if (graded.isCorrect) "정답" else "오답 (정답: ${graded.correctIndex + 1}번)",
                    detail = question.explanation,
                )
                if (index < questions.lastIndex) {
                    TraceButton(
                        text = "다음 문항",
                        size = TraceButtonSize.Medium,
                        onClick = { index += 1 },
                    )
                }
            }
        }
    }
}

@Composable
private fun WrongNoteScreen(questions: List<Question>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("오답노트", style = TraceType.title2, color = TraceColors.textPrimary) }
        if (questions.isEmpty()) {
            item { Text("틀린 문항이 없습니다.", style = TraceType.body2, color = TraceColors.textSecondary) }
        } else {
            items(questions, key = { it.id }) { question ->
                TraceCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(question.prompt, style = TraceType.body1, color = TraceColors.textPrimary)
                        Text(question.explanation, style = TraceType.body3, color = TraceColors.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun TraceCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    OutlinedCard(
        modifier = modifier,
        colors = CardDefaults.outlinedCardColors(containerColor = TraceColors.card),
        border = BorderStroke(1.dp, TraceColors.border),
        content = content,
    )
}

@Composable
private fun GradeBanner(correct: Boolean, title: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            title,
            modifier = Modifier
                .fillMaxWidth()
                .background(if (correct) TraceColors.correctFill else TraceColors.wrongFill)
                .padding(16.dp),
            style = TraceType.title1,
            color = TraceColors.textPrimary,
        )
        if (detail.isNotBlank()) {
            Text(detail, style = TraceType.body2, color = TraceColors.textPrimary)
        }
    }
}
