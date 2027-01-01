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
import com.bukkubukku.presentation.party.PartyCreateRoute
import kotlinx.serialization.Serializable

// 01-02 파티 만들기
@Serializable
data object PartyCreate : Route

fun NavController.navigateToPartyCreate(builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(PartyCreate, builder)
}

fun NavGraphBuilder.partyCreateNavGraph(
    paddingValues: PaddingValues,
    navigateUp: () -> Unit,
) {
    composable<PartyCreate> {
        PartyCreateRoute(
            navigateUp = navigateUp,
            modifier = Modifier.padding(paddingValues),
        )
    }
}
