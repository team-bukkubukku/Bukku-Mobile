package com.bukkubukku.presentation.dressup.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.dressup.model.ClothesCategory
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 옷장에 보여 줄 옷 종류를 고르는 세로 버튼 목록
 *
 * 옷 입히기 화면의 캐릭터 왼쪽에 사용
 *
 * @param selectedCategory 선택한 옷 종류
 * @param onCategoryClick 옷 종류를 눌렀을 때 실행할 동작
 */
@Composable
fun DressUpCategoryButtons(
    selectedCategory: ClothesCategory?,
    onCategoryClick: (ClothesCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ClothesCategory.entries.forEach { category ->
            CategoryButton(
                category = category,
                isSelected = category == selectedCategory,
                onClick = { onCategoryClick(category) },
            )
        }
    }
}

@Composable
private fun CategoryButton(
    category: ClothesCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BukkuTheme.colors

    Icon(
        painter = painterResource(category.icon),
        contentDescription = stringResource(category.label),
        modifier = modifier
            .size(48.dp)
            .dropShadow(CircleShape, BukkuTheme.shadows.shadowDressUp)
            .background(if (isSelected) colors.gradientPrimary else colors.gradientGlass, CircleShape)
            .noRippleClickable(onClick = onClick)
            .semantics {
                role = Role.Tab
                selected = isSelected
            }
            .padding(12.dp),
        tint = if (isSelected) colors.textInverse else colors.textPrimary,
    )
}

@Preview(showBackground = true)
@Composable
private fun DressUpCategoryButtonsPreview() {
    BukkuTheme {
        Row(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreenDressUp)
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            DressUpCategoryButtons(
                selectedCategory = null,
                onCategoryClick = {},
            )
            ClothesCategory.entries.forEach { category ->
                DressUpCategoryButtons(
                    selectedCategory = category,
                    onCategoryClick = {},
                )
            }
        }
    }
}
