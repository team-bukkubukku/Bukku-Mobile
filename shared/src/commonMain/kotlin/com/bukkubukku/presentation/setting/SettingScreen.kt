package com.bukkubukku.presentation.setting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme

// TODO: 설정 담당자가 Contract, ViewModel과 함께 교체
@Composable
fun SettingRoute(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        BukkuText(
            text = "설정",
            style = BukkuTheme.typography.titlePage,
            color = BukkuTheme.colors.textPrimary,
        )
    }
}
