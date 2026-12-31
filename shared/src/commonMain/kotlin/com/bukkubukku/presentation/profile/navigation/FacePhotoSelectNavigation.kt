package com.bukkubukku.presentation.profile.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import com.bukkubukku.presentation.main.navigation.Route
import com.bukkubukku.presentation.main.navigation.navigateSingleTop
import com.bukkubukku.presentation.profile.FacePhotoSelectRoute
import kotlinx.serialization.Serializable

// 02-03 얼굴 사진 선택
@Serializable
data object FacePhotoSelect : Route

fun NavController.navigateToFacePhotoSelect(builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(FacePhotoSelect, builder)
}

fun NavGraphBuilder.facePhotoSelectNavGraph(
    paddingValues: PaddingValues,
) {
    composable<FacePhotoSelect> {
        FacePhotoSelectRoute(
            modifier = Modifier.padding(paddingValues),
        )
    }
}
