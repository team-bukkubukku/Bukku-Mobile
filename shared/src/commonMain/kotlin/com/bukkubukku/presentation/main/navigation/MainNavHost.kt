package com.bukkubukku.presentation.main.navigation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import com.bukkubukku.presentation.dressroom.navigation.friendDressroomNavGraph
import com.bukkubukku.presentation.dressroom.navigation.myDressroomNavGraph
import com.bukkubukku.presentation.dressup.navigation.dressUpNavGraph
import com.bukkubukku.presentation.home.navigation.homeNavGraph
import com.bukkubukku.presentation.intro.navigation.introNavGraph
import com.bukkubukku.presentation.login.navigation.loginNavGraph
import com.bukkubukku.presentation.party.navigation.PartyCreate
import com.bukkubukku.presentation.party.navigation.PartyList
import com.bukkubukku.presentation.party.navigation.navigateToPartyCreate
import com.bukkubukku.presentation.party.navigation.partyCreateNavGraph
import com.bukkubukku.presentation.party.navigation.partyInviteNavGraph
import com.bukkubukku.presentation.party.navigation.partyListNavGraph
import com.bukkubukku.presentation.profile.navigation.facePhotoSelectNavGraph
import com.bukkubukku.presentation.setting.navigation.settingNavGraph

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
        introNavGraph(
            paddingValues = paddingValues,
            navigateToPartyList = { navigator.navigateAndClearStack(PartyList) },
        )
        loginNavGraph(paddingValues = paddingValues)
        partyListNavGraph(
            paddingValues = paddingValues,
            navigateToPartyCreate = { navigator.navController.navigateToPartyCreate() },
        )
        partyCreateNavGraph(
            paddingValues = paddingValues,
            navigateUp = { navigator.navigateUp<PartyCreate>() },
        )
        partyInviteNavGraph(
            paddingValues = paddingValues,
            navigateToParty = navigator::navigateToParty,
        )
        facePhotoSelectNavGraph(paddingValues = paddingValues)
        homeNavGraph(
            paddingValues = paddingValues,
            navigateToTab = navigator::navigateToTab,
        )
        dressUpNavGraph(paddingValues = paddingValues)
        myDressroomNavGraph(
            paddingValues = paddingValues,
            navigateToTab = navigator::navigateToTab,
        )
        friendDressroomNavGraph(
            paddingValues = paddingValues,
            navigateToTab = navigator::navigateToTab,
        )
        settingNavGraph(paddingValues = paddingValues)
    }
}
