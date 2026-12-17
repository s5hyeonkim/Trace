package kr.kotlines.trace.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em

/** 로그인 화면에서 여는 문서. 문서 화면은 아직 없어 누르면 [LoginScreen]의 onOpenDocument만 부른다. */
enum class LegalDocument {
    Terms,
    Privacy,
    OverseasTransfer,
}

/** 시안 "로그인". 위쪽은 로고와 노트 카드, 아래쪽은 동의 3개와 로그인 버튼 3개. */
@Composable
fun LoginScreen(
    ageConfirmed: Boolean,
    termsAccepted: Boolean,
    overseasTransferConsent: Boolean,
    onAgeConfirmed: (Boolean) -> Unit,
    onTermsAccepted: (Boolean) -> Unit,
    onOverseasTransferConsent: (Boolean) -> Unit,
    onProvider: (AuthProvider) -> Unit,
    onOpenDocument: (LegalDocument) -> Unit = {},
) {
    val canLogin = ageConfirmed && termsAccepted
    Scaffold(containerColor = TraceColors.card) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
        ) {
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterVertically),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TraceLogo(size = 48.dp)
                        Spacer(Modifier.width(14.dp))
                        Text(
                            "Trace",
                            style = TraceType.display,
                            letterSpacing = (-0.03).em,
                            color = TraceColors.textPrimary,
                        )
                    }
                    Text(
                        buildAnnotatedString {
                            append("풀이 과정을 ")
                            withStyle(SpanStyle(color = TraceColors.primary)) { append("Trace!") }
                        },
                        modifier = Modifier.padding(top = 4.dp),
                        style = TraceType.title2,
                        color = TraceColors.textPrimary,
                    )
                    Text(
                        buildAnnotatedString {
                            val key = SpanStyle(color = TraceColors.primary, fontWeight = FontWeight.Bold)
                            withStyle(key) { append("How") }
                            append(" 어떻게 풀까?\n")
                            withStyle(key) { append("Why") }
                            append(" 왜 이렇게 풀까?")
                        },
                        style = TraceType.body1,
                        color = TraceColors.textSecondary,
                    )
                }
                NoteCard()
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ConsentBox(
                    ageConfirmed = ageConfirmed,
                    termsAccepted = termsAccepted,
                    overseasTransferConsent = overseasTransferConsent,
                    onAgeConfirmed = onAgeConfirmed,
                    onTermsAccepted = onTermsAccepted,
                    onOverseasTransferConsent = onOverseasTransferConsent,
                    onOpenDocument = onOpenDocument,
                )
                SignInButton(
                    text = "카카오로 시작하기",
                    container = TraceColors.kakaoYellow,
                    content = TraceColors.kakaoLabel,
                    enabled = canLogin,
                    onClick = { onProvider(AuthProvider.Kakao) },
                )
                SignInButton(
                    text = "Google로 계속하기",
                    container = TraceColors.googleFill,
                    content = TraceColors.googleLabel,
                    border = TraceColors.googleBorder,
                    enabled = canLogin,
                    onClick = { onProvider(AuthProvider.Google) },
                )
                SignInButton(
                    text = "Apple로 계속하기",
                    container = TraceColors.appleBlack,
                    content = TraceColors.appleLabel,
                    enabled = canLogin,
                    onClick = { onProvider(AuthProvider.Apple) },
                )
                Text(
                    "Trace는 만 14세 이상만 가입할 수 있어요.",
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    style = TraceType.caption2,
                    color = TraceColors.textMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** 노트 줄 위에 손글씨 일차함수와 그 그래프. 장식이다. */
@Composable
private fun NoteCard() {
    val lineColor = TraceColors.noteLine
    Box(
        Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(TraceColors.note)
            .drawBehind {
                val gap = 36.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    y += gap
                }
            },
    ) {
        Column(
            Modifier.align(Alignment.CenterStart).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("f(x) = 2x + 3", style = TraceType.handDisplay, color = TraceColors.cardDark)
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(background = TraceColors.highlight)) { append("f(4) = 11") }
                },
                style = TraceType.handDisplay,
                color = TraceColors.cardDark,
            )
        }
        FunctionGraph(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 40.dp, end = 20.dp)
                .size(120.dp),
        )
    }
}

/**
 * y = 2x + 3 그래프와 x = 4일 때의 점. 120 × 120 격자에서
 * x 0~6은 16~112, y 0~15는 104~8로 옮긴다.
 */
@Composable
private fun FunctionGraph(modifier: Modifier = Modifier) {
    val axis = TraceColors.cloudCover
    val line = TraceColors.primary
    Canvas(modifier) {
        val u = size.minDimension / 120f
        fun p(x: Float, y: Float) = Offset(x * u, y * u)
        val thin = 1.5.dp.toPx()
        drawLine(axis, p(16f, 112f), p(16f, 8f), strokeWidth = thin, cap = StrokeCap.Round)
        drawLine(axis, p(8f, 104f), p(116f, 104f), strokeWidth = thin, cap = StrokeCap.Round)
        val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
        drawLine(axis, p(80f, 33.6f), p(80f, 104f), strokeWidth = thin, pathEffect = dash)
        drawLine(axis, p(80f, 33.6f), p(16f, 33.6f), strokeWidth = thin, pathEffect = dash)
        drawLine(line, p(16f, 84.8f), p(112f, 8f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(line, radius = 5.dp.toPx(), center = p(80f, 33.6f))
    }
}

@Composable
private fun ConsentBox(
    ageConfirmed: Boolean,
    termsAccepted: Boolean,
    overseasTransferConsent: Boolean,
    onAgeConfirmed: (Boolean) -> Unit,
    onTermsAccepted: (Boolean) -> Unit,
    onOverseasTransferConsent: (Boolean) -> Unit,
    onOpenDocument: (LegalDocument) -> Unit,
) {
    val link = TextLinkStyles(
        style = SpanStyle(color = TraceColors.primary, textDecoration = TextDecoration.Underline),
    )
    fun AnnotatedString.Builder.doc(text: String, document: LegalDocument) {
        withLink(LinkAnnotation.Clickable(document.name, link) { onOpenDocument(document) }) { append(text) }
    }
    val required = SpanStyle(color = TraceColors.wrong)
    val optional = SpanStyle(color = TraceColors.textMuted)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(TraceColors.background)
            .padding(horizontal = 14.dp, vertical = 4.dp),
    ) {
        ConsentRow(
            checked = ageConfirmed,
            onChange = onAgeConfirmed,
            label = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("만 14세 이상입니다") }
                append(" ")
                withStyle(required) { append("(필수)") }
            },
        )
        HorizontalDivider(color = TraceColors.border)
        ConsentRow(
            checked = termsAccepted,
            onChange = onTermsAccepted,
            label = buildAnnotatedString {
                doc("이용약관", LegalDocument.Terms)
                append("과 ")
                doc("개인정보 처리방침", LegalDocument.Privacy)
                append(" 동의 ")
                withStyle(required) { append("(필수)") }
            },
        )
        HorizontalDivider(color = TraceColors.border)
        ConsentRow(
            checked = overseasTransferConsent,
            onChange = onOverseasTransferConsent,
            label = buildAnnotatedString {
                append("AI 기능을 위한 ")
                doc("개인정보 국외 이전", LegalDocument.OverseasTransfer)
                append(" 동의 ")
                withStyle(optional) { append("(선택)") }
            },
        )
    }
}

/** 줄 전체를 눌러도 체크가 바뀐다. 문서 링크를 누르면 체크는 그대로 두고 문서만 연다. */
@Composable
private fun ConsentRow(
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    label: AnnotatedString,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = TraceColors.primary,
                    uncheckedColor = TraceColors.textMuted,
                    checkmarkColor = TraceColors.card,
                ),
            )
        }
        Text(label, style = TraceType.body3, color = TraceColors.textPrimary)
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
        modifier = Modifier.fillMaxWidth().height(TraceButtonSize.Large.height.dp),
        shape = RoundedCornerShape(TraceButtonSize.Large.corner.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        border = if (border != null && enabled) BorderStroke(1.dp, border) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = TraceColors.divider,
            disabledContentColor = TraceColors.textMuted,
        ),
    ) {
        Text(text, style = TraceType.body1, fontWeight = FontWeight.Bold)
    }
}
