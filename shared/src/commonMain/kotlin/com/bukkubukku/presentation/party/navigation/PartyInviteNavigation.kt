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
import com.bukkubukku.presentation.party.PartyInviteRoute
import kotlinx.serialization.Serializable

// 01-03 초대 코드 공유 (파티를 만든 직후)
@Serializable
data class PartyInvite(val partyId: Long) : Route

fun NavController.navigateToPartyInvite(partyId: Long, builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(PartyInvite(partyId), builder)
}

fun NavGraphBuilder.partyInviteNavGraph(
    paddingValues: PaddingValues,
    navigateToParty: (Long) -> Unit,
) {
    composable<PartyInvite> {
        PartyInviteRoute(
            navigateToParty = navigateToParty,
            modifier = Modifier.padding(paddingValues),
        )
    }
}
