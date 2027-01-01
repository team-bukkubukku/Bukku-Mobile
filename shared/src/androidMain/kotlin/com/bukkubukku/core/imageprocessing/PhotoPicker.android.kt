package com.bukkubukku.core.imageprocessing

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.runtime.Composable

@Composable
internal actual fun rememberSystemPhotoPicker(onResult: (PhotoInput) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        // 선택한 사진의 일시적인 읽기 권한만 사용
        onResult(if (uri == null) PhotoInput.Cancelled else PhotoInput.Selected(uri.toString()))
    }
    return {
        try {
            launcher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        } catch (_: ActivityNotFoundException) {
            onResult(PhotoInput.Unavailable)
        } catch (_: SecurityException) {
            onResult(PhotoInput.Failure(CutoutException.Reason.IMAGE_UNREADABLE))
        }
    }
}
