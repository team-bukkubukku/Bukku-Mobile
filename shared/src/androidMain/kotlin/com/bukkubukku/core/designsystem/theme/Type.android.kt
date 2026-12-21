package com.bukkubukku.core.designsystem.theme

import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.TextUnit

internal actual fun platformLineHeight(
    lineHeight: TextUnit,
    fontSize: TextUnit,
    fontLineGapEm: Float,
): TextUnit = lineHeight

internal actual val platformLineBreak: LineBreak =
    LineBreak.Unspecified.copy(wordBreak = LineBreak.WordBreak.Phrase)
