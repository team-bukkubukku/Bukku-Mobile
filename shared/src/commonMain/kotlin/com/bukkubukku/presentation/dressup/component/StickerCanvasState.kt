package com.bukkubukku.presentation.dressup.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import com.bukkubukku.core.common.util.ImageSaver
import com.bukkubukku.core.common.util.rememberImageSaver
import com.bukkubukku.core.common.util.suspendRunCatching

@Stable
class StickerCanvasState internal constructor(
    internal val layer: GraphicsLayer,
    private val imageSaver: ImageSaver,
) {
    /**
     * 캔버스에 보이는 모습을 투명 배경 PNG로 저장하는 함수
     *
     * 캐시에 저장한 파일의 URI 문자열 반환, 업로드한 뒤 파일 삭제 필요
     * 옷 입히기를 마치고 이미지를 만들 때 사용
     */
    suspend fun capture(): Result<String> = suspendRunCatching {
        imageSaver.saveToCache(layer.toImageBitmap())
    }
}

/**
 * [StickerCanvas]의 상태를 만들고 기억하는 함수
 *
 * 캔버스를 그릴 때와 이미지로 저장할 때 같은 상태 사용
 */
@Composable
fun rememberStickerCanvasState(): StickerCanvasState {
    val layer = rememberGraphicsLayer()
    val imageSaver = rememberImageSaver()
    return remember(layer, imageSaver) { StickerCanvasState(layer, imageSaver) }
}
