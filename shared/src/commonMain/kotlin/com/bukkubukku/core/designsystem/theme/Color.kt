package com.bukkubukku.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Immutable
data class BukkuColors(
    val bgDesktop: Color,
    val bgWindow: Color,
    val bgSunken: Color,
    val bgChrome: Color,
    val bgToast: Color,
    val lineOutline: Color,
    val lineSoft: Color,
    val lineHilite: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textInverse: Color,
    val titleText: Color,
    val brandBlue: Color,
    val brandBlueSoft: Color,
    val brandPink: Color,
    val brandPinkSoft: Color,
    val brandYellow: Color,
    val brandYellowSoft: Color,
    val brandGreen: Color,
    val brandGreenSoft: Color,
    val stateDanger: Color,
    val windowTitle: Color,
    val windowTitleInactive: Color,
    val stageFloor: Color,
    val stageWall: Color,
    val stageCheck: Color,
    val bgThumb: Color,
    val bgGuestbook: Color,
    val bgGrabber: Color,
    val bgDim: Color,
    val lineField: Color,
    val lineDivider: Color,
    val textPlaceholder: Color,
    val gradientPrimary: Brush,
    val gradientGlass: Brush,
    val gradientDanger: Brush,
    val gradientScreen: Brush,
    val gradientScreenDressUp: Brush,
)

val defaultBukkuColors = BukkuColors(
    bgDesktop = Color(0xFFE8F1F8),
    bgWindow = Color(0xFFFFFFFF),
    bgSunken = Color(0xFFFBF9F5),
    bgChrome = Color(0xFFECE8E1),
    bgToast = Color(0xE01D2733),
    lineOutline = Color(0xFF2F2A2A),
    lineSoft = Color(0xFFCCD9E6),
    lineHilite = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF1C2433),
    textSecondary = Color(0xFF6B7789),
    textInverse = Color(0xFFFFFFFF),
    titleText = Color(0xFF2F2A2A),
    brandBlue = Color(0xFF2B86D8),
    brandBlueSoft = Color(0xFFDCEBFB),
    brandPink = Color(0xFFF0738F),
    brandPinkSoft = Color(0xFFFDE6EC),
    brandYellow = Color(0xFFFFCC33),
    brandYellowSoft = Color(0xFFFDF4D6),
    brandGreen = Color(0xFF33B373),
    brandGreenSoft = Color(0xFFE3F1E8),
    stateDanger = Color(0xFFD9534F),
    windowTitle = Color(0xFFF58E9A),
    windowTitleInactive = Color(0xFFD6D0C6),
    stageFloor = Color(0xFFEFE3CF),
    stageWall = Color(0xFFFBF3EC),
    stageCheck = Color(0xFFF3EEE6),
    bgThumb = Color(0xFFF7F9FB),
    bgGuestbook = Color(0xFFF5F9FC),
    bgGrabber = Color(0xFFC9D6E2),
    bgDim = Color(0x4D1D2733),
    lineField = Color(0xFFB8CCE3),
    lineDivider = Color(0xFFD6E3EE),
    textPlaceholder = Color(0xFF78879C),
    gradientPrimary = Brush.verticalGradient(
        0f to Color(0xFF9AD5FB),
        0.5f to Color(0xFF4AA6EE),
        1f to Color(0xFF2B86D8),
    ),
    gradientGlass = Brush.verticalGradient(
        0f to Color(0xFFFFFFFF),
        1f to Color(0xFFE4EEF6),
    ),
    gradientDanger = Brush.verticalGradient(
        0f to Color(0xFFFFD1E0),
        0.5f to Color(0xFFF58CAD),
        1f to Color(0xFFE05C85),
    ),
    gradientScreen = Brush.verticalGradient(
        0f to Color(0xFFFFFFFF),
        1f to Color(0xFFE8F1F8),
    ),
    gradientScreenDressUp = Brush.verticalGradient(
        0f to Color(0xFFFAFCFE),
        1f to Color(0xFFE8F1F8),
    ),
)

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BukkuColorsPreview() {
    BukkuTheme {
        val colors = BukkuTheme.colors
        val swatches = listOf(
            "bgDesktop" to colors.bgDesktop,
            "bgWindow" to colors.bgWindow,
            "bgSunken" to colors.bgSunken,
            "bgChrome" to colors.bgChrome,
            "bgToast" to colors.bgToast,
            "lineOutline" to colors.lineOutline,
            "lineSoft" to colors.lineSoft,
            "lineHilite" to colors.lineHilite,
            "textPrimary" to colors.textPrimary,
            "textSecondary" to colors.textSecondary,
            "textInverse" to colors.textInverse,
            "titleText" to colors.titleText,
            "brandBlue" to colors.brandBlue,
            "brandBlueSoft" to colors.brandBlueSoft,
            "brandPink" to colors.brandPink,
            "brandPinkSoft" to colors.brandPinkSoft,
            "brandYellow" to colors.brandYellow,
            "brandYellowSoft" to colors.brandYellowSoft,
            "brandGreen" to colors.brandGreen,
            "brandGreenSoft" to colors.brandGreenSoft,
            "stateDanger" to colors.stateDanger,
            "windowTitle" to colors.windowTitle,
            "windowTitleInactive" to colors.windowTitleInactive,
            "stageFloor" to colors.stageFloor,
            "stageWall" to colors.stageWall,
            "stageCheck" to colors.stageCheck,
            "bgThumb" to colors.bgThumb,
            "bgGuestbook" to colors.bgGuestbook,
            "bgGrabber" to colors.bgGrabber,
            "bgDim" to colors.bgDim,
            "lineField" to colors.lineField,
            "lineDivider" to colors.lineDivider,
            "textPlaceholder" to colors.textPlaceholder,
        )
        val gradients = listOf(
            "gradientPrimary" to colors.gradientPrimary,
            "gradientGlass" to colors.gradientGlass,
            "gradientDanger" to colors.gradientDanger,
            "gradientScreen" to colors.gradientScreen,
            "gradientScreenDressUp" to colors.gradientScreenDressUp,
        )
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            swatches.forEach { (name, color) ->
                ColorSwatch(
                    name = name,
                    brush = SolidColor(color),
                    hex = "#" + (color.toArgb() and 0xFFFFFF).toString(16).padStart(6, '0').uppercase(),
                )
            }
            gradients.forEach { (name, brush) ->
                ColorSwatch(name = name, brush = brush)
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    name: String,
    brush: Brush,
    hex: String? = null,
) {
    val shape = RoundedCornerShape(4.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 32.dp)
                .background(brush, shape)
                .border(1.dp, BukkuTheme.colors.lineSoft, shape),
        )
        Text(
            text = name,
            style = BukkuTheme.typography.textLabel,
            color = BukkuTheme.colors.textPrimary,
        )
        if (hex != null) {
            Text(
                text = hex,
                style = BukkuTheme.typography.textCaption,
                color = BukkuTheme.colors.textSecondary,
            )
        }
    }
}
