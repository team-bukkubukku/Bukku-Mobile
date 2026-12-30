package com.bukkubukku.presentation.dressup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme

// TODO: 코디 입히기 담당자가 Contract, ViewModel과 함께 교체
@Composable
fun DressUpRoute(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        BukkuText(
            text = "코디 입히기",
            style = BukkuTheme.typography.titlePage,
            color = BukkuTheme.colors.textPrimary,
        )
    }
}
