package com.bukkubukku.presentation.dressup.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.dressup_closet_add
import com.bukkubukku.resources.ic_dressup_plus_40
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val AddClothesCardShape = RoundedCornerShape(14.dp)

/**
 * 새 옷 등록으로 이동하는 옷 추가 카드
 *
 * 옷장 목록의 맨 앞에 사용
 *
 * @param onClick 카드를 눌렀을 때 실행할 동작
 */
@Composable
fun DressUpAddClothesCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(84.dp)
            .heightIn(min = 108.dp)
            .background(BukkuTheme.colors.brandBlueSoft, AddClothesCardShape)
            .noRippleClickable(onClick = onClick)
            .padding(top = 22.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_dressup_plus_40),
            contentDescription = null,
        )
        BukkuText(
            text = stringResource(Res.string.dressup_closet_add),
            style = BukkuTheme.typography.textLabel,
            color = BukkuTheme.colors.brandBlue,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DressUpAddClothesCardPreview() {
    BukkuTheme {
        Box(modifier = Modifier.padding(20.dp)) {
            DressUpAddClothesCard(onClick = {})
        }
    }
}
