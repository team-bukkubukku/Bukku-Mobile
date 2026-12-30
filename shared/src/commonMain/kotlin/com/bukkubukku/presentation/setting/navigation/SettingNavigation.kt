package com.bukkubukku.presentation.setting.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.main.navigation.Route
import com.bukkubukku.presentation.setting.SettingRoute
import kotlinx.serialization.Serializable

// 07-01 설정
@Serializable
data object Setting : Route

fun NavController.navigateToSetting(navOptions: NavOptions? = null) {
    navigate(Setting, navOptions)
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
