package com.bukkubukku.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.main.navigation.MainTab
import org.jetbrains.compose.resources.stringResource

// 와이어프레임 WF/BottomNav, 디자인 나오면 교체
@Composable
fun MainBottomBar(
    currentTab: MainTab?,
    onTabClick: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(BukkuTheme.colors.bgWindow)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = BukkuTheme.colors.lineSoft)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = tab == currentTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .noRippleClickable { onTabClick(tab) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(tab.label),
                        style = if (isSelected) BukkuTheme.typography.textLabelStrong else BukkuTheme.typography.textCaption,
                        color = if (isSelected) BukkuTheme.colors.textPrimary else BukkuTheme.colors.textSecondary,
                        maxLines = 1,
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(BukkuTheme.colors.textPrimary),
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainBottomBarPreview() {
    BukkuTheme {
        MainBottomBar(
            currentTab = MainTab.PARTY_LIST,
            onTabClick = {},
        )
    }
}
