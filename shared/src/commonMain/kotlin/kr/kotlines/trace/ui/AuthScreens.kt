package kr.kotlines.trace.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    consent: Boolean,
    onConsentChange: (Boolean) -> Unit,
    onProvider: (AuthProvider) -> Unit,
) {
    Scaffold(containerColor = TraceColors.background) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Trace", style = TraceType.display, color = TraceColors.textPrimary)
            Text(
                "로그인 방법을 고르세요.",
                style = TraceType.body1,
                color = TraceColors.textSecondary,
            )
            Row(
                Modifier.fillMaxWidth().clickable { onConsentChange(!consent) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = consent, onCheckedChange = onConsentChange)
                Column(Modifier.padding(start = 8.dp)) {
                    Text(
                        "개인정보 국외 이전에 선택 동의",
                        style = TraceType.body2,
                        fontWeight = FontWeight.Bold,
                        color = TraceColors.textPrimary,
                    )
                    Text(
                        "동의하지 않아도 다음으로 갈 수 있습니다.",
                        style = TraceType.caption1,
                        color = TraceColors.textSecondary,
                    )
                }
            }
            TraceButton(
                text = "카카오로 계속",
                size = TraceButtonSize.Large,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onProvider(AuthProvider.Kakao) },
            )
            TraceButton(
                text = "Google로 계속",
                size = TraceButtonSize.Large,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onProvider(AuthProvider.Google) },
            )
        }
    }
}

@Composable
fun GradeScreen(
    selected: SchoolGrade?,
    onBack: () -> Unit,
    onSelect: (SchoolGrade) -> Unit,
    onContinue: () -> Unit,
) {
    Scaffold(
        containerColor = TraceColors.background,
        topBar = { TraceTopBar(title = "학년", onBack = onBack) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("고등학교 학년을 고르세요.", style = TraceType.body1, color = TraceColors.textSecondary)
            SchoolGrade.entries.forEach { grade ->
                val chosen = grade == selected
                Row(
                    Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = if (chosen) TraceColors.primary else TraceColors.border,
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable { onSelect(grade) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        grade.label,
                        modifier = Modifier.weight(1f).padding(16.dp),
                        style = TraceType.title3,
                        color = if (chosen) TraceColors.primary else TraceColors.textPrimary,
                    )
                }
            }
            TraceButton(
                text = "다음",
                size = TraceButtonSize.Large,
                modifier = Modifier.fillMaxWidth(),
                enabled = selected != null,
                onClick = onContinue,
            )
        }
    }
}

@Composable
fun ReadyScreen(
    grade: SchoolGrade,
    onBack: () -> Unit,
    onStart: () -> Unit,
) {
    Scaffold(
        containerColor = TraceColors.background,
        topBar = { TraceTopBar(title = "준비 완료", onBack = onBack) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("준비 완료", style = TraceType.title1, color = TraceColors.textPrimary)
            Text(
                "${grade.label}으로 시작합니다.",
                style = TraceType.body1,
                color = TraceColors.textSecondary,
            )
            TraceButton(
                text = "시작하기",
                size = TraceButtonSize.Large,
                modifier = Modifier.fillMaxWidth(),
                onClick = onStart,
            )
        }
    }
}
