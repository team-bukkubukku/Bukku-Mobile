package com.bukkubukku.presentation.minihome

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bukkubukku.core.designsystem.theme.BukkuTheme

// TODO: 미니홈피 담당자가 Contract, ViewModel과 함께 교체
@Composable
fun MiniHomeRoute(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "내 미니홈피",
            style = BukkuTheme.typography.screenTitle,
            color = BukkuTheme.colors.coolGray950,
        )
    }
}
