package com.bukkubukku.presentation.main.navigation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import com.bukkubukku.presentation.dressroom.navigation.myDressroomNavGraph
import com.bukkubukku.presentation.home.navigation.homeNavGraph
import com.bukkubukku.presentation.party.navigation.partyListNavGraph

@Composable
fun MainNavHost(
    navigator: MainNavigator,
    paddingValues: PaddingValues,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navigator.navController,
        startDestination = navigator.startDestination,
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(paddingValues), // 키보드 올라올 때 하단 패딩 소비
        enterTransition = { screenEnter(navigator.transition) },
        exitTransition = { screenExit(navigator.transition) },
        popEnterTransition = { screenPopEnter(navigator.transition) },
        popExitTransition = { screenPopExit(navigator.transition) },
        predictivePopEnterTransition = { screenPopEnter(ScreenTransition.SLIDE, LinearEasing) },
        predictivePopExitTransition = { screenPopExit(ScreenTransition.SLIDE, LinearEasing) },
    ) {
        partyListNavGraph(paddingValues = paddingValues)
        homeNavGraph(
            paddingValues = paddingValues,
            navigateToTab = navigator::navigateToTab,
        )
        myDressroomNavGraph(
            paddingValues = paddingValues,
            navigateToTab = navigator::navigateToTab,
        )
    }
}
