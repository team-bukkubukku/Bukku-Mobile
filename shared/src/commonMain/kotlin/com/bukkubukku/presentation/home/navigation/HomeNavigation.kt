package com.bukkubukku.presentation.home.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.home.HomeRoute
import com.bukkubukku.presentation.main.BottomBarScaffold
import com.bukkubukku.presentation.main.navigation.MainTab
import com.bukkubukku.presentation.main.navigation.PartyRoute
import com.bukkubukku.presentation.main.navigation.navigateSingleTop
import kotlinx.serialization.Serializable

// 03-01 파티 홈 (하단 탭)
@Serializable
data class Home(override val partyId: Long) : PartyRoute

fun NavController.navigateToHome(partyId: Long, builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(Home(partyId), builder)
}

fun NavGraphBuilder.homeNavGraph(
    paddingValues: PaddingValues,
    navigateToTab: (MainTab) -> Unit,
) {
    composable<Home> {
        BottomBarScaffold(
            paddingValues = paddingValues,
            onTabClick = navigateToTab,
        ) { contentPadding ->
            HomeRoute(
                modifier = Modifier.padding(contentPadding),
            )
        }
    }
}
