package com.bukkubukku.presentation.dressroom.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme

private val CardShape = RoundedCornerShape(12.dp)

/**
 * 지난 코디 하나를 보여 주는 카드
 *
 * 드레스룸의 지난 코디 목록에 사용
 *
 * @param imageUrl 코디 이미지 주소
 * @param date 화면에 표시할 날짜
 * @param author 코디를 만든 사람의 닉네임
 */
@Composable
fun PastCoordieCard(
    imageUrl: String?,
    date: String,
    author: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .size(width = 120.dp, height = 76.dp)
            .dropShadow(CardShape, BukkuTheme.shadows.shadowPanel)
            .background(BukkuTheme.colors.bgThumb, CardShape)
            .padding(start = 8.dp, top = 2.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier.size(width = 42.dp, height = 72.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            BukkuText(
                text = date,
                style = BukkuTheme.typography.numberTag,
                color = BukkuTheme.colors.textPrimary,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
            BukkuText(
                text = author,
                style = BukkuTheme.typography.textCaption,
                color = BukkuTheme.colors.textSecondary,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PastCoordieCardPreview() {
    BukkuTheme {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PastCoordieCard(
                imageUrl = null,
                date = "12.05",
                author = "한결",
                modifier = Modifier.weight(1f),
            )
            PastCoordieCard(
                imageUrl = null,
                date = "12.04",
                author = "지우",
                modifier = Modifier.weight(1f),
            )
            PastCoordieCard(
                imageUrl = null,
                date = "12.01",
                author = "닉네임이긴친구예요",
                modifier = Modifier.weight(1f),
            )
        }
    }
}
