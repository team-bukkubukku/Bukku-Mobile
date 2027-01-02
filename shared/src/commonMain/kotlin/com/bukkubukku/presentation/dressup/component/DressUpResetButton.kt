package com.bukkubukku.presentation.dressup.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.dressup_reset
import com.bukkubukku.resources.ic_dressup_reset_16
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 입힌 옷을 모두 벗기는 초기화 버튼
 *
 * 옷 입히기 화면의 상단 바 오른쪽에 사용
 *
 * @param onClick 버튼을 눌렀을 때 실행할 동작
 */
@Composable
fun DressUpResetButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .dropShadow(CircleShape, BukkuTheme.shadows.shadowDressUp)
            .background(BukkuTheme.colors.gradientGlass, CircleShape)
            .noRippleClickable(onClick = onClick)
            .semantics { role = Role.Button }
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_dressup_reset_16),
            contentDescription = null,
        )
        BukkuText(
            text = stringResource(Res.string.dressup_reset),
            style = BukkuTheme.typography.textLabelStrong,
            color = BukkuTheme.colors.textPrimary,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DressUpResetButtonPreview() {
    BukkuTheme {
        Box(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreenDressUp)
                .padding(20.dp),
        ) {
            DressUpResetButton(onClick = {})
        }
    }
}
