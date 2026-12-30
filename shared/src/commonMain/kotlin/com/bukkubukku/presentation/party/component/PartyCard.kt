package com.bukkubukku.presentation.party.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.bukkubukku.core.common.extensions.noRippleClickable
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.party.PartyListUiState
import com.bukkubukku.presentation.party.model.PartyUiModel
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.party_list_badge_incomplete
import com.bukkubukku.resources.party_list_create_profile
import com.bukkubukku.resources.party_list_create_profile_caption
import com.bukkubukku.resources.party_list_my_profile_caption
import org.jetbrains.compose.resources.stringResource

private const val MaxMemberAvatarCount = 3
private val CardShape = RoundedCornerShape(24.dp)
private val PillShape = RoundedCornerShape(22.dp)

// 파티 카드에서만 쓰는 값이라 테마 토큰 대신 파일 안에 둠
private val CardDropShadow = Shadow(
    radius = 26.dp,
    color = Color(0x1F2B4A66),
    offset = DpOffset(0.dp, 8.dp),
)
private val CardInnerShadow = Shadow(
    radius = 0.dp,
    color = Color(0xFFFFFFFF),
    offset = DpOffset(0.dp, 1.dp),
)
private val PillShadow = Shadow(
    radius = 10.dp,
    color = Color(0x1A2B4A66),
    offset = DpOffset(0.dp, 4.dp),
)
private val AvatarBrush = Brush.verticalGradient(
    0f to Color(0xFFEAF4FC),
    1f to Color(0xFFCFE3F3),
)
private val AvatarShadowColor = Color(0x241F3359)
private val EmptyAvatarColor = Color(0xFFDBE3ED)

@Composable
fun PartyCard(
    party: PartyUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .dropShadow(CardShape, CardDropShadow)
            .background(BukkuTheme.colors.bgWindow, CardShape)
            .innerShadow(CardShape, CardInnerShadow)
            .noRippleClickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            BukkuText(
                text = party.name,
                style = BukkuTheme.typography.titlePage,
                color = BukkuTheme.colors.textPrimary,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
            Row {
                // 프로필이 없으면 내 얼굴을 보여주지 않음
                PartyAvatar(
                    imageUrl = if (party.hasMyProfile) party.myProfileImageUrl else null,
                    size = 56.dp,
                    isEmpty = !party.hasMyProfile,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp, top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    BukkuText(
                        text = if (party.hasMyProfile) {
                            party.myNickname
                        } else {
                            stringResource(Res.string.party_list_create_profile)
                        },
                        style = BukkuTheme.typography.titleSection,
                        color = BukkuTheme.colors.textPrimary,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                    BukkuText(
                        text = if (party.hasMyProfile) {
                            stringResource(Res.string.party_list_my_profile_caption)
                        } else {
                            stringResource(Res.string.party_list_create_profile_caption)
                        },
                        style = BukkuTheme.typography.textCaption,
                        color = BukkuTheme.colors.textSecondary,
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(end = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy((-8).dp),
                ) {
                    // 인원 제한이 없어서 피그마 시안처럼 3명까지만 표시
                    party.memberProfileImageUrls.take(MaxMemberAvatarCount).forEach { imageUrl ->
                        PartyAvatar(
                            imageUrl = imageUrl,
                            size = 28.dp,
                        )
                    }
                }
            }
        }
        if (!party.hasMyProfile) {
            IncompletePill(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 14.dp, end = 36.dp),
            )
        }
    }
}

@Composable
private fun IncompletePill(
    modifier: Modifier = Modifier,
) {
    BukkuText(
        text = stringResource(Res.string.party_list_badge_incomplete),
        modifier = modifier
            .dropShadow(PillShape, PillShadow)
            .background(BukkuTheme.colors.bgWindow, PillShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = BukkuTheme.typography.textLabelStrong,
        color = BukkuTheme.colors.textSecondary,
    )
}

@Composable
private fun PartyAvatar(
    imageUrl: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    isEmpty: Boolean = false,
) {
    // 피그마에서 그림자 거리와 흐림이 아바타 크기에 비례
    val shadow = Shadow(
        radius = size * 0.1875f,
        color = AvatarShadowColor,
        offset = DpOffset(0.dp, size * 0.0625f),
    )
    Box(
        modifier = modifier
            .size(size)
            .dropShadow(CircleShape, shadow)
            .background(AvatarBrush, CircleShape)
            .clip(CircleShape),
    ) {
        if (isEmpty) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(EmptyAvatarColor),
            )
        } else if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PartyCardPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PartyListUiState.dummy.parties.forEach { party ->
                PartyCard(
                    party = party,
                    onClick = {},
                )
            }
        }
    }
}
