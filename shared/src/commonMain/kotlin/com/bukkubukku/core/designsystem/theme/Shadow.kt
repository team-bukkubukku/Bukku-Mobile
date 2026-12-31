package com.bukkubukku.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

@Immutable
data class BukkuShadow(
    val drop: Shadow,
    val inner: Shadow,
)

@Immutable
data class BukkuShadows(
    val shadowButtonPrimary: BukkuShadow,
    val shadowButtonGlass: BukkuShadow,
    val shadowButtonDanger: BukkuShadow,
    val shadowButtonIcon: BukkuShadow,
    val shadowCard: BukkuShadow,
    val shadowToast: Shadow,
    val shadowDressUp: Shadow,
    val shadowPanel: Shadow,
    val shadowSmall: Shadow,
    val shadowMenu: Shadow,
)

val defaultBukkuShadows = BukkuShadows(
    shadowButtonPrimary = BukkuShadow(
        drop = Shadow(radius = 12.dp, color = Color(0x471F6FBF), offset = DpOffset(0.dp, 4.dp)),
        inner = Shadow(radius = 0.dp, color = Color(0xE6FFFFFF), offset = DpOffset(0.dp, 1.dp)),
    ),
    shadowButtonGlass = BukkuShadow(
        drop = Shadow(radius = 8.dp, color = Color(0x1F2B4A66), offset = DpOffset(0.dp, 3.dp)),
        inner = Shadow(radius = 0.dp, color = Color(0xFFFFFFFF), offset = DpOffset(0.dp, 1.dp)),
    ),
    shadowButtonDanger = BukkuShadow(
        drop = Shadow(radius = 10.dp, color = Color(0x40CC4073), offset = DpOffset(0.dp, 4.dp)),
        inner = Shadow(radius = 0.dp, color = Color(0xE6FFFFFF), offset = DpOffset(0.dp, 1.dp)),
    ),
    shadowButtonIcon = BukkuShadow(
        drop = Shadow(radius = 10.dp, color = Color(0x1F2B4A66), offset = DpOffset(0.dp, 4.dp)),
        inner = Shadow(radius = 0.dp, color = Color(0xFFFFFFFF), offset = DpOffset(0.dp, 1.dp)),
    ),
    shadowCard = BukkuShadow(
        drop = Shadow(radius = 26.dp, color = Color(0x1F2B4A66), offset = DpOffset(0.dp, 8.dp)),
        inner = Shadow(radius = 0.dp, color = Color(0xFFFFFFFF), offset = DpOffset(0.dp, 1.dp)),
    ),
    shadowToast = Shadow(radius = 20.dp, color = Color(0x332B4A66), offset = DpOffset(0.dp, 8.dp)),
    shadowDressUp = Shadow(radius = 14.dp, color = Color(0x1F2B4A66), offset = DpOffset(0.dp, 4.dp)),
    shadowPanel = Shadow(radius = 14.dp, color = Color(0x141F3359), offset = DpOffset(0.dp, 4.dp)),
    shadowSmall = Shadow(radius = 6.dp, color = Color(0x241F3359), offset = DpOffset(0.dp, 2.dp)),
    shadowMenu = Shadow(radius = 4.dp, color = Color(0x2E000000), offset = DpOffset(2.dp, 2.dp)),
)

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BukkuShadowsPreview() {
    BukkuTheme {
        val colors = BukkuTheme.colors
        val shadows = BukkuTheme.shadows
        Column(
            modifier = Modifier
                .background(colors.bgWindow)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ShadowButton(
                text = "gradientPrimary / shadowButtonPrimary",
                brush = colors.gradientPrimary,
                shadow = shadows.shadowButtonPrimary,
                textColor = colors.textInverse,
            )
            ShadowButton(
                text = "gradientGlass / shadowButtonGlass",
                brush = colors.gradientGlass,
                shadow = shadows.shadowButtonGlass,
                textColor = colors.textPrimary,
            )
            ShadowButton(
                text = "gradientDanger / shadowButtonDanger",
                brush = colors.gradientDanger,
                shadow = shadows.shadowButtonDanger,
                textColor = colors.textInverse,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .dropShadow(CircleShape, shadows.shadowToast)
                    .background(colors.bgToast, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "bgToast / shadowToast",
                    style = BukkuTheme.typography.textLabelStrong,
                    color = colors.textInverse,
                )
            }
            ShadowBox(
                text = "shadowButtonIcon",
                shape = CircleShape,
                drop = shadows.shadowButtonIcon.drop,
                inner = shadows.shadowButtonIcon.inner,
            )
            ShadowBox(
                text = "shadowCard",
                shape = RoundedCornerShape(24.dp),
                drop = shadows.shadowCard.drop,
                inner = shadows.shadowCard.inner,
            )
            ShadowBox(
                text = "shadowDressUp",
                shape = RoundedCornerShape(16.dp),
                drop = shadows.shadowDressUp,
            )
            ShadowBox(
                text = "shadowPanel",
                shape = RoundedCornerShape(12.dp),
                drop = shadows.shadowPanel,
            )
            ShadowBox(
                text = "shadowSmall",
                shape = RoundedCornerShape(2.dp),
                drop = shadows.shadowSmall,
            )
            ShadowBox(
                text = "shadowMenu",
                shape = RoundedCornerShape(12.dp),
                drop = shadows.shadowMenu,
            )
        }
    }
}

@Composable
private fun ShadowButton(
    text: String,
    brush: Brush,
    shadow: BukkuShadow,
    textColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .dropShadow(CircleShape, shadow.drop)
            .background(brush, CircleShape)
            .innerShadow(CircleShape, shadow.inner),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = BukkuTheme.typography.textLabelStrong,
            color = textColor,
        )
    }
}

@Composable
private fun ShadowBox(
    text: String,
    shape: Shape,
    drop: Shadow,
    inner: Shadow? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .dropShadow(shape, drop)
            .background(BukkuTheme.colors.bgWindow, shape)
            .then(if (inner != null) Modifier.innerShadow(shape, inner) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = BukkuTheme.typography.textLabelStrong,
            color = BukkuTheme.colors.textPrimary,
        )
    }
}
