package com.bukkubukku.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_back_22
import com.bukkubukku.resources.ic_gear_22
import com.bukkubukku.resources.ic_minihome_pencil_22
import com.bukkubukku.resources.ic_party_enter_22
import com.bukkubukku.resources.ic_party_plus_22
import com.bukkubukku.resources.ic_x_22
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

// 유리 동그라미 버튼에서만 쓰는 값이라 테마 토큰 대신 파일 안에 둠
private val GlassBrush = Brush.verticalGradient(
    0f to Color(0xFFFFFFFF),
    1f to Color(0xFFDCE8F2),
)
private val GlossBrush = Brush.verticalGradient(
    0f to Color(0xE6FFFFFF),
    1f to Color(0x00FFFFFF),
)
private val GlassDropShadow = Shadow(
    radius = 10.dp,
    color = Color(0x1F2B4A66),
    offset = DpOffset(0.dp, 4.dp),
)
private val GlassInnerShadow = Shadow(
    radius = 0.dp,
    color = Color(0xFFFFFFFF),
    offset = DpOffset(0.dp, 1.dp),
)

@Composable
fun BukkuIconButton(
    icon: DrawableResource,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .dropShadow(CircleShape, GlassDropShadow)
            .background(GlassBrush, CircleShape)
            .innerShadow(CircleShape, GlassInnerShadow)
            .noRippleClickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .padding(start = 8.dp, top = 2.dp)
                .size(width = 28.dp, height = 18.dp)
                .drawBehind { drawOval(GlossBrush) },
        )
        // 아이콘 파일 색(#1D2733)이 피그마 값이라 tint 없이 그대로 사용
        Image(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun BukkuIconButtonPreview() {
    BukkuTheme {
        Row(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BukkuIconButton(icon = Res.drawable.ic_back_22, contentDescription = null, onClick = {})
            BukkuIconButton(icon = Res.drawable.ic_x_22, contentDescription = null, onClick = {})
            BukkuIconButton(icon = Res.drawable.ic_party_plus_22, contentDescription = null, onClick = {})
            BukkuIconButton(icon = Res.drawable.ic_gear_22, contentDescription = null, onClick = {})
            BukkuIconButton(icon = Res.drawable.ic_minihome_pencil_22, contentDescription = null, onClick = {})
            BukkuIconButton(icon = Res.drawable.ic_party_enter_22, contentDescription = null, onClick = {})
        }
    }
}
