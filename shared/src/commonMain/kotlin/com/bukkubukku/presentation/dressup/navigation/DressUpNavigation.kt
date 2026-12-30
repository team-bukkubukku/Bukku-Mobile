package com.bukkubukku.presentation.dressup.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.dressup.DressUpRoute
import com.bukkubukku.presentation.main.navigation.Route
import kotlinx.serialization.Serializable

// 04-01 친구 꾸미기
@Serializable
data object DressUp : Route

fun NavController.navigateToDressUp(navOptions: NavOptions? = null) {
    navigate(DressUp, navOptions)
}

fun NavGraphBuilder.dressUpNavGraph(
    paddingValues: PaddingValues,
) {
    composable<DressUp> {
        DressUpRoute(
            modifier = Modifier.padding(paddingValues),
        )
    }
}
