package com.bukkubukku.presentation.login.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.login.LoginRoute
import com.bukkubukku.presentation.main.navigation.Route
import com.bukkubukku.presentation.main.navigation.navigateSingleTop
import kotlinx.serialization.Serializable

// 00-02 소셜 로그인
@Serializable
data object Login : Route

fun NavController.navigateToLogin(builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(Login, builder)
}

fun NavGraphBuilder.loginNavGraph(
    paddingValues: PaddingValues,
) {
    composable<Login> {
        LoginRoute(
            modifier = Modifier.padding(paddingValues),
        )
    }
}
