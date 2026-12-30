package com.bukkubukku.presentation.party.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuIconButton
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_party_chevron_right_16
import com.bukkubukku.resources.ic_party_enter_22
import com.bukkubukku.resources.ic_party_plus_22
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private val ActionCardShape = RoundedCornerShape(20.dp)

// 파티 카드와 같은 그림자, 이 화면에서만 써서 테마 토큰 대신 파일 안에 둠
private val ActionCardDropShadow = Shadow(
    radius = 26.dp,
    color = Color(0x1F2B4A66),
    offset = DpOffset(0.dp, 8.dp),
)
private val ActionCardInnerShadow = Shadow(
    radius = 0.dp,
    color = Color(0xFFFFFFFF),
    offset = DpOffset(0.dp, 1.dp),
)

@Composable
fun PartyActionCard(
    icon: DrawableResource,
    title: String,
    caption: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp) // 기본은 피그마 72, 글꼴을 크게 하면 늘어남
            .dropShadow(ActionCardShape, ActionCardDropShadow)
            .background(BukkuTheme.colors.bgWindow, ActionCardShape)
            .innerShadow(ActionCardShape, ActionCardInnerShadow)
            .noRippleClickable(onClick = onClick)
            .padding(start = 14.dp, top = 12.dp, end = 13.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 카드 전체가 하나의 버튼이라 동그라미는 화면 읽기에서 따로 읽지 않음
        Box(modifier = Modifier.clearAndSetSemantics {}) {
            BukkuIconButton(
                icon = icon,
                contentDescription = null,
                onClick = onClick,
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BukkuText(
                text = title,
                style = BukkuTheme.typography.titleAction,
                color = BukkuTheme.colors.textPrimary,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
            BukkuText(
                text = caption,
                style = BukkuTheme.typography.textCaption,
                color = BukkuTheme.colors.textSecondary,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
        // 아이콘 파일 색(#6B7789)이 피그마 값이라 tint 없이 그대로 사용
        Image(
            painter = painterResource(Res.drawable.ic_party_chevron_right_16),
            contentDescription = null,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PartyActionCardPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PartyActionCard(
                icon = Res.drawable.ic_party_plus_22,
                title = "파티 만들기",
                caption = "우리만의 파티를 시작해요",
                onClick = {},
            )
            PartyActionCard(
                icon = Res.drawable.ic_party_enter_22,
                title = "파티 참여하기",
                caption = "친구에게 받은 초대 코드를 입력해요",
                onClick = {},
            )
        }
    }
}
