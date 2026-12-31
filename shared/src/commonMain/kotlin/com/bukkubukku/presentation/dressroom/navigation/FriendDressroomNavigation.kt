package com.bukkubukku.presentation.dressroom.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.dressroom.FriendDressroomRoute
import com.bukkubukku.presentation.main.BottomBarScaffold
import com.bukkubukku.presentation.main.navigation.MainTab
import com.bukkubukku.presentation.main.navigation.PartyRoute
import com.bukkubukku.presentation.main.navigation.navigateSingleTop
import kotlinx.serialization.Serializable

// 05-01 친구 드레스룸 (하단 바)
@Serializable
data class FriendDressroom(override val partyId: Long) : PartyRoute

fun NavController.navigateToFriendDressroom(partyId: Long, builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(FriendDressroom(partyId), builder)
}

fun NavGraphBuilder.friendDressroomNavGraph(
    paddingValues: PaddingValues,
    navigateToTab: (MainTab) -> Unit,
) {
    composable<FriendDressroom> {
        BottomBarScaffold(
            paddingValues = paddingValues,
            onTabClick = navigateToTab,
        ) { contentPadding ->
            FriendDressroomRoute(
                modifier = Modifier.padding(contentPadding),
            )
        }
    }
}
