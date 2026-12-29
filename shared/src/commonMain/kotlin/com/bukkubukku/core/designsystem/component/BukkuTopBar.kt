package com.bukkubukku.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_back_22
import com.bukkubukku.resources.ic_x_22
import org.jetbrains.compose.resources.painterResource

enum class BukkuTopBarNavigation {
    Back,
    Close,
}

// 유리 동그라미 버튼에서만 쓰는 값이라 테마 토큰 대신 파일 안에 둠
private val BubbleBrush = Brush.verticalGradient(
    0f to Color(0xFFFFFFFF),
    1f to Color(0xFFDCE8F2),
)
private val BubbleGlossBrush = Brush.verticalGradient(
    0f to Color(0xE6FFFFFF),
    1f to Color(0x00FFFFFF),
)
private val BubbleDropShadow = Shadow(
    radius = 10.dp,
    color = Color(0x1F2B4A66),
    offset = DpOffset(0.dp, 4.dp),
)
private val BubbleInnerShadow = Shadow(
    radius = 0.dp,
    color = Color(0xFFFFFFFF),
    offset = DpOffset(0.dp, 1.dp),
)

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
        BubbleButton(
            navigation = navigation,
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

@Composable
private fun BubbleButton(
    navigation: BukkuTopBarNavigation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon = when (navigation) {
        BukkuTopBarNavigation.Back -> Res.drawable.ic_back_22
        BukkuTopBarNavigation.Close -> Res.drawable.ic_x_22
    }
    Box(
        modifier = modifier
            .size(44.dp)
            .dropShadow(CircleShape, BubbleDropShadow)
            .background(BubbleBrush, CircleShape)
            .innerShadow(CircleShape, BubbleInnerShadow)
            .noRippleClickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .padding(start = 8.dp, top = 2.dp)
                .size(width = 28.dp, height = 18.dp)
                .drawBehind { drawOval(BubbleGlossBrush) },
        )
        // 아이콘 파일 색(#1D2733)이 피그마 값이라 tint 없이 그대로 사용
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.align(Alignment.Center),
        )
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
