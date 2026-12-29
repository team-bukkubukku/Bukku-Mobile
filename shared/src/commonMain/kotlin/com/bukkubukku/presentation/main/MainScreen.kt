package com.bukkubukku.presentation.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.bukkubukku.core.designsystem.component.BukkuToastHost
import com.bukkubukku.core.designsystem.component.LocalBukkuToastState
import com.bukkubukku.core.designsystem.component.bukkuToastAnchor
import com.bukkubukku.core.designsystem.component.rememberBukkuToastState
import com.bukkubukku.presentation.main.navigation.MainNavHost
import com.bukkubukku.presentation.main.navigation.MainNavigator

@Composable
fun MainScreen(
    navigator: MainNavigator,
    modifier: Modifier = Modifier,
) {
    val toastState = rememberBukkuToastState()

    CompositionLocalProvider(LocalBukkuToastState provides toastState) {
        Box(modifier = modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    if (navigator.shouldShowBottomBar()) {
                        MainBottomBar(
                            currentTab = navigator.currentTab(),
                            onTabClick = navigator::navigateToTab,
                            modifier = Modifier.bukkuToastAnchor(),
                        )
                    }
                },
            ) { innerPadding ->
                MainNavHost(
                    navigator = navigator,
                    paddingValues = innerPadding,
                )
            }
            BukkuToastHost(modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}
