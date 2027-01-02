package com.bukkubukku.presentation.dressup.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_dressup_check_22
import org.jetbrains.compose.resources.painterResource

private val ClothesCardShape = RoundedCornerShape(14.dp)

/**
 * 옷장에 있는 옷 하나를 보여 주는 카드
 *
 * @param name 옷 이름
 * @param imageUrl 옷 이미지 주소
 * @param onClick 카드를 눌렀을 때 실행할 동작
 * @param isSelected 지금 입고 있는 옷인지 여부
 */
@Composable
fun DressUpClothesCard(
    name: String,
    imageUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
) {
    Column(
        modifier = modifier
            .width(84.dp)
            .heightIn(min = 108.dp)
            .noRippleClickable(onClick = onClick)
            .semantics { selected = isSelected },
        verticalArrangement = Arrangement.spacedBy(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(ClothesCardShape)
                .background(BukkuTheme.colors.bgClothesCard),
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
            )
            if (isSelected) {
                Image(
                    painter = painterResource(Res.drawable.ic_dressup_check_22),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                )
            }
        }
        BukkuText(
            text = name,
            modifier = Modifier.requiredWidth(92.dp),
            style = BukkuTheme.typography.textCaption,
            color = BukkuTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DressUpClothesCardPreview() {
    BukkuTheme {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DressUpClothesCard(
                name = "블루 셔츠",
                imageUrl = null,
                onClick = {},
            )
            DressUpClothesCard(
                name = "스웨트 셔츠",
                imageUrl = null,
                onClick = {},
                isSelected = true,
            )
            DressUpClothesCard(
                name = "이름이 아주 긴 브라운 블레이저",
                imageUrl = null,
                onClick = {},
            )
        }
    }
}
