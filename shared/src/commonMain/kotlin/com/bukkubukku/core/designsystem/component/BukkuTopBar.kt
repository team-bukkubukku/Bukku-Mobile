package com.bukkubukku.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_back_22
import com.bukkubukku.resources.ic_x_22
import com.bukkubukku.resources.top_bar_back
import com.bukkubukku.resources.top_bar_close
import org.jetbrains.compose.resources.stringResource

enum class BukkuTopBarNavigation {
    Back,
    Close,
}

@Composable
fun BukkuTopBar(
    title: String,
    onNavigationClick: () -> Unit,
    modifier: Modifier = Modifier,
    navigation: BukkuTopBarNavigation = BukkuTopBarNavigation.Back,
    step: String? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        BukkuIconButton(
            icon = when (navigation) {
                BukkuTopBarNavigation.Back -> Res.drawable.ic_back_22
                BukkuTopBarNavigation.Close -> Res.drawable.ic_x_22
            },
            contentDescription = when (navigation) {
                BukkuTopBarNavigation.Back -> stringResource(Res.string.top_bar_back)
                BukkuTopBarNavigation.Close -> stringResource(Res.string.top_bar_close)
            },
            onClick = onNavigationClick,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 14.dp),
        )
        BukkuText(
            text = title,
            // 긴 제목이 왼쪽 버튼과 겹치지 않도록 버튼 너비만큼 양옆 비움
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 58.dp),
            style = BukkuTheme.typography.titleSection,
            color = BukkuTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        if (step != null) {
            BukkuText(
                text = step,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 42.dp),
                style = BukkuTheme.typography.numberTag,
                color = BukkuTheme.colors.textSecondary,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun BukkuTopBarPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier.background(BukkuTheme.colors.gradientScreen),
        ) {
            BukkuTopBar(
                title = "초대장",
                onNavigationClick = {},
                navigation = BukkuTopBarNavigation.Close,
            )
            BukkuTopBar(
                title = "알림",
                onNavigationClick = {},
            )
            BukkuTopBar(
                title = "얼굴 사진 등록",
                onNavigationClick = {},
                step = "2/2",
            )
            BukkuTopBar(
                title = "얼굴 사진 등록",
                onNavigationClick = {},
                navigation = BukkuTopBarNavigation.Close,
                step = "2/2",
            )
        }
    }
}
