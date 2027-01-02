package com.bukkubukku.presentation.dressroom.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.dressroom_more
import com.bukkubukku.resources.ic_dressroom_more_40
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val HorizontalButtonShape = RoundedCornerShape(2.dp)

enum class DressroomMoreButtonDirection {
    Horizontal,
    Vertical,
}

/**
 * 더보기 메뉴를 여는 점 세 개 버튼
 *
 * 코디 옆에는 가로, 상단 바에는 세로 방향 사용
 *
 * @param onClick 버튼을 눌렀을 때 실행할 동작
 * @param direction 점 세 개가 놓이는 방향
 */
@Composable
fun DressroomMoreButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    direction: DressroomMoreButtonDirection = DressroomMoreButtonDirection.Horizontal,
) {
    val description = stringResource(Res.string.dressroom_more)

    when (direction) {
        DressroomMoreButtonDirection.Horizontal -> Box(
            modifier = modifier
                .size(width = 32.dp, height = 24.dp)
                .dropShadow(HorizontalButtonShape, BukkuTheme.shadows.shadowSmall)
                .background(BukkuTheme.colors.bgDesktop, HorizontalButtonShape)
                .noRippleClickable(onClick = onClick)
                .semantics { contentDescription = description },
            contentAlignment = Alignment.Center,
        ) {
            BukkuText(
                text = "⋯",
                modifier = Modifier.clearAndSetSemantics {},
                style = BukkuTheme.typography.textCaption,
                color = BukkuTheme.colors.textPrimary,
            )
        }

        DressroomMoreButtonDirection.Vertical -> Image(
            painter = painterResource(Res.drawable.ic_dressroom_more_40),
            contentDescription = description,
            modifier = modifier
                .size(40.dp)
                .noRippleClickable(onClick = onClick),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DressroomMoreButtonPreview() {
    BukkuTheme {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DressroomMoreButton(onClick = {})
            DressroomMoreButton(
                onClick = {},
                direction = DressroomMoreButtonDirection.Vertical,
            )
        }
    }
}
