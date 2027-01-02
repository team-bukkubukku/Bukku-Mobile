package com.bukkubukku.core.designsystem.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.DialogProperties

internal actual fun platformDialogProperties(dimColor: Color): DialogProperties = DialogProperties(
    usePlatformDefaultWidth = false,
    scrimAlpha = dimColor.alpha,
)
