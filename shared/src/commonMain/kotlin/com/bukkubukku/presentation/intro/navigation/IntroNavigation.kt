package com.bukkubukku.presentation.intro.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.intro.IntroRoute
import com.bukkubukku.presentation.main.navigation.Route
import kotlinx.serialization.Serializable

// 00-01 앱 시작
@Serializable
data object Intro : Route

fun NavGraphBuilder.introNavGraph(
    paddingValues: PaddingValues,
    navigateToPartyList: () -> Unit,
) {
    composable<Intro> {
        IntroRoute(
            navigateToPartyList = navigateToPartyList,
            modifier = Modifier.padding(paddingValues),
        )
    }
}
