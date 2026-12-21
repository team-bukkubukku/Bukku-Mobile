package com.bukkubukku.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalBukkuColors = staticCompositionLocalOf { defaultBukkuColors }
private val LocalBukkuShadows = staticCompositionLocalOf { defaultBukkuShadows }
private val LocalBukkuTypography = staticCompositionLocalOf<BukkuTypography> {
    error("BukkuTheme 안에서만 사용 가능")
}

object BukkuTheme {
    val colors: BukkuColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBukkuColors.current

    val shadows: BukkuShadows
        @Composable
        @ReadOnlyComposable
        get() = LocalBukkuShadows.current

    val typography: BukkuTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalBukkuTypography.current
}

@Composable
fun BukkuTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalBukkuColors provides defaultBukkuColors,
        LocalBukkuShadows provides defaultBukkuShadows,
        LocalBukkuTypography provides rememberBukkuTypography(),
    ) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                background = defaultBukkuColors.bgWindow,
                surface = defaultBukkuColors.bgWindow,
            ),
            content = content,
        )
    }
}
