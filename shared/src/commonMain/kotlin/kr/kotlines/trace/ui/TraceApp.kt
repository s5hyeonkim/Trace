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
import androidx.compose.ui.unit.dp
import kr.kotlines.trace.data.InMemoryQuestionRepository
import kr.kotlines.trace.data.InMemoryWrongNoteStore
import kr.kotlines.trace.data.QuestionRepository
import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.data.WrongNoteStore
import kr.kotlines.trace.domain.GradeResult
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.SubjectCatalog

private sealed interface Screen {
    data object SubjectList : Screen
    data class Solve(val subject: Subject) : Screen
    data object WrongNotes : Screen
}

@Composable
fun TraceApp(
    repository: QuestionRepository = remember {
        InMemoryQuestionRepository(
            SampleQuestions.all.filter { it.kind == QuestionKind.MULTIPLE_CHOICE },
        )
    },
    wrongNotes: WrongNoteStore = remember { InMemoryWrongNoteStore() },
) {
    var screen by remember { mutableStateOf<Screen>(Screen.SubjectList) }

    TraceTheme {
        when (val current = screen) {
            Screen.SubjectList -> SubjectListScreen(
                onSubjectClick = { screen = Screen.Solve(it) },
                onWrongNotesClick = { screen = Screen.WrongNotes },
            )
            is Screen.Solve -> SolveScreen(
                subject = current.subject,
                questions = repository.questionsFor(current.subject.id),
                onGraded = wrongNotes::record,
                onBack = { screen = Screen.SubjectList },
            )
            Screen.WrongNotes -> WrongNoteScreen(
                questions = wrongNotes.wrongQuestionIds().mapNotNull(repository::findById),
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
    onBack: () -> Unit,
) {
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
            if (questions.isEmpty()) {
                item { Text("틀린 문항이 없습니다.") }
            } else {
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
            color = TraceColors.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        if (detail.isNotBlank()) Text(detail, color = TraceColors.textPrimary)
    }
}
