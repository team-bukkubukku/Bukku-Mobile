package com.bukkubukku.core.imageprocessing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

sealed interface PhotoInput {
    // 선택 결과를 받은 쪽에서 처리 성공, 실패, 취소 시 release 호출
    class Selected(val uri: String, val release: () -> Unit = {}) : PhotoInput
    data object Cancelled : PhotoInput
    data object Unavailable : PhotoInput
    data class Failure(val reason: CutoutException.Reason) : PhotoInput
}

@Composable
internal expect fun rememberSystemPhotoPicker(onResult: (PhotoInput) -> Unit): () -> Unit

@Composable
fun rememberPhotoPicker(onResult: (PhotoInput) -> Unit): () -> Unit {
    val picker = remember { PhotoPicker() }
    val launchPicker = rememberSystemPhotoPicker { input ->
        picker.finish()
        onResult(input)
    }
    return remember(picker, launchPicker) { { picker.open(launchPicker) } }
}

internal class PhotoPicker {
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

    fun finish() {
        busy = false
    }
}
