package com.bukkubukku.presentation.party.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import kotlinx.coroutines.delay

// 피그마 skeleton_card: 글자가 써지듯 왼쪽부터 채워지고 반복 (step 0 ~ 4)
private const val LAST_STEP = 4
private const val STEP_HOLD_MILLIS = 50L
private const val LAST_STEP_HOLD_MILLIS = 500L
private const val STEP_ANIMATION_MILLIS = 360
private const val RESET_ANIMATION_MILLIS = 200

// 스켈레톤 카드에서만 쓰는 값이라 테마 토큰 대신 파일 안에 둠
private val CardShape = RoundedCornerShape(24.dp)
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
private val SkeletonBrush = Brush.horizontalGradient(
    0f to Color(0xFFE5EDF5),
    0.5f to Color(0xFFF5F7FC),
    1f to Color(0xFFE5EDF5),
)
private val CursorColor = Color(0xFF4A99E5)

/**
 * 피그마 skeleton_card의 kind
 *
 * Active는 동그라미 4개 카드, Waiting은 동그라미 2개 카드
 */
enum class PartySkeletonType(
    val height: Dp,
    val dotStarts: List<Dp>,
    val dotTop: Dp,
    val metaOffset: DpOffset,
    val metaSize: DpSize,
    val metaRadius: Dp,
    val cursorOnDots: DpOffset,
    val cursorOnMeta: DpOffset,
) {
    Active(
        height = 120.dp,
        dotStarts = listOf(20.dp, 42.dp, 64.dp, 88.dp),
        dotTop = 74.dp,
        metaOffset = DpOffset(136.dp, 78.dp),
        metaSize = DpSize(84.dp, 26.dp),
        metaRadius = 14.dp,
        cursorOnDots = DpOffset(224.dp, 80.dp),
        cursorOnMeta = DpOffset(248.dp, 92.dp),
    ),
    Waiting(
        height = 132.dp,
        dotStarts = listOf(20.dp, 42.dp),
        dotTop = 86.dp,
        metaOffset = DpOffset(84.dp, 96.dp),
        metaSize = DpSize(128.dp, 12.dp),
        metaRadius = 8.dp,
        cursorOnDots = DpOffset(216.dp, 92.dp),
        cursorOnMeta = DpOffset(248.dp, 96.dp),
    ),
}

@Composable
fun PartySkeletonCard(
    type: PartySkeletonType,
    modifier: Modifier = Modifier,
) {
    // 피그마 화면처럼 다 채워진 모습(step 4)에서 시작
    var step by remember { mutableIntStateOf(LAST_STEP) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(if (step == LAST_STEP) LAST_STEP_HOLD_MILLIS else STEP_HOLD_MILLIS)
            step = if (step == LAST_STEP) 0 else step + 1
            delay((if (step == 0) RESET_ANIMATION_MILLIS else STEP_ANIMATION_MILLIS).toLong())
        }
    }

    val duration = if (step == 0) RESET_ANIMATION_MILLIS else STEP_ANIMATION_MILLIS
    // 막대는 길이와 투명도가 같이 0에서 1로 변해서 하나의 값으로 씀
    val dateProgress by animateFloatAsState(
        targetValue = if (step >= 1) 1f else 0f,
        animationSpec = tween(duration, easing = LinearEasing),
    )
    val titleProgress by animateFloatAsState(
        targetValue = if (step >= 2) 1f else 0f,
        animationSpec = tween(duration, easing = LinearEasing),
    )
    val dotsAlpha by animateFloatAsState(
        targetValue = if (step >= 3) 1f else 0f,
        animationSpec = tween(duration, easing = LinearEasing),
    )
    val metaProgress by animateFloatAsState(
        targetValue = if (step >= 4) 1f else 0f,
        animationSpec = tween(duration, easing = LinearEasing),
    )
    val cursorTarget = when (step) {
        0 -> DpOffset(20.dp, 16.dp)
        1 -> DpOffset(150.dp, 20.dp)
        2 -> DpOffset(228.dp, 44.dp)
        3 -> type.cursorOnDots
        else -> type.cursorOnMeta
    }
    val cursorX by animateDpAsState(
        targetValue = cursorTarget.x,
        animationSpec = tween(duration, easing = LinearEasing),
    )
    val cursorY by animateDpAsState(
        targetValue = cursorTarget.y,
        animationSpec = tween(duration, easing = LinearEasing),
    )
    val cursorAlpha by animateFloatAsState(
        targetValue = if (step == LAST_STEP) 0f else 1f,
        animationSpec = tween(duration, easing = LinearEasing),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(type.height)
            .dropShadow(CardShape, CardDropShadow)
            .background(BukkuTheme.colors.bgWindow, CardShape)
            .innerShadow(CardShape, CardInnerShadow),
    ) {
        SkeletonBar(
            width = 128.dp * dateProgress,
            height = 12.dp,
            cornerRadius = 8.dp,
            alpha = dateProgress,
            modifier = Modifier.offset(20.dp, 20.dp),
        )
        SkeletonBar(
            width = 206.dp * titleProgress,
            height = 20.dp,
            cornerRadius = 8.dp,
            alpha = titleProgress,
            modifier = Modifier.offset(20.dp, 44.dp),
        )
        type.dotStarts.forEach { start ->
            Box(
                modifier = Modifier
                    .offset(start, type.dotTop)
                    .size(32.dp)
                    .alpha(dotsAlpha)
                    .background(SkeletonBrush, CircleShape)
                    .border(2.dp, Color.White, CircleShape),
            )
        }
        SkeletonBar(
            width = type.metaSize.width * metaProgress,
            height = type.metaSize.height,
            cornerRadius = type.metaRadius,
            alpha = metaProgress,
            modifier = Modifier.offset(type.metaOffset.x, type.metaOffset.y),
        )
        // 피그마에서 왼쪽 끝(오른쪽에서 74)을 기준으로 늘어나서 54 칸 안에서 왼쪽부터 채움
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 20.dp)
                .size(width = 54.dp, height = 24.dp),
        ) {
            SkeletonBar(
                width = 54.dp * dateProgress,
                height = 24.dp,
                cornerRadius = 8.dp,
                alpha = dateProgress,
            )
        }
        Box(
            modifier = Modifier
                .offset(cursorX, cursorY)
                .size(width = 2.dp, height = 20.dp)
                .alpha(cursorAlpha)
                .background(CursorColor),
        )
    }
}

@Composable
private fun SkeletonBar(
    width: Dp,
    height: Dp,
    cornerRadius: Dp,
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .alpha(alpha)
            .background(SkeletonBrush, RoundedCornerShape(cornerRadius)),
    )
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PartySkeletonCardPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PartySkeletonCard(type = PartySkeletonType.Active)
            PartySkeletonCard(type = PartySkeletonType.Waiting)
        }
    }
}
