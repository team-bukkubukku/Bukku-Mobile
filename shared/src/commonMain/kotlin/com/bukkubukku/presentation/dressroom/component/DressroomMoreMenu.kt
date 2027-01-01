package com.bukkubukku.presentation.dressroom.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme

private const val FADE_DURATION_MILLIS = 150

private val MenuShape = RoundedCornerShape(12.dp)
private val MenuShadowPadding = 8.dp

data class DressroomMoreMenuItem(
    val label: String,
    val onClick: () -> Unit,
)

/**
 * 더보기 버튼 아래에 뜨는 메뉴
 *
 * 더보기 버튼과 같은 Box 안에 두고 사용
 *
 * @param expanded 메뉴가 열려 있는지 여부
 * @param items 위에서부터 보여줄 메뉴 항목
 * @param onDismissRequest 항목을 고르거나 바깥을 눌러 메뉴를 닫을 때 실행할 동작
 * @param offset 더보기 버튼 오른쪽 아래를 기준으로 한 메뉴 위치
 */
@Composable
fun DressroomMoreMenu(
    expanded: Boolean,
    items: List<DressroomMoreMenuItem>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 4.dp),
) {
    val visibleState = remember { MutableTransitionState(false) }
    visibleState.targetState = expanded

    if (visibleState.currentState || visibleState.targetState) {
        val density = LocalDensity.current
        val positionProvider = remember(density, offset) {
            DressroomMoreMenuPositionProvider(offset, density)
        }

        Popup(
            popupPositionProvider = positionProvider,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(focusable = true),
        ) {
            AnimatedVisibility(
                visibleState = visibleState,
                enter = fadeIn(tween(FADE_DURATION_MILLIS)),
                exit = fadeOut(tween(FADE_DURATION_MILLIS)),
            ) {
                DressroomMoreMenuContent(
                    items = items,
                    onItemClick = { item ->
                        onDismissRequest()
                        item.onClick()
                    },
                    modifier = modifier.padding(MenuShadowPadding),
                )
            }
        }
    }
}

@Composable
private fun DressroomMoreMenuContent(
    items: List<DressroomMoreMenuItem>,
    onItemClick: (DressroomMoreMenuItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(152.dp)
            .dropShadow(MenuShape, BukkuTheme.shadows.shadowMenu)
            .clip(MenuShape)
            .background(BukkuTheme.colors.bgWindow)
            .padding(2.dp),
    ) {
        items.forEach { item ->
            DressroomMoreMenuRow(
                label = item.label,
                onClick = { onItemClick(item) },
            )
        }
    }
}

@Composable
private fun DressroomMoreMenuRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BukkuTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    BukkuText(
        text = label,
        modifier = modifier
            .fillMaxWidth()
            .then(if (isPressed) Modifier.background(colors.brandBlue) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
        style = BukkuTheme.typography.textCaption,
        color = if (isPressed) colors.textInverse else colors.textPrimary,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
    )
}

private class DressroomMoreMenuPositionProvider(
    private val offset: DpOffset,
    private val density: Density,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = with(density) {
        val shadowPadding = MenuShadowPadding.roundToPx()
        val offsetY = offset.y.roundToPx()
        val x = anchorBounds.right - popupContentSize.width + offset.x.roundToPx() + shadowPadding
        val below = anchorBounds.bottom + offsetY - shadowPadding
        val above = anchorBounds.top - popupContentSize.height - offsetY + shadowPadding

        IntOffset(
            x = x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
            y = if (below + popupContentSize.height <= windowSize.height) below else above.coerceAtLeast(0),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE8F1F8)
@Composable
private fun DressroomMoreMenuPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DressroomMoreMenuContent(
                items = listOf("이 코디 삭제", "이미지로 저장", "신고하기").map { DressroomMoreMenuItem(it, onClick = {}) },
                onItemClick = {},
            )
            DressroomMoreMenuContent(
                items = listOf(DressroomMoreMenuItem("사용자 차단", onClick = {})),
                onItemClick = {},
            )
        }
    }
}
