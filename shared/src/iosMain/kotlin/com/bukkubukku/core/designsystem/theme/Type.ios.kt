package com.bukkubukku.core.designsystem.theme

import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

internal actual fun platformLineHeight(
    lineHeight: TextUnit,
    fontSize: TextUnit,
    fontLineGapEm: Float,
): TextUnit = if (lineHeight.isSp) {
    (lineHeight.value - fontSize.value * fontLineGapEm).sp
} else {
    (lineHeight.value - fontLineGapEm).em
}

internal actual val platformLineBreak: LineBreak = LineBreak.Unspecified
