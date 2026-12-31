package com.bukkubukku.presentation.main.navigation

import androidx.navigation.NavController
import androidx.navigation.NavOptionsBuilder

/**
 * 같은 화면이 맨 위에 있으면 새로 쌓지 않고 화면을 여는 함수
 *
 * navigateToXxx 함수를 만들 때 사용
 *
 * @param route 열 화면
 * @param builder popUpTo처럼 추가로 필요한 이동 옵션
 */
fun NavController.navigateSingleTop(
    route: Route,
    builder: NavOptionsBuilder.() -> Unit = {},
) {
    navigate(route) {
        launchSingleTop = true
        builder()
    }
}
