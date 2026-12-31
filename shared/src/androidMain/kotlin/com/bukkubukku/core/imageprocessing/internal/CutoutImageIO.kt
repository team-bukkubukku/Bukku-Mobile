package com.bukkubukku.core.imageprocessing.internal

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutException.Reason
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

internal object CutoutImageIO {
    private const val MAX_EDGE = 1600
    private const val MAX_FILE_BYTES = 64L * 1024 * 1024

    suspend fun decode(context: Context, uri: Uri): Bitmap {
        val staleBefore = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        context.cacheDir.listFiles().orEmpty()
            .filter { it.name.startsWith("cutout-input-") && it.lastModified() < staleBefore }
            .forEach { it.delete() }
        val snapshot = File.createTempFile("cutout-input-", ".tmp", context.cacheDir)
        try {
            context.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input)
                snapshot.outputStream().use { output ->
                    val buffer = ByteArray(32 * 1024)
                    var total = 0L
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > MAX_FILE_BYTES) throw CutoutException(Reason.IMAGE_TOO_LARGE)
                        output.write(buffer, 0, count)
                    }
                }
            }
            currentCoroutineContext().ensureActive()
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                decodeModern(snapshot)
            } else {
                decodeLegacy(snapshot)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: CutoutException) {
            throw e
        } catch (e: OutOfMemoryError) {
            throw CutoutException(Reason.IMAGE_TOO_LARGE, e)
        } catch (e: Exception) {
            throw CutoutException(Reason.IMAGE_UNREADABLE, e)
        } finally {
            snapshot.delete()
        }
    }

    private fun decodeModern(file: File): Bitmap =
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = true
            val scale = (MAX_EDGE.toFloat() / max(info.size.width, info.size.height)).coerceAtMost(1f)
            decoder.setTargetSize(
                (info.size.width * scale).roundToInt().coerceAtLeast(1),
                (info.size.height * scale).roundToInt().coerceAtLeast(1),
            )
        }

    internal fun decodeLegacy(file: File): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        require(bounds.outWidth > 0 && bounds.outHeight > 0)
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > MAX_EDGE) sample *= 2
        val bitmap = requireNotNull(BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }))
        try {
            val exif = ExifInterface(file)
            val matrix = Matrix().apply {
                if (exif.isFlipped) postScale(-1f, 1f)
                postRotate(exif.rotationDegrees.toFloat())
            }
            val oriented = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (oriented !== bitmap) bitmap.recycle()
            return oriented
        } catch (e: Throwable) {
            bitmap.recycle()
            throw e
        }
    }
}
