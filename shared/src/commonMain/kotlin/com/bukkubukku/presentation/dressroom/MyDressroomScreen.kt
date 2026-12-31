package com.bukkubukku.presentation.dressroom

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import dev.zacsweers.metrox.viewmodel.metroViewModel

// TODO: 내 드레스룸 담당자가 Contract와 함께 교체
@Composable
fun MyDressroomRoute(
    modifier: Modifier = Modifier,
    viewModel: MyDressroomViewModel = metroViewModel(),
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "내 드레스룸",
            style = BukkuTheme.typography.titlePage,
            color = BukkuTheme.colors.textPrimary,
        )
    }
}
