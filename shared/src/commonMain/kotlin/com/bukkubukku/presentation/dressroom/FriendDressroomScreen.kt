package com.bukkubukku.presentation.dressroom

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import dev.zacsweers.metrox.viewmodel.metroViewModel

// TODO: 친구 드레스룸 담당자가 Contract와 함께 교체
@Composable
fun FriendDressroomRoute(
    modifier: Modifier = Modifier,
    viewModel: FriendDressroomViewModel = metroViewModel(),
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        BukkuText(
            text = "친구 드레스룸",
            style = BukkuTheme.typography.titlePage,
            color = BukkuTheme.colors.textPrimary,
        )
    }
}
