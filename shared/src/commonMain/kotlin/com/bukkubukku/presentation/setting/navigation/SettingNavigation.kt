package com.bukkubukku.presentation.setting.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.main.navigation.Route
import com.bukkubukku.presentation.main.navigation.navigateSingleTop
import com.bukkubukku.presentation.setting.SettingRoute
import kotlinx.serialization.Serializable

// 07-01 설정
@Serializable
data object Setting : Route

fun NavController.navigateToSetting(builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(Setting, builder)
}

fun NavGraphBuilder.settingNavGraph(
    paddingValues: PaddingValues,
) {
    composable<Setting> {
        SettingRoute(
            modifier = Modifier.padding(paddingValues),
        )
    }
}
