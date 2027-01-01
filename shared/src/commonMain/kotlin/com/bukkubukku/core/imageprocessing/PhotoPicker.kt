package com.bukkubukku.core.imageprocessing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

enum class PhotoTarget { Portrait, Clothing }

sealed interface PhotoPickResult {
    // 성공한 누끼 파일은 화면에서 확정, 재선택 또는 취소 시 ImageProcessor.discard로 정리
    data class Success(val cutout: CutoutResult) : PhotoPickResult
    data object Cancelled : PhotoPickResult
    data object Unavailable : PhotoPickResult
    data class Failure(val reason: CutoutException.Reason) : PhotoPickResult
}

internal sealed interface PhotoInput {
    class Selected(val uri: String, val release: () -> Unit = {}) : PhotoInput
    data object Cancelled : PhotoInput
    data object Unavailable : PhotoInput
    data class Failure(val reason: CutoutException.Reason) : PhotoInput
}

@Composable
internal expect fun rememberSystemPhotoPicker(onResult: (PhotoInput) -> Unit): () -> Unit

@Composable
fun rememberPhotoPicker(
    target: PhotoTarget,
    processor: ImageProcessor,
    onResult: (PhotoPickResult) -> Unit,
): () -> Unit = key(target, processor) {
    // 용도가 바뀌면 이전 선택기의 콜백과 처리 작업도 함께 해제
    val scope = rememberCoroutineScope()
    val callback by rememberUpdatedState(onResult)
    val picker = remember { PhotoPicker(target, processor) }
    val launchPicker = rememberSystemPhotoPicker { input ->
        // 화면 이탈과 선택 콜백이 겹쳐도 임시 파일 정리 구간에 진입
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            callback(picker.finish(input))
        }
    }
    remember(picker, launchPicker) { { picker.open(launchPicker) } }
}

internal class PhotoPicker(
    private val target: PhotoTarget,
    private val processor: ImageProcessor,
) {
    private var busy = false

    fun open(launch: () -> Unit) {
        if (busy) return
        busy = true
        try {
            launch()
        } catch (error: Exception) {
            busy = false
            throw error
        }
    }

    suspend fun finish(input: PhotoInput): PhotoPickResult {
        try {
            currentCoroutineContext().ensureActive()
            return when (input) {
                PhotoInput.Cancelled -> PhotoPickResult.Cancelled
                PhotoInput.Unavailable -> PhotoPickResult.Unavailable
                is PhotoInput.Failure -> PhotoPickResult.Failure(input.reason)
                is PhotoInput.Selected -> {
                    val cutout = when (target) {
                        PhotoTarget.Portrait -> processor.processPortrait(input.uri)
                        PhotoTarget.Clothing -> processor.processClothing(input.uri)
                    }
                    PhotoPickResult.Success(cutout)
                }
            }
        } catch (error: CutoutException) {
            return PhotoPickResult.Failure(error.reason)
        } finally {
            if (input is PhotoInput.Selected) input.release()
            busy = false
        }
    }
}
