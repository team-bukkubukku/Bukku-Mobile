package com.bukkubukku.core.designsystem.component

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalInspectionMode
import kotlin.math.roundToInt

fun Modifier.bukkuToastAnchor(): Modifier = composed {
    if (LocalInspectionMode.current) return@composed Modifier

    val toastState = LocalBukkuToastState.current
    val anchorKey = remember { Any() }

    DisposableEffect(toastState, anchorKey) {
        onDispose { toastState.anchorHeights -= anchorKey }
    }

    onGloballyPositioned { coordinates ->
        val rootHeight = coordinates.findRootCoordinates().size.height
        toastState.anchorHeights[anchorKey] = rootHeight - coordinates.positionInRoot().y.roundToInt()
    }
}
