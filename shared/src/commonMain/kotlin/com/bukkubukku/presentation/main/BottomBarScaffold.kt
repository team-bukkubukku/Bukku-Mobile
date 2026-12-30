package com.bukkubukku.presentation.main

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.component.bukkuToastAnchor
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.main.navigation.MainTab

private const val BOTTOM_BAR_KEY = "bottomBar"

val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope> {
    error("No SharedTransitionScope provided")
}

/**
 * 하단 바가 있는 화면을 감싸는 컴포저블
 *
 * 하단 바가 있는 화면끼리 이동할 때 바는 제자리에 고정
 *
 * @param paddingValues MainNavHost에서 받은 여백
 * @param onTabClick 탭을 눌렀을 때 실행할 동작
 * @param content 하단 바 높이만큼의 여백을 받아 그리는 화면
 */
@Composable
fun AnimatedVisibilityScope.BottomBarScaffold(
    paddingValues: PaddingValues,
    onTabClick: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier
            .background(BukkuTheme.colors.gradientScreen)
            .padding(top = paddingValues.calculateTopPadding()),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            with(LocalSharedTransitionScope.current) {
                MainBottomBar(
                    onTabClick = onTabClick,
                    modifier = Modifier
                        .sharedElement(
                            sharedContentState = rememberSharedContentState(BOTTOM_BAR_KEY),
                            animatedVisibilityScope = this@BottomBarScaffold,
                        )
                        .bukkuToastAnchor()
                        .padding(bottom = paddingValues.calculateBottomPadding()),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier.consumeWindowInsets(
                WindowInsets(bottom = innerPadding.calculateBottomPadding()),
            ),
        ) {
            content(innerPadding)
        }
    }
}
