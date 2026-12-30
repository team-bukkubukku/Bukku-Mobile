package com.bukkubukku.presentation.main.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.bukkubukku.presentation.dressroom.navigation.navigateToMyDressroom
import com.bukkubukku.presentation.home.navigation.navigateToHome
import com.bukkubukku.presentation.party.navigation.PartyList
import com.bukkubukku.presentation.party.navigation.navigateToPartyList

class MainNavigator(
    val navController: NavHostController,
    val startDestination: Route,
) {

    @Composable
    fun currentDestination(): NavDestination? {
        val backStackEntry by navController.currentBackStackEntryAsState()
        return backStackEntry?.destination
    }

    @Composable
    fun currentTab(): MainTab? {
        val destination = currentDestination()
        return MainTab.entries.find { tab -> destination?.hasRoute(tab.route::class) == true }
    }

    @Composable
    fun shouldShowBottomBar(): Boolean = currentTab() != null

    fun navigateToTab(tab: MainTab) {
        val navOptions = navOptions {
            popUpTo<PartyList> { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
        when (tab) {
            MainTab.PARTY_LIST -> navController.navigateToPartyList(navOptions)
            MainTab.HOME -> navController.navigateToHome(navOptions)
            MainTab.MY_DRESSROOM -> navController.navigateToMyDressroom(navOptions)
        }
    }
}

@Composable
fun rememberMainNavigator(
    navController: NavHostController = rememberNavController(),
): MainNavigator = remember(navController) {
    MainNavigator(navController, startDestination = PartyList)
}
