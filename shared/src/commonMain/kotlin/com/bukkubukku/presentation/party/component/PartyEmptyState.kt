package com.bukkubukku.presentation.party.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_party_users_36
import com.bukkubukku.resources.party_list_empty_caption
import com.bukkubukku.resources.party_list_empty_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// 빈 목록 아이콘 원에서만 쓰는 값이라 테마 토큰 대신 파일 안에 둠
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
fun PartyEmptyState(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        UsersOrb()
        BukkuText(
            text = stringResource(Res.string.party_list_empty_title),
            modifier = Modifier.padding(top = 16.dp),
            style = BukkuTheme.typography.titlePage,
            color = BukkuTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        BukkuText(
            text = stringResource(Res.string.party_list_empty_caption),
            modifier = Modifier.padding(top = 14.dp),
            style = BukkuTheme.typography.textBody,
            color = BukkuTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun UsersOrb(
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
        // 아이콘 파일 색(#3A9BEA)이 피그마 값이라 tint 없이 그대로 사용
        Image(
            painter = painterResource(Res.drawable.ic_party_users_36),
            contentDescription = null,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PartyEmptyStatePreview() {
    BukkuTheme {
        Box(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(vertical = 40.dp, horizontal = 20.dp),
        ) {
            PartyEmptyState()
        }
    }
}
