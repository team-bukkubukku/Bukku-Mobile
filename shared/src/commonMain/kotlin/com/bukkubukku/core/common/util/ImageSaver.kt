package com.bukkubukku.core.common.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

internal fun interface ImageSaver {
    /**
     * 이미지를 캐시에 PNG 파일로 저장하는 함수
     *
     * 저장한 파일의 URI 문자열 반환
     *
     * @param image 저장할 이미지
     */
    suspend fun saveToCache(image: ImageBitmap): String
}

/**
 * 플랫폼에 맞는 [ImageSaver]를 만들고 기억하는 함수
 *
 * 화면에서 만든 이미지를 파일로 저장할 때 사용
 */
@Composable
internal expect fun rememberImageSaver(): ImageSaver
