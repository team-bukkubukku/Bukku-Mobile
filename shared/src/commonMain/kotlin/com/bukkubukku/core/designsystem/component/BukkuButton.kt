package com.bukkubukku.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.theme.BukkuTheme

enum class BukkuButtonType {
    Primary,
    Glass,
    Danger,
}

private val ButtonShape = CircleShape
private val GlossShape = RoundedCornerShape(10.dp)

// 버튼에서만 쓰는 값이라 테마 토큰 대신 버튼 안에 둠
private val GlossBrush = Brush.verticalGradient(
    0f to Color(0xB3FFFFFF),
    1f to Color(0x0DFFFFFF),
)
private val PressedTint = Color(0x290A1A33)
private val GlassPressedTint = Color(0x1A2B85D9)
private val PressedInnerShadow = Shadow(
    radius = 6.dp,
    color = Color(0x380D1F40),
    offset = DpOffset(0.dp, 2.dp),
)

@Composable
fun BukkuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: BukkuButtonType = BukkuButtonType.Primary,
    enabled: Boolean = true,
) {
    val colors = BukkuTheme.colors
    val shadows = BukkuTheme.shadows
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val background = when (type) {
        BukkuButtonType.Primary -> colors.gradientPrimary
        BukkuButtonType.Glass -> colors.gradientGlass
        BukkuButtonType.Danger -> colors.gradientDanger
    }
    val shadow = when (type) {
        BukkuButtonType.Primary -> shadows.shadowButtonPrimary
        BukkuButtonType.Glass -> shadows.shadowButtonGlass
        BukkuButtonType.Danger -> shadows.shadowButtonDanger
    }
    val textColor = if (type == BukkuButtonType.Glass) colors.textPrimary else colors.textInverse

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.4f)
            // 투명도 레이어 밖으로 나간 그림자가 네모나게 잘려서 비활성일 때는 제외
            .then(if (isPressed || !enabled) Modifier else Modifier.dropShadow(ButtonShape, shadow.drop))
            .background(background, ButtonShape)
            .innerShadow(ButtonShape, if (isPressed) PressedInnerShadow else shadow.inner)
            // 눌림 상태를 받아야 해서 noRippleClickable 대신 직접 지정
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (type != BukkuButtonType.Glass) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(start = 10.dp, top = 2.dp, end = 10.dp)
                    .fillMaxWidth()
                    .height(20.dp)
                    .alpha(if (isPressed) 0.4f else 1f)
                    .background(GlossBrush, GlossShape),
            )
        }
        if (isPressed) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        color = if (type == BukkuButtonType.Glass) GlassPressedTint else PressedTint,
                        shape = ButtonShape,
                    ),
            )
        }
        BukkuText(
            text = text,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .offset(y = if (isPressed) 1.dp else 0.dp),
            style = BukkuTheme.typography.textBodyStrong,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun BukkuButtonPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BukkuButton(
                text = "파티 만들기",
                onClick = {},
            )
            BukkuButton(
                text = "취소",
                onClick = {},
                type = BukkuButtonType.Glass,
            )
            BukkuButton(
                text = "탈퇴하기",
                onClick = {},
                type = BukkuButtonType.Danger,
            )
            BukkuButton(
                text = "파티 만들기",
                onClick = {},
                enabled = false,
            )
            BukkuButton(
                text = "갈아입히기",
                onClick = {},
                modifier = Modifier.height(52.dp),
            )
        }
    }
}
