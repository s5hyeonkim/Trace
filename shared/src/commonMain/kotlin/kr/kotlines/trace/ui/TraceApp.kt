package kr.kotlines.trace.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import kr.kotlines.trace.ads.AdProvider
import kr.kotlines.trace.ads.NoOpAdProvider
import kr.kotlines.trace.data.ExamRefRepository
import kr.kotlines.trace.data.ExamSession
import kr.kotlines.trace.data.InMemoryExamRefRepository
import kr.kotlines.trace.data.InMemoryQuestionRepository
import kr.kotlines.trace.data.InMemoryWrongNoteStore
import kr.kotlines.trace.data.QuestionRepository
import kr.kotlines.trace.data.SampleExamRefs
import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.data.WrongNoteStore
import kr.kotlines.trace.domain.ExamGradeOutcome
import kr.kotlines.trace.domain.ExamQuestionRef
import kr.kotlines.trace.domain.GradeResult
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.SubjectCatalog

private sealed interface Screen {
    data object SubjectList : Screen
    data class Solve(val subject: Subject) : Screen
    data object WrongNotes : Screen
    data object ExamSessions : Screen
    data class ExamQuestions(val session: ExamSession) : Screen
    data class ExamSolve(val ref: ExamQuestionRef, val from: ExamSession) : Screen
}

@Composable
fun TraceApp(
    repository: QuestionRepository = remember { InMemoryQuestionRepository(SampleQuestions.all) },
    examRefs: ExamRefRepository = remember { InMemoryExamRefRepository(SampleExamRefs.all) },
    wrongNotes: WrongNoteStore = remember { InMemoryWrongNoteStore() },
    ads: AdProvider = NoOpAdProvider,
) {
    var screen by remember { mutableStateOf<Screen>(Screen.SubjectList) }

    TraceTheme {
        when (val current = screen) {
            Screen.SubjectList -> SubjectListScreen(
                onSubjectClick = { screen = Screen.Solve(it) },
                onWrongNotesClick = { screen = Screen.WrongNotes },
                onExamClick = { screen = Screen.ExamSessions },
            )
            Screen.ExamSessions -> ExamSessionScreen(
                sessions = examRefs.sessions(),
                onSessionClick = { screen = Screen.ExamQuestions(it) },
                onBack = { screen = Screen.SubjectList },
            )
            is Screen.ExamQuestions -> ExamQuestionListScreen(
                session = current.session,
                refs = examRefs.refsIn(current.session, SubjectCatalog.MATH),
                onQuestionClick = { screen = Screen.ExamSolve(it, current.session) },
                onBack = { screen = Screen.ExamSessions },
            )
            is Screen.ExamSolve -> ExamSolveScreen(
                ref = current.ref,
                onGraded = wrongNotes::record,
                onBack = { screen = Screen.ExamQuestions(current.from) },
            )
            is Screen.Solve -> SolveScreen(
                subject = current.subject,
                questions = repository.questionsFor(current.subject.id),
                onGraded = wrongNotes::record,
                onBack = { screen = Screen.SubjectList },
            )
            Screen.WrongNotes -> WrongNoteScreen(
                questions = wrongNotes.wrongQuestionIds().mapNotNull(repository::findById),
                examRefs = wrongNotes.wrongQuestionIds().mapNotNull(examRefs::findById),
                onBack = { screen = Screen.SubjectList },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectListScreen(
    onSubjectClick: (Subject) -> Unit,
    onWrongNotesClick: () -> Unit,
    onExamClick: () -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Trace") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(SubjectCatalog.all, key = { it.id }) { subject ->
                TraceCard(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = subject.isAvailable) {
                        onSubjectClick(subject)
                    },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(subject.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            if (subject.isAvailable) subject.units.joinToString(" · ") { it.name } else "준비 중",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            item { TextButton(onClick = onExamClick) { Text("평가원 기출 풀이") } }
            item { TextButton(onClick = onWrongNotesClick) { Text("오답노트") } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SolveScreen(
    subject: Subject,
    questions: List<Question>,
    onGraded: (GradeResult) -> Unit,
    onBack: () -> Unit,
) {
    var index by remember { mutableStateOf(0) }
    var selected by remember(index) { mutableStateOf<Int?>(null) }
    var result by remember(index) { mutableStateOf<GradeResult?>(null) }
    val question = questions.getOrNull(index)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(subject.name) },
                navigationIcon = { TextButton(onClick = onBack) { Text("뒤로") } },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (question == null) {
                Text("풀 문항이 없습니다.")
            } else {
                Text(question.prompt, style = MaterialTheme.typography.titleMedium)
                question.choices.forEachIndexed { i, choice ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable(enabled = result == null) { selected = i },
                    ) {
                        RadioButton(selected = selected == i, onClick = null)
                        Text("${i + 1}. $choice", modifier = Modifier.padding(start = 8.dp))
                    }
                }
                val graded = result
                if (graded == null) {
                    Button(
                        enabled = selected != null,
                        onClick = {
                            val r = question.grade(selected!!)
                            result = r
                            onGraded(r)
                        },
                    ) { Text("채점") }
                } else {
                    GradeBanner(
                        correct = graded.isCorrect,
                        title = if (graded.isCorrect) "정답" else "오답 (정답: ${graded.correctIndex + 1}번)",
                        detail = question.explanation,
                    )
                    if (index < questions.lastIndex) {
                        Button(onClick = { index += 1 }) { Text("다음 문항") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WrongNoteScreen(
    questions: List<Question>,
    examRefs: List<ExamQuestionRef>,
    onBack: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("오답노트") },
                navigationIcon = { TextButton(onClick = onBack) { Text("뒤로") } },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (questions.isEmpty() && examRefs.isEmpty()) {
                item { Text("틀린 문항이 없습니다.") }
            } else {
                items(examRefs, key = { it.id }) { ref ->
                    TraceCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(ref.title)
                            Text(ref.explanation, style = MaterialTheme.typography.bodySmall)
                            ref.officialUrl?.let { url ->
                                TextButton(onClick = { uriHandler.openUri(url) }) { Text("공식 원문 열기") }
                            }
                        }
                    }
                }
                items(questions, key = { it.id }) { q ->
                    TraceCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(q.prompt)
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamSessionScreen(
    sessions: List<ExamSession>,
    onSessionClick: (ExamSession) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("평가원 기출 풀이") },
                navigationIcon = { TextButton(onClick = onBack) { Text("뒤로") } },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (sessions.isEmpty()) item { Text("등록된 회차가 없습니다.") }
            items(sessions, key = { "${it.year}-${it.examType}" }) { session ->
                TraceCard(Modifier.fillMaxWidth().clickable { onSessionClick(session) }) {
                    Text(session.label, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamQuestionListScreen(
    session: ExamSession,
    refs: List<ExamQuestionRef>,
    onQuestionClick: (ExamQuestionRef) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(session.label) },
                navigationIcon = { TextButton(onClick = onBack) { Text("뒤로") } },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (refs.isEmpty()) item { Text("등록된 문항이 없습니다.") }
            items(refs, key = { it.id }) { ref ->
                TraceCard(Modifier.fillMaxWidth().clickable { onQuestionClick(ref) }) {
                    Text("${ref.number}번", Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

private const val EXAM_CHOICE_COUNT = 5

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamSolveScreen(
    ref: ExamQuestionRef,
    onGraded: (GradeResult) -> Unit,
    onBack: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    var selected by remember(ref.id) { mutableStateOf<Int?>(null) }
    var outcome by remember(ref.id) { mutableStateOf<ExamGradeOutcome?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ref.title) },
                navigationIcon = { TextButton(onClick = onBack) { Text("뒤로") } },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val url = ref.officialUrl
            if (url != null) {
                Button(onClick = { uriHandler.openUri(url) }) { Text("공식 원문 열기 (외부 브라우저)") }
            } else {
                Text("공식 원문 URL 미등록", style = MaterialTheme.typography.bodyMedium)
            }
            Text("정답 번호를 선택하세요.", style = MaterialTheme.typography.titleMedium)
            for (n in 1..EXAM_CHOICE_COUNT) {
                Row(Modifier.fillMaxWidth().clickable(enabled = outcome == null) { selected = n }) {
                    RadioButton(selected = selected == n, onClick = null)
                    Text("$n", Modifier.padding(start = 8.dp))
                }
            }
            when (val current = outcome) {
                null -> Button(
                    enabled = selected != null,
                    onClick = {
                        val result = ref.grade(selected!!)
                        outcome = result
                        if (result is ExamGradeOutcome.Graded) onGraded(result.result)
                    },
                ) { Text("채점") }
                ExamGradeOutcome.AnswerNotEntered -> Text("정답 미입력 상태라 채점할 수 없습니다.")
                is ExamGradeOutcome.Graded -> {
                    val r = current.result
                    GradeBanner(
                        correct = r.isCorrect,
                        title = if (r.isCorrect) "정답" else "오답 (정답: ${r.correctIndex + 1}번)",
                        detail = ref.explanation.ifBlank { "자체 해설 미작성" },
                    )
                    if (!r.isCorrect) Text("오답노트에 저장되었습니다.", style = MaterialTheme.typography.bodySmall)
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
        colors = CardDefaults.outlinedCardColors(containerColor = TraceColors.surface),
        border = BorderStroke(1.dp, TraceColors.line),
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
                .background(if (correct) TraceColors.mist else TraceColors.brandWash)
                .padding(16.dp),
            color = TraceColors.ink,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        if (detail.isNotBlank()) Text(detail, color = TraceColors.ink)
    }
}
