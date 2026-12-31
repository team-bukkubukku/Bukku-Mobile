package com.bukkubukku.presentation.dressroom.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.dressroom.MyDressroomRoute
import com.bukkubukku.presentation.main.BottomBarScaffold
import com.bukkubukku.presentation.main.navigation.MainTab
import com.bukkubukku.presentation.main.navigation.PartyRoute
import com.bukkubukku.presentation.main.navigation.navigateSingleTop
import kotlinx.serialization.Serializable

// 05-02 내 드레스룸 (하단 탭)
@Serializable
data class MyDressroom(override val partyId: Long) : PartyRoute

fun NavController.navigateToMyDressroom(partyId: Long, builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(MyDressroom(partyId), builder)
}

fun NavGraphBuilder.myDressroomNavGraph(
    paddingValues: PaddingValues,
    navigateToTab: (MainTab) -> Unit,
) {
    composable<MyDressroom> {
        BottomBarScaffold(
            paddingValues = paddingValues,
            onTabClick = navigateToTab,
        ) { contentPadding ->
            MyDressroomRoute(
                modifier = Modifier.padding(contentPadding),
            )
        }
    }
}
