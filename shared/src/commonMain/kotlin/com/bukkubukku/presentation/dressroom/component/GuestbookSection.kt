package com.bukkubukku.presentation.dressroom.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.dressroom.model.GuestbookUiModel

/**
 * 방명록 입력칸과 목록
 *
 * 세로로 스크롤되는 드레스룸 화면 안에 사용
 *
 * @param state 입력칸의 글을 담는 상태
 * @param guestbooks 위에서부터 보여줄 방명록
 * @param onSubmitClick 등록 버튼을 눌렀을 때 실행할 동작
 * @param onGuestbookLongClick 방명록을 꾹 눌렀을 때 그 방명록의 id로 실행할 동작
 */
@Composable
fun GuestbookSection(
    state: TextFieldState,
    guestbooks: List<GuestbookUiModel>,
    onSubmitClick: () -> Unit,
    onGuestbookLongClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GuestbookInput(
            state = state,
            onSubmitClick = onSubmitClick,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            guestbooks.forEach { guestbook ->
                key(guestbook.id) {
                    GuestbookRow(
                        content = guestbook.content,
                        author = guestbook.author,
                        date = guestbook.date,
                        onLongClick = { onGuestbookLongClick(guestbook.id) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun GuestbookSectionPreview() {
    BukkuTheme {
        GuestbookSection(
            state = rememberTextFieldState(),
            guestbooks = listOf(
                GuestbookUiModel(id = 1L, content = "완전 찰떡!", author = "한결", date = "12.11"),
                GuestbookUiModel(id = 2L, content = "이거 입고 진짜 와?", author = "지우", date = "12.10"),
                GuestbookUiModel(id = 3L, content = "청바지 핏 좋다 ㅋㅋ", author = "세림", date = "12.10"),
                GuestbookUiModel(id = 4L, content = "다음엔 내 옷도 골라 줘", author = "한결", date = "12.09"),
            ),
            onSubmitClick = {},
            onGuestbookLongClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
