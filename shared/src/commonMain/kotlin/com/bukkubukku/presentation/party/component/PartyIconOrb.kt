package com.bukkubukku.presentation.party.component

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
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_party_sparkle_36
import com.bukkubukku.resources.ic_party_users_36
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

// 피그마 orb/users(J02), orb/sparkle(J04, J04-1): 아이콘만 다르고 모양은 같음
// 이 원에서만 쓰는 값이라 테마 토큰 대신 파일 안에 둠
private val OrbSize = 84.dp
private val HaloSize = 124.dp
private val HaloBrushColors = listOf(Color(0x2E3A9BEA), Color(0x003A9BEA))
private val OrbBrush = Brush.verticalGradient(
    0f to Color(0xFFFFFFFF),
    1f to Color(0xFFDCEBF7),
)
private val OrbGlossBrush = Brush.verticalGradient(
    0f to Color(0xF2FFFFFF),
    1f to Color(0x00FFFFFF),
)
private val OrbDropShadow = Shadow(
    radius = 20.dp,
    color = Color(0x292B4A66),
    offset = DpOffset(0.dp, 6.dp),
)
private val OrbInnerShadow = Shadow(
    radius = 6.dp,
    color = Color(0x1F7FA8C9),
    offset = DpOffset(0.dp, (-2).dp),
)

@Composable
fun PartyIconOrb(
    icon: DrawableResource,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(OrbSize)
            // 피그마 halo: 원보다 20씩 크게 퍼지는 빛, 자리는 차지하지 않음
            .drawBehind {
                val haloRadius = HaloSize.toPx() / 2
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = HaloBrushColors,
                        center = center,
                        radius = haloRadius,
                    ),
                    radius = haloRadius,
                )
            }
            .dropShadow(CircleShape, OrbDropShadow)
            .background(OrbBrush, CircleShape)
            .innerShadow(CircleShape, OrbInnerShadow),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 4.dp)
                .size(width = 52.dp, height = 30.dp)
                .drawBehind { drawOval(OrbGlossBrush) },
        )
        // 아이콘 파일 색이 피그마 값이라 tint 없이 그대로 사용
        Image(
            painter = painterResource(icon),
            contentDescription = null,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PartyIconOrbPreview() {
    BukkuTheme {
        Row(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(40.dp),
            horizontalArrangement = Arrangement.spacedBy(60.dp),
        ) {
            PartyIconOrb(icon = Res.drawable.ic_party_users_36)
            PartyIconOrb(icon = Res.drawable.ic_party_sparkle_36)
        }
    }
}
