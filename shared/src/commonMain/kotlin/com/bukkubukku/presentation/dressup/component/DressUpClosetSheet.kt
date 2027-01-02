package com.bukkubukku.presentation.dressup.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuButton
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.dressup.model.ClothesCategory
import com.bukkubukku.presentation.dressup.model.ClothesUiModel
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.dressup_closet_empty_add
import com.bukkubukku.resources.dressup_closet_empty_body
import com.bukkubukku.resources.dressup_closet_empty_title
import com.bukkubukku.resources.dressup_closet_submit
import com.bukkubukku.resources.dressup_closet_title
import com.bukkubukku.resources.ic_dressup_hanger_44
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * 파티 옷장의 옷을 종류별로 보여 주는 시트
 *
 * 옷 입히기 화면의 아래쪽에 사용
 *
 * @param clothes 선택한 종류의 옷 목록
 * @param selectedCategory 선택한 옷 종류
 * @param wornClothesIds 지금 입고 있는 옷의 id
 * @param onCategoryClick 옷 종류 탭을 눌렀을 때 실행할 동작
 * @param onClothesClick 옷을 눌렀을 때 실행할 동작
 * @param onAddClick 옷 추가 카드나 첫 옷 담기 버튼을 눌렀을 때 실행할 동작
 * @param onSubmitClick 갈아입히기 버튼을 눌렀을 때 실행할 동작
 * @param isEmpty 옷 목록 대신 빈 옷장 안내를 보여줄지 여부
 */
@Composable
fun DressUpClosetSheet(
    clothes: List<ClothesUiModel>,
    selectedCategory: ClothesCategory,
    wornClothesIds: Set<Long>,
    onCategoryClick: (ClothesCategory) -> Unit,
    onClothesClick: (ClothesUiModel) -> Unit,
    onAddClick: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEmpty: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .dropShadow(SheetShape, BukkuTheme.shadows.shadowDressUp)
            .background(BukkuTheme.colors.bgWindow, SheetShape)
            .padding(top = 14.dp, bottom = 40.dp),
    ) {
        BukkuText(
            text = stringResource(Res.string.dressup_closet_title),
            modifier = Modifier.padding(horizontal = 24.dp),
            style = BukkuTheme.typography.titleSection,
            color = BukkuTheme.colors.textPrimary,
            maxLines = 1,
        )
        Row(modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 12.dp)) {
            ClothesCategory.entries.forEach { category ->
                CategoryTab(
                    label = stringResource(category.label),
                    isSelected = category == selectedCategory,
                    onClick = { onCategoryClick(category) },
                )
            }
        }
        if (isEmpty) {
            EmptyCloset(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 40.dp),
            )
            BukkuButton(
                text = stringResource(Res.string.dressup_closet_empty_add),
                onClick = onAddClick,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .height(52.dp),
            )
        } else {
            key(selectedCategory) {
                ClothesRow(
                    clothes = clothes,
                    wornClothesIds = wornClothesIds,
                    canAdd = selectedCategory != ClothesCategory.Shoes,
                    onClothesClick = onClothesClick,
                    onAddClick = onAddClick,
                    modifier = Modifier.padding(bottom = 32.dp),
                )
            }
            BukkuButton(
                text = stringResource(Res.string.dressup_closet_submit),
                onClick = onSubmitClick,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .height(52.dp),
            )
        }
    }
}

@Composable
private fun CategoryTab(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BukkuTheme.colors
    val typography = BukkuTheme.typography

    Column(
        modifier = modifier
            .widthIn(min = 62.dp)
            .noRippleClickable(onClick = onClick)
            .semantics {
                role = Role.Tab
                selected = isSelected
            }
            .padding(start = 12.dp, top = 8.dp)
            .wrapContentWidth(Alignment.Start)
            .width(IntrinsicSize.Max),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BukkuText(
            text = label,
            style = if (isSelected) typography.textLabelStrong else typography.textCaption,
            color = if (isSelected) colors.brandBlue else colors.textSecondary,
            maxLines = 1,
        )
        Spacer(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(4.dp)
                .then(if (isSelected) Modifier.background(colors.brandBlue, CircleShape) else Modifier),
        )
    }
}

@Composable
private fun ClothesRow(
    clothes: List<ClothesUiModel>,
    wornClothesIds: Set<Long>,
    canAdd: Boolean,
    onClothesClick: (ClothesUiModel) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (canAdd) {
            item { DressUpAddClothesCard(onClick = onAddClick) }
        }
        items(
            items = clothes,
            key = { it.clothesId },
        ) { item ->
            DressUpClothesCard(
                name = item.name,
                imageUrl = item.imageUrl,
                onClick = { onClothesClick(item) },
                isSelected = item.clothesId in wornClothesIds,
            )
        }
    }
}

@Composable
private fun EmptyCloset(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_dressup_hanger_44),
            contentDescription = null,
        )
        BukkuText(
            text = stringResource(Res.string.dressup_closet_empty_title),
            style = BukkuTheme.typography.textBodyStrong,
            color = BukkuTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        BukkuText(
            text = stringResource(Res.string.dressup_closet_empty_body),
            style = BukkuTheme.typography.textCaption,
            color = BukkuTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun DressUpClosetSheetPreview() {
    val clothes = listOf("블루 셔츠", "스웨트 셔츠", "하늘색 티", "체리 티", "네이비 니트").mapIndexed { index, name ->
        ClothesUiModel(clothesId = index.toLong(), name = name, imageUrl = null)
    }

    BukkuTheme {
        Box(modifier = Modifier.padding(top = 20.dp)) {
            DressUpClosetSheet(
                clothes = clothes,
                selectedCategory = ClothesCategory.Top,
                wornClothesIds = setOf(0L),
                onCategoryClick = {},
                onClothesClick = {},
                onAddClick = {},
                onSubmitClick = {},
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun DressUpClosetSheetShoesPreview() {
    val clothes = listOf("블랙 부츠", "블랙 롱부츠", "메리제인", "실버 플랫").mapIndexed { index, name ->
        ClothesUiModel(clothesId = index.toLong(), name = name, imageUrl = null)
    }

    BukkuTheme {
        Box(modifier = Modifier.padding(top = 20.dp)) {
            DressUpClosetSheet(
                clothes = clothes,
                selectedCategory = ClothesCategory.Shoes,
                wornClothesIds = emptySet(),
                onCategoryClick = {},
                onClothesClick = {},
                onAddClick = {},
                onSubmitClick = {},
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun DressUpClosetSheetEmptyPreview() {
    BukkuTheme {
        Box(modifier = Modifier.padding(top = 20.dp)) {
            DressUpClosetSheet(
                clothes = emptyList(),
                selectedCategory = ClothesCategory.Top,
                wornClothesIds = emptySet(),
                onCategoryClick = {},
                onClothesClick = {},
                onAddClick = {},
                onSubmitClick = {},
                isEmpty = true,
            )
        }
    }
}
