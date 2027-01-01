package com.bukkubukku.presentation.party.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.component.BukkuIconButton
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_party_copy_22
import com.bukkubukku.resources.party_invite_code_label
import com.bukkubukku.resources.party_invite_copy
import org.jetbrains.compose.resources.stringResource

private val CardShape = RoundedCornerShape(20.dp)

// 피그마 link: 흰 카드 안에 "초대 코드", 숫자 8자리, 오른쪽 복사 버튼
@Composable
fun InviteCodeCard(
    inviteCode: String,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shadow = BukkuTheme.shadows.shadowCard

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .dropShadow(CardShape, shadow.drop)
            .background(BukkuTheme.colors.bgWindow, CardShape)
            .innerShadow(CardShape, shadow.inner)
            .padding(start = 20.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 16.dp, bottom = 14.dp),
        ) {
            BukkuText(
                text = stringResource(Res.string.party_invite_code_label),
                style = BukkuTheme.typography.textCaption,
                color = BukkuTheme.colors.textPrimary,
            )
            BukkuText(
                text = inviteCode,
                modifier = Modifier.padding(top = 4.dp),
                style = BukkuTheme.typography.titlePage,
                color = BukkuTheme.colors.textPrimary,
            )
        }
        BukkuIconButton(
            icon = Res.drawable.ic_party_copy_22,
            contentDescription = stringResource(Res.string.party_invite_copy),
            onClick = onCopyClick,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun InviteCodeCardPreview() {
    BukkuTheme {
        Box(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(20.dp),
        ) {
            InviteCodeCard(
                inviteCode = "48271935",
                onCopyClick = {},
            )
        }
    }
}
