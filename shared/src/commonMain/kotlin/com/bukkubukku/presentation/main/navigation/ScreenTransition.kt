package com.bukkubukku.presentation.main.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavBackStackEntry

enum class ScreenTransition(val durationMillis: Int) {
    SLIDE(280),
    TAB_FADE(150),
    AUTO_FADE(300),
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.screenEnter(
    transition: ScreenTransition,
): EnterTransition = if (transition == ScreenTransition.SLIDE) {
    slideIntoContainer(SlideDirection.Left, slideSpec())
} else {
    fadeIn(fadeSpec(transition))
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.screenExit(
    transition: ScreenTransition,
): ExitTransition = when (transition) {
    ScreenTransition.SLIDE -> slideOutOfContainer(SlideDirection.Left, slideSpec())
    ScreenTransition.TAB_FADE -> ExitTransition.KeepUntilTransitionsFinished
    ScreenTransition.AUTO_FADE -> fadeOut(fadeSpec(transition))
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.screenPopEnter(
    transition: ScreenTransition,
    easing: Easing = EaseOut,
): EnterTransition = if (transition == ScreenTransition.SLIDE) {
    slideIntoContainer(SlideDirection.Right, slideSpec(easing))
} else {
    EnterTransition.None
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.screenPopExit(
    transition: ScreenTransition,
    easing: Easing = EaseOut,
): ExitTransition = if (transition == ScreenTransition.SLIDE) {
    slideOutOfContainer(SlideDirection.Right, slideSpec(easing))
} else {
    fadeOut(fadeSpec(transition))
}

private fun <T> slideSpec(easing: Easing = EaseOut): FiniteAnimationSpec<T> =
    tween(ScreenTransition.SLIDE.durationMillis, easing = easing)

private fun <T> fadeSpec(transition: ScreenTransition): FiniteAnimationSpec<T> =
    tween(transition.durationMillis, easing = EaseOut)
