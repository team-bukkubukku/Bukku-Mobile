package com.bukkubukku.presentation.party.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.main.navigation.Route
import com.bukkubukku.presentation.main.navigation.navigateSingleTop
import com.bukkubukku.presentation.party.PartyListRoute
import kotlinx.serialization.Serializable

// 01-01 내 파티 목록 (하단 탭)
@Serializable
data object PartyList : Route

fun NavController.navigateToPartyList(builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(PartyList, builder)
}

fun NavGraphBuilder.partyListNavGraph(
    paddingValues: PaddingValues,
    navigateToPartyCreate: () -> Unit,
) {
    composable<PartyList> {
        PartyListRoute(
            navigateToPartyCreate = navigateToPartyCreate,
            modifier = Modifier.padding(paddingValues),
        )
    }
}
