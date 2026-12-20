package com.bukkubukku.presentation.minihome.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.main.navigation.Route
import com.bukkubukku.presentation.minihome.MiniHomeRoute
import kotlinx.serialization.Serializable

// C06 내 드레스룸 (하단 탭)
@Serializable
data object MyMiniHome : Route

fun NavController.navigateToMyMiniHome(navOptions: NavOptions? = null) {
    navigate(MyMiniHome, navOptions)
}

fun NavGraphBuilder.myMiniHomeNavGraph(
    paddingValues: PaddingValues,
) {
    composable<MyMiniHome> {
        MiniHomeRoute(
            modifier = Modifier.padding(paddingValues),
        )
    }
}
