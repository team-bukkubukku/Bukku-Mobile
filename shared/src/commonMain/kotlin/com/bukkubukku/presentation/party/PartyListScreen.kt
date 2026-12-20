package com.bukkubukku.presentation.party

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bukkubukku.core.designsystem.theme.BukkuTheme

// TODO: 내 파티 담당자가 Contract, ViewModel과 함께 교체
@Composable
fun PartyListRoute(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "파티 목록",
            style = BukkuTheme.typography.screenTitle,
            color = BukkuTheme.colors.coolGray950,
        )
    }
}
