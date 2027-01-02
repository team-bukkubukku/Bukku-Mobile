package com.bukkubukku.core.common.util

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

@Composable
internal actual fun rememberImageSaver(): ImageSaver {
    val cacheDirectory = LocalContext.current.cacheDir
    return remember(cacheDirectory) {
        ImageSaver { image ->
            withContext(Dispatchers.IO) {
                val file = File(cacheDirectory, "${UUID.randomUUID()}.png")
                try {
                    file.outputStream().use { output ->
                        check(image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, output)) { "PNG encoding failed" }
                    }
                } catch (e: Exception) {
                    file.delete()
                    throw e
                }
                Uri.fromFile(file).toString()
            }
        }
    }
}
