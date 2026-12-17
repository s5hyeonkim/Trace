package kr.kotlines.trace.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    ageConfirmed: Boolean,
    termsAccepted: Boolean,
    overseasTransferConsent: Boolean,
    onAgeConfirmed: (Boolean) -> Unit,
    onTermsAccepted: (Boolean) -> Unit,
    onOverseasTransferConsent: (Boolean) -> Unit,
    onProvider: (AuthProvider) -> Unit,
) {
    val canLogin = ageConfirmed && termsAccepted
    Scaffold(containerColor = TraceColors.background) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Trace", style = TraceType.display, color = TraceColors.textPrimary)
            Text(
                "Trace는 만 14세 이상만 가입할 수 있어요",
                style = TraceType.body1,
                color = TraceColors.textPrimary,
            )
            ConsentRow("만 14세 이상", ageConfirmed, onAgeConfirmed)
            ConsentRow("이용약관과 개인정보 처리방침 동의", termsAccepted, onTermsAccepted)
            ConsentRow("AI 기능을 위한 개인정보 국외 이전 동의 (선택)", overseasTransferConsent, onOverseasTransferConsent)
            SignInButton(
                text = "카카오로 계속",
                container = TraceColors.kakaoYellow,
                content = TraceColors.kakaoLabel,
                enabled = canLogin,
                onClick = { onProvider(AuthProvider.Kakao) },
            )
            SignInButton(
                text = "Google로 계속",
                container = TraceColors.googleFill,
                content = TraceColors.googleLabel,
                border = TraceColors.googleBorder,
                enabled = canLogin,
                onClick = { onProvider(AuthProvider.Google) },
            )
            SignInButton(
                text = "Apple로 계속",
                container = TraceColors.appleBlack,
                content = TraceColors.appleLabel,
                enabled = canLogin,
                onClick = { onProvider(AuthProvider.Apple) },
            )
        }
    }
}

@Composable
private fun ConsentRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Text(
            label,
            modifier = Modifier.padding(start = 8.dp),
            style = TraceType.body2,
            fontWeight = FontWeight.Bold,
            color = TraceColors.textPrimary,
        )
    }
}

@Composable
private fun SignInButton(
    text: String,
    container: Color,
    content: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    border: Color? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = TraceButtonSize.Large.height.dp),
        shape = RoundedCornerShape(TraceButtonSize.Large.corner.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        border = if (border != null && enabled) BorderStroke(1.dp, border) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = TraceColors.border,
            disabledContentColor = TraceColors.textMuted,
        ),
    ) {
        Text(text, style = TraceType.body2, fontWeight = FontWeight.Bold)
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
            Text("학년을 고르세요.", style = TraceType.body1, color = TraceColors.textSecondary)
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
                "${grade.withParticle} 시작합니다.",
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
