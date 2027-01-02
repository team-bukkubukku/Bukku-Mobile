package com.bukkubukku.presentation.dressroom.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.bringIntoViewOnFocus
import com.bukkubukku.core.common.extensions.graphemeLength
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.dressroom_guestbook_placeholder
import com.bukkubukku.resources.dressroom_guestbook_submit
import org.jetbrains.compose.resources.stringResource

private const val MAX_GUESTBOOK_LENGTH = 60
private const val MAX_VISIBLE_LINES = 4

private val SubmitButtonShape = RoundedCornerShape(16.dp)

/**
 * 방명록 입력칸과 등록 버튼
 *
 * 최대 60자, 공백만 입력하면 등록 버튼 비활성
 * 앞뒤 공백 제거와 등록 뒤 입력칸 비우기는 화면에서 처리
 *
 * @param state 입력칸의 글을 담는 상태
 * @param onSubmitClick 등록 버튼을 눌렀을 때 실행할 동작
 */
@Composable
fun GuestbookInput(
    state: TextFieldState,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewOnFocus(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            GuestbookTextField(
                state = state,
                modifier = Modifier.weight(1f),
            )
            SubmitButton(
                onClick = {
                    state.deleteOverflow(MAX_GUESTBOOK_LENGTH)
                    if (state.text.isNotBlank()) onSubmitClick()
                },
                enabled = state.text.isNotBlank(),
            )
        }
        BukkuText(
            text = "${state.text.graphemeLength()}/$MAX_GUESTBOOK_LENGTH",
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 76.dp),
            style = BukkuTheme.typography.textCaption,
            color = BukkuTheme.colors.textSecondary,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun GuestbookTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
) {
    val colors = BukkuTheme.colors
    val typography = BukkuTheme.typography

    LaunchedEffect(state) {
        state.limitLength(MAX_GUESTBOOK_LENGTH)
    }

    BasicTextField(
        state = state,
        modifier = modifier
            .heightIn(min = 56.dp)
            .border(1.dp, colors.lineField, RoundedCornerShape(4.dp))
            .padding(16.dp),
        textStyle = typography.textBody.copy(color = colors.textPrimary),
        lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = MAX_VISIBLE_LINES),
        cursorBrush = SolidColor(colors.brandBlue),
        decorator = { innerTextField ->
            Box {
                if (state.text.isEmpty()) {
                    BukkuText(
                        text = stringResource(Res.string.dressroom_guestbook_placeholder),
                        style = typography.textBody,
                        color = colors.textPlaceholder,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun SubmitButton(
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val shadow = BukkuTheme.shadows.shadowButtonGlass

    Box(
        modifier = modifier
            .size(width = 68.dp, height = 56.dp)
            .dropShadow(SubmitButtonShape, shadow.drop)
            .background(BukkuTheme.colors.gradientGlass, SubmitButtonShape)
            .innerShadow(SubmitButtonShape, shadow.inner)
            .noRippleClickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BukkuText(
            text = stringResource(Res.string.dressroom_guestbook_submit),
            style = BukkuTheme.typography.textLabel,
            color = BukkuTheme.colors.textPrimary,
        )
    }
}

private suspend fun TextFieldState.limitLength(maxLength: Int) {
    snapshotFlow { text.toString() }.collect { text ->
        if (text.graphemeLength() > maxLength) {
            repeat(2) { withFrameNanos {} }
            deleteOverflow(maxLength)
        }
    }
}

private fun TextFieldState.deleteOverflow(maxLength: Int) {
    val text = text.toString()
    var overflow = text.graphemeLength() - maxLength
    if (overflow <= 0) return

    val cursor = selection.max
    val end = if (text.substring(cursor).graphemeLength() > maxLength) text.length else cursor
    var start = end
    while (overflow > 0 && start > 0) {
        start = (start - overflow).coerceAtLeast(0)
        overflow = text.removeRange(start, end).graphemeLength() - maxLength
    }
    edit { delete(start, end) }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun GuestbookInputPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            GuestbookInput(
                state = rememberTextFieldState(),
                onSubmitClick = {},
            )
            GuestbookInput(
                state = rememberTextFieldState("청바지 핏 좋다 ㅋㅋ"),
                onSubmitClick = {},
            )
            GuestbookInput(
                state = rememberTextFieldState("청바지 핏 좋다 ㅋㅋ\n다음엔 내 옷도 골라 줘, 이번 주말에 같이 입고 나가자 👍"),
                onSubmitClick = {},
            )
        }
    }
}
