package kr.kotlines.trace.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kr.kotlines.trace.admin.auth.AdminAuth
import kr.kotlines.trace.admin.auth.AdminAuthResult
import kr.kotlines.trace.admin.auth.NotConnectedAdminAuth
import kr.kotlines.trace.admin.math.MathAutoConvert
import kr.kotlines.trace.ui.TraceColors
import kr.kotlines.trace.ui.TraceTheme

private sealed interface AdminScreen {
    data object Gate : AdminScreen
    data object Problems : AdminScreen
    data class Author(val problemId: String) : AdminScreen
}

/** 관리자 앱 루트. 학생 앱의 TraceApp 과 완전히 분리된 진입점. */
@Composable
fun AdminApp(auth: AdminAuth = NotConnectedAdminAuth) {
    var screen by remember { mutableStateOf<AdminScreen>(AdminScreen.Gate) }
    TraceTheme {
        when (val current = screen) {
            AdminScreen.Gate -> OtpGateScreen(auth, onGranted = { screen = AdminScreen.Problems })
            AdminScreen.Problems -> ProblemListScreen(onOpen = { screen = AdminScreen.Author(it) })
            is AdminScreen.Author -> AuthorScreen(current.problemId, onBack = { screen = AdminScreen.Problems })
        }
    }
}

@Composable
private fun OtpGateScreen(auth: AdminAuth, onGranted: () -> Unit) {
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Trace 관리자", style = MaterialTheme.typography.headlineSmall)
        Text("관리자 계정 OTP 6자리를 입력하세요.", color = TraceColors.textSecondary)
        OutlinedTextField(
            value = code,
            onValueChange = { code = it.filter(Char::isDigit).take(6) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            label = { Text("OTP") },
        )
        error?.let { Text(it, color = TraceColors.wrong) }
        Button(
            enabled = code.length == 6,
            onClick = {
                scope.launch {
                    when (val r = auth.verifyOtp(code)) {
                        AdminAuthResult.Granted -> onGranted()
                        is AdminAuthResult.Denied -> error = r.reason
                    }
                }
            },
        ) { Text("확인") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProblemListScreen(onOpen: (String) -> Unit) {
    // TODO: 서버 /admin/problems 연동. 지금은 파일럿 문항 ID 자리표시.
    val ids = listOf("MATH2-DIFF-0007")
    Scaffold(topBar = { TopAppBar(title = { Text("문항 · 해설 작성") }) }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(ids) { id ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(id) },
                    border = BorderStroke(1.dp, TraceColors.border),
                ) { Text(id, Modifier.padding(16.dp)) }
            }
        }
    }
}

private enum class InputMode { Pen, Keyboard }

/** 해설 작성도구 (디자인 Author 보드). 왼쪽 문제/정답, 오른쪽 풀이 줄 입력. 펜 모드 캔버스는 후속 작업. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthorScreen(problemId: String, onBack: () -> Unit) {
    var mode by remember { mutableStateOf(InputMode.Keyboard) }
    val lines = remember(problemId) { mutableStateListOf<String>() }
    var draft by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(problemId) },
                navigationIcon = { TextButton(onClick = onBack) { Text("뒤로") } },
                actions = {
                    TextButton(onClick = { mode = InputMode.Pen }) { Text(if (mode == InputMode.Pen) "● 펜" else "펜") }
                    TextButton(onClick = { mode = InputMode.Keyboard }) { Text(if (mode == InputMode.Keyboard) "● 키보드" else "키보드") }
                },
            )
        },
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.width(320.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("문제", style = MaterialTheme.typography.titleMedium)
                Text("(문제 본문 · 정답 입력 — 서버 연동 후)", color = TraceColors.textSecondary)
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("풀이", style = MaterialTheme.typography.titleMedium)
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .border(1.dp, TraceColors.border)
                        .background(TraceColors.card)
                        .padding(12.dp),
                ) {
                    if (mode == InputMode.Pen) {
                        Text("펜 캔버스 (후속 작업)", color = TraceColors.textSecondary)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(lines.size) { i -> Text("${i + 1}  ${lines[i]}") }
                        }
                    }
                }
                if (mode == InputMode.Keyboard) {
                    // 외장 키보드 입력 → Enter 로 한 줄 확정. 화면 수식 키보드는 후속 작업.
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("예: f'(x) = 3x2 - 6x, x <= 2") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            if (draft.isNotBlank()) lines += MathAutoConvert.convert(draft.trim())
                            draft = ""
                        }),
                    )
                }
            }
        }
    }
}
