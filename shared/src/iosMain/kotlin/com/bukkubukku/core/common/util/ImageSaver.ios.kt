package com.bukkubukku.core.common.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.writeToURL

@Composable
internal actual fun rememberImageSaver(): ImageSaver = remember {
    ImageSaver { image ->
        withContext(Dispatchers.IO) {
            val url = checkNotNull(cacheDirectory().URLByAppendingPathComponent("${NSUUID().UUIDString}.png"))
            check(image.encodeToPng().writeToURL(url, atomically = true)) { "PNG file write failed" }
            checkNotNull(url.absoluteString)
        }
    }
}

private fun cacheDirectory(): NSURL =
    NSFileManager.defaultManager.URLsForDirectory(NSCachesDirectory, NSUserDomainMask).first() as NSURL

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ImageBitmap.encodeToPng(): NSData {
    val data = checkNotNull(Image.makeFromBitmap(asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)) { "PNG encoding failed" }
    return data.bytes.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = pinned.get().size.toULong())
    }
}
