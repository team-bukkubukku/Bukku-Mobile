package com.bukkubukku.presentation.dressroom.component

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme

private val LineBreakRegex = Regex("\\s*\\n\\s*")

/**
 * 방명록 한 줄
 *
 * 긴 글과 줄바꿈은 한 줄로 줄여서 표시
 *
 * @param content 방명록 내용
 * @param author 작성자 닉네임
 * @param date 화면에 표시할 날짜
 * @param onLongClick 꾹 눌렀을 때 실행할 동작
 */
@Composable
fun GuestbookRow(
    content: String,
    author: String,
    date: String,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .background(BukkuTheme.colors.bgGuestbook, RoundedCornerShape(12.dp))
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onLongClick = onLongClick,
                onClick = {},
            )
            .padding(start = 14.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BukkuText(
            text = content.replace(LineBreakRegex, " "),
            modifier = Modifier.weight(1f),
            style = BukkuTheme.typography.textCaption,
            color = BukkuTheme.colors.textPrimary,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        BukkuText(
            text = "$author $date",
            style = BukkuTheme.typography.textMicro,
            color = BukkuTheme.colors.textPlaceholder,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun GuestbookRowPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GuestbookRow(
                content = "완전 찰떡!",
                author = "한결",
                date = "12.11",
                onLongClick = {},
            )
            GuestbookRow(
                content = "청바지 핏 좋다 ㅋㅋ\n다음엔 내 옷도 골라 줘, 이번 주말에 같이 입고 나가자",
                author = "세림",
                date = "12.10",
                onLongClick = {},
            )
        }
    }
}
