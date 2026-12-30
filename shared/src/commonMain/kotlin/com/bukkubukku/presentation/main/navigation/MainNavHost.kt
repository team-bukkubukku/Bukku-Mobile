package com.bukkubukku.presentation.main.navigation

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
    ) {
        partyListNavGraph(paddingValues = paddingValues)
        homeNavGraph(paddingValues = paddingValues)
        myDressroomNavGraph(paddingValues = paddingValues)
    }
}
