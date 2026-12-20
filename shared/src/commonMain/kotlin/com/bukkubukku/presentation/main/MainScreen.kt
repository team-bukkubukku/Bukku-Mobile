package com.bukkubukku.presentation.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bukkubukku.presentation.main.navigation.MainNavHost
import com.bukkubukku.presentation.main.navigation.MainNavigator

@Composable
fun MainScreen(
    navigator: MainNavigator,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (navigator.shouldShowBottomBar()) {
                MainBottomBar(
                    currentTab = navigator.currentTab(),
                    onTabClick = navigator::navigateToTab,
                )
            }
        },
    ) { innerPadding ->
        MainNavHost(
            navigator = navigator,
            paddingValues = innerPadding,
        )
    }
}
