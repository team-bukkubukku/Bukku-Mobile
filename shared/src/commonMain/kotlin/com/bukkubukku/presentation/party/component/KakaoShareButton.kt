package com.bukkubukku.presentation.party.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme

// 피그마 button_kakao_share: 카카오 노란색, 이 버튼에서만 써서 테마 토큰 대신 파일 안에 둠
private val KakaoShape = RoundedCornerShape(28.dp)
private val KakaoYellow = Color(0xFFFEE500)
private val KakaoDropShadow = Shadow(
    radius = 12.dp,
    color = Color(0x1F2B4A66),
    offset = DpOffset(0.dp, 4.dp),
)

@Composable
fun KakaoShareButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .dropShadow(KakaoShape, KakaoDropShadow)
            .background(KakaoYellow, KakaoShape)
            .noRippleClickable(onClick = onClick)
            .semantics { role = Role.Button }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        BukkuText(
            text = text,
            style = BukkuTheme.typography.textBodyStrong,
            color = BukkuTheme.colors.textPrimary,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun KakaoShareButtonPreview() {
    BukkuTheme {
        Box(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(20.dp),
        ) {
            KakaoShareButton(
                text = "카카오톡으로 코드 보내기",
                onClick = {},
            )
        }
    }
}
