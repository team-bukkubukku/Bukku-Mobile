package com.bukkubukku.presentation.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.main.navigation.MainTab
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val GLASS_WIDTH_RATIO = 348f / 412f
private const val SHINE_WIDTH_RATIO = 308f / 348f
private const val TAB_WEIGHT = 140f
private const val HOME_TAB_WEIGHT = 68f
private const val MAX_LABEL_FONT_SCALE = 1.5f

private val GlassShape = RoundedCornerShape(30.dp)
private val GlassBrush = Brush.verticalGradient(listOf(Color(0xF2FFFFFF), Color(0xEBDCE8F2)))
private val GlassShadow = Shadow(radius = 22.dp, color = Color(0x2E2B4A66), offset = DpOffset(0.dp, 8.dp))
private val GlassInnerShadow = Shadow(radius = 0.dp, color = Color.White, offset = DpOffset(0.dp, 1.dp))
private val GlassShineBrush = Brush.verticalGradient(listOf(Color(0xCCFFFFFF), Color(0x00FFFFFF)))

private val HomeTabBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFDBE8F5)))
private val HomeTabShadow = Shadow(radius = 10.dp, color = Color(0x2E1F4D8C), offset = DpOffset(0.dp, 4.dp))
private val HomeTabShineBrush = Brush.verticalGradient(listOf(Color(0xD9FFFFFF), Color(0x0DFFFFFF)))

@Composable
fun MainBottomBar(
    onTabClick: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        BottomBarGlass(
            modifier = Modifier
                .padding(top = 14.dp)
                .fillMaxWidth(GLASS_WIDTH_RATIO),
        )
        Row(
            modifier = Modifier
                .padding(top = 14.dp)
                .fillMaxWidth(GLASS_WIDTH_RATIO),
        ) {
            TabItem(
                tab = MainTab.PARTY_LIST,
                onClick = { onTabClick(MainTab.PARTY_LIST) },
                modifier = Modifier.weight(TAB_WEIGHT),
            )
            Spacer(modifier = Modifier.weight(HOME_TAB_WEIGHT))
            TabItem(
                tab = MainTab.MY_DRESSROOM,
                onClick = { onTabClick(MainTab.MY_DRESSROOM) },
                modifier = Modifier.weight(TAB_WEIGHT),
            )
        }
        HomeTabItem(onClick = { onTabClick(MainTab.HOME) })
    }
}

@Composable
private fun BottomBarGlass(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(60.dp)
            .dropShadow(GlassShape, GlassShadow)
            .background(GlassBrush, GlassShape)
            .innerShadow(GlassShape, GlassInnerShadow),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .fillMaxWidth(SHINE_WIDTH_RATIO)
                .height(18.dp)
                .background(GlassShineBrush, RoundedCornerShape(12.dp)),
        )
    }
}

@Composable
private fun TabItem(
    tab: MainTab,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.noRippleClickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(tab.icon),
            contentDescription = null,
            modifier = Modifier.size(36.dp),
        )
        TabLabel(text = stringResource(tab.label))
    }
}

@Composable
private fun TabLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val labelDensity = Density(
        density = density.density,
        fontScale = density.fontScale.coerceAtMost(MAX_LABEL_FONT_SCALE),
    )
    CompositionLocalProvider(LocalDensity provides labelDensity) {
        BukkuText(
            text = text,
            modifier = modifier,
            style = BukkuTheme.typography.textMicroLabel,
            color = BukkuTheme.colors.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun HomeTabItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(60.dp)
            .dropShadow(CircleShape, HomeTabShadow)
            .background(HomeTabBrush, CircleShape)
            .noRippleClickable(onClick = onClick),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(width = 40.dp, height = 24.dp)
                .drawBehind { drawOval(HomeTabShineBrush) },
        )
        Image(
            painter = painterResource(MainTab.HOME.icon),
            contentDescription = stringResource(MainTab.HOME.label),
            modifier = Modifier
                .padding(top = 12.dp)
                .size(36.dp),
        )
    }
}

@Preview(widthDp = 360, heightDp = 92)
@Preview(widthDp = 412, heightDp = 92)
@Preview(widthDp = 360, heightDp = 92, fontScale = 2f)
@Composable
private fun MainBottomBarPreview() {
    BukkuTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .background(BukkuTheme.colors.gradientScreen),
        ) {
            MainBottomBar(onTabClick = {})
        }
    }
}
