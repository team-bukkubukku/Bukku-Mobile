package com.bukkubukku.presentation.dressroom.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuButton
import com.bukkubukku.core.designsystem.component.BukkuButtonType
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.dressroom_guestbook_menu_close
import com.bukkubukku.resources.ic_minihome_block_24
import com.bukkubukku.resources.ic_minihome_flag_24
import com.bukkubukku.resources.ic_minihome_trash_24
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val QuoteShape = RoundedCornerShape(14.dp)

data class GuestbookMenuItem(
    val icon: DrawableResource,
    val label: String,
    val onClick: () -> Unit,
    val isDestructive: Boolean = false,
)

/**
 * 방명록을 꾹 눌렀을 때 뜨는 바텀시트
 *
 * 내가 쓴 글인지, 내 드레스룸인지에 따라 화면에서 메뉴를 골라 전달
 *
 * @param title 시트 제목
 * @param quote 누른 방명록의 전체 내용
 * @param items 위에서부터 보여줄 메뉴 항목
 * @param onDismissRequest 시트가 닫힐 때 실행할 동작
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestbookMenuSheet(
    title: String,
    quote: String,
    items: List<GuestbookMenuItem>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = BukkuTheme.colors.bgWindow,
        scrimColor = BukkuTheme.colors.bgDim,
        dragHandle = { Grabber() },
    ) {
        GuestbookMenuSheetContent(
            title = title,
            quote = quote,
            items = items,
            onItemClick = { item ->
                scope.launch {
                    sheetState.hide()
                    onDismissRequest()
                    item.onClick()
                }
            },
            onCloseClick = {
                scope.launch {
                    sheetState.hide()
                    onDismissRequest()
                }
            },
        )
    }
}

@Composable
private fun Grabber(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(top = 10.dp, bottom = 14.dp)
            .size(width = 42.dp, height = 4.dp)
            .background(BukkuTheme.colors.bgGrabber, CircleShape),
    )
}

@Composable
private fun GuestbookMenuSheetContent(
    title: String,
    quote: String,
    items: List<GuestbookMenuItem>,
    onItemClick: (GuestbookMenuItem) -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
    ) {
        BukkuText(
            text = title,
            style = BukkuTheme.typography.titleSmall,
            color = BukkuTheme.colors.textSecondary,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        BukkuText(
            text = "\"$quote\"",
            modifier = Modifier
                .padding(top = 4.dp, bottom = 10.dp)
                .fillMaxWidth()
                .heightIn(max = 152.dp)
                .dropShadow(QuoteShape, BukkuTheme.shadows.shadowCard.drop)
                .background(BukkuTheme.colors.bgWindow, QuoteShape)
                .innerShadow(QuoteShape, BukkuTheme.shadows.shadowCard.inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 16.dp),
            style = BukkuTheme.typography.textBody,
            color = BukkuTheme.colors.textPrimary,
        )
        items.forEachIndexed { index, item ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(top = 1.dp),
                    color = BukkuTheme.colors.lineDivider,
                )
            }
            GuestbookMenuRow(
                item = item,
                onClick = { onItemClick(item) },
            )
        }
        BukkuButton(
            text = stringResource(Res.string.dressroom_guestbook_menu_close),
            onClick = onCloseClick,
            modifier = Modifier.padding(top = 16.dp),
            type = BukkuButtonType.Glass,
        )
    }
}

@Composable
private fun GuestbookMenuRow(
    item: GuestbookMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .noRippleClickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(item.icon),
            contentDescription = null,
        )
        BukkuText(
            text = item.label,
            style = BukkuTheme.typography.textBody,
            color = if (item.isDestructive) BukkuTheme.colors.brandPink else BukkuTheme.colors.textPrimary,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun GuestbookMenuSheetPreview() {
    BukkuTheme {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Grabber()
            GuestbookMenuSheetContent(
                title = "지우의 방명록",
                quote = "이거 입고 진짜 와?",
                items = listOf(
                    GuestbookMenuItem(
                        icon = Res.drawable.ic_minihome_trash_24,
                        label = "지우기",
                        onClick = {},
                        isDestructive = true,
                    ),
                    GuestbookMenuItem(
                        icon = Res.drawable.ic_minihome_flag_24,
                        label = "신고하기",
                        onClick = {},
                    ),
                    GuestbookMenuItem(
                        icon = Res.drawable.ic_minihome_block_24,
                        label = "작성자 차단",
                        onClick = {},
                        isDestructive = true,
                    ),
                ),
                onItemClick = {},
                onCloseClick = {},
            )
        }
    }
}
