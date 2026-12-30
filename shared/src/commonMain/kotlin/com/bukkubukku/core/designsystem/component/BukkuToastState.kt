package com.bukkubukku.core.designsystem.component

import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalAccessibilityManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TOAST_DURATION_MILLIS = 2_000L

enum class BukkuToastType {
    Check,
    Plain,
}

internal data class BukkuToastVisuals(
    override val message: String,
    val type: BukkuToastType,
) : SnackbarVisuals {
    override val actionLabel: String? = null
    override val duration: SnackbarDuration = SnackbarDuration.Indefinite
    override val withDismissAction: Boolean = false
}

@Stable
class BukkuToastState internal constructor(
    internal val hostState: SnackbarHostState,
    private val scope: CoroutineScope,
) {
    internal val anchorHeights = mutableStateMapOf<Any, Int>()
    internal var repeatCount by mutableIntStateOf(0)
        private set
    private var latestToast: BukkuToastVisuals? = null
    private var showJob: Job? = null

    fun show(
        message: String,
        type: BukkuToastType,
    ) {
        val toast = BukkuToastVisuals(message = message, type = type)
        if (toast == latestToast && showJob?.isActive == true) {
            repeatCount++
            return
        }
        latestToast = toast
        showJob?.cancel()
        showJob = scope.launch { hostState.showSnackbar(toast) }
    }

    internal fun dismiss(toast: SnackbarData) {
        latestToast = null
        toast.dismiss()
    }
}

val LocalBukkuToastState = staticCompositionLocalOf<BukkuToastState> {
    error("MainScreen 안에서만 사용 가능")
}

@Composable
fun rememberBukkuToastState(): BukkuToastState {
    val scope = rememberCoroutineScope()
    val state = remember(scope) { BukkuToastState(SnackbarHostState(), scope) }
    val currentToast = state.hostState.currentSnackbarData
    val accessibilityManager = LocalAccessibilityManager.current

    LaunchedEffect(currentToast, state.repeatCount) {
        if (currentToast == null) return@LaunchedEffect
        delay(
            accessibilityManager?.calculateRecommendedTimeoutMillis(
                originalTimeoutMillis = TOAST_DURATION_MILLIS,
                containsIcons = true,
                containsText = true,
            ) ?: TOAST_DURATION_MILLIS,
        )
        state.dismiss(currentToast)
    }
    return state
}
