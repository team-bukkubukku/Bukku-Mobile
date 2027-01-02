package com.bukkubukku.presentation.dressup.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.dressup.model.ClothesUiModel

private val WornClothesShape = RoundedCornerShape(16.dp)

/**
 * 지금 입고 있는 옷을 세로로 보여 주는 목록
 *
 * 옷 입히기 화면의 캐릭터 오른쪽에 사용
 *
 * @param clothes 위에서부터 보여줄 옷
 */
@Composable
fun DressUpWornClothes(
    clothes: List<ClothesUiModel>,
    modifier: Modifier = Modifier,
) {
    if (clothes.isEmpty()) return

    Column(
        modifier = modifier
            .width(56.dp)
            .dropShadow(WornClothesShape, BukkuTheme.shadows.shadowDressUp)
            .background(BukkuTheme.colors.bgWindow, WornClothesShape)
            .padding(vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        clothes.forEach { item ->
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier.size(40.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DressUpWornClothesPreview() {
    val clothes = listOf("블루 셔츠", "와이드 데님", "브라운 자켓", "실버 플랫").mapIndexed { index, name ->
        ClothesUiModel(clothesId = index.toLong(), name = name, imageUrl = null)
    }

    BukkuTheme {
        Row(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreenDressUp)
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            DressUpWornClothes(clothes = clothes)
            DressUpWornClothes(clothes = clothes.take(1))
        }
    }
}
