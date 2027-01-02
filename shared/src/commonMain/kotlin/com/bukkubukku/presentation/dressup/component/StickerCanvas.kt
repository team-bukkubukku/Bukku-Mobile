package com.bukkubukku.presentation.dressup.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.bukkubukku.core.designsystem.theme.BukkuTheme

private val MaxDragDistance = 24.dp

/**
 * 스티커를 겹쳐 놓고 한 장의 이미지로 저장할 수 있는 컴포저블
 *
 * 먼저 넣은 스티커가 아래, 나중에 넣은 스티커가 위에 표시
 * 캐릭터에 옷을 입힐 때 사용
 *
 * @param state 캔버스를 이미지로 저장할 때 사용하는 상태
 * @param content 캔버스 안에 그릴 캐릭터와 스티커
 */
@Composable
fun StickerCanvas(
    state: StickerCanvasState,
    modifier: Modifier = Modifier,
    content: @Composable StickerCanvasScope.() -> Unit,
) {
    Box(
        modifier = modifier.drawWithContent {
            state.layer.record { this@drawWithContent.drawContent() }
            drawLayer(state.layer)
        },
    ) {
        val scope = remember(this, state) { StickerCanvasScope(this, state.layer) }
        scope.content()
    }
}

@Stable
class StickerCanvasScope internal constructor(
    boxScope: BoxScope,
    private val layer: GraphicsLayer,
) : BoxScope by boxScope {
    internal val canvasSize: IntSize
        get() = layer.size
}

/**
 * 캔버스의 정해진 자리에 스티커 하나를 놓는 컴포저블
 *
 * 처음 자리에서 상하좌우 24dp까지, 캔버스 안에서만 끌어서 이동 가능
 * 옷을 하나씩 입힐 때 사용
 *
 * @param key 스티커를 구분하는 값, 바뀌면 처음 자리로 복귀
 * @param size 스티커 크기
 * @param initialPosition 캔버스 왼쪽 위를 기준으로 한 스티커 자리
 * @param content 스티커 안에 그릴 이미지
 */
@Composable
fun StickerCanvasScope.Sticker(
    key: Any,
    size: DpSize,
    initialPosition: DpOffset,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    key(key) {
        var dragOffset by remember { mutableStateOf(Offset.Zero) }

        Box(
            modifier = modifier
                .align(Alignment.TopStart)
                .offset(initialPosition.x, initialPosition.y)
                .offset { dragOffset.round() }
                .size(size)
                .pointerInput(initialPosition, size) {
                    val maxDistance = MaxDragDistance.toPx()
                    val left = initialPosition.x.toPx()
                    val top = initialPosition.y.toPx()
                    val right = left + size.width.toPx()
                    val bottom = top + size.height.toPx()
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val moved = dragOffset + dragAmount
                        dragOffset = Offset(
                            x = moved.x.coerceIn(
                                minimumValue = -left.coerceIn(0f, maxDistance),
                                maximumValue = (canvasSize.width - right).coerceIn(0f, maxDistance),
                            ),
                            y = moved.y.coerceIn(
                                minimumValue = -top.coerceIn(0f, maxDistance),
                                maximumValue = (canvasSize.height - bottom).coerceIn(0f, maxDistance),
                            ),
                        )
                    }
                },
        ) {
            content()
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun StickerCanvasPreview() {
    BukkuTheme {
        val colors = BukkuTheme.colors
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.gradientScreenDressUp),
            contentAlignment = Alignment.Center,
        ) {
            StickerCanvas(
                state = rememberStickerCanvasState(),
                modifier = Modifier.size(238.dp, 548.dp),
            ) {
                Sticker(key = "bottom", size = DpSize(105.dp, 228.dp), initialPosition = DpOffset(67.dp, 296.dp)) {
                    Box(modifier = Modifier.fillMaxSize().background(colors.brandBlue))
                }
                Sticker(key = "top", size = DpSize(190.dp, 213.dp), initialPosition = DpOffset(24.dp, 126.dp)) {
                    Box(modifier = Modifier.fillMaxSize().background(colors.brandPinkSoft))
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = 24.dp)
                        .size(95.dp, 115.dp)
                        .background(colors.stageFloor),
                )
            }
        }
    }
}
