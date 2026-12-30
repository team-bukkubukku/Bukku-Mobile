@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bukkubukku.core.imageprocessing

import com.bukkubukku.core.imageprocessing.internal.CutoutFiles
import com.bukkubukku.core.imageprocessing.internal.MaskPoint
import com.bukkubukku.core.imageprocessing.internal.decodeImage
import com.bukkubukku.core.imageprocessing.internal.labelAt
import com.bukkubukku.core.imageprocessing.internal.renderForeground
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.get
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.set
import kotlinx.cinterop.value
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import platform.CoreGraphics.CGImageGetHeight
import platform.CoreGraphics.CGImageGetWidth
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.CoreVideo.CVPixelBufferCreate
import platform.CoreVideo.CVPixelBufferGetBaseAddress
import platform.CoreVideo.CVPixelBufferGetBytesPerRow
import platform.CoreVideo.CVPixelBufferLockBaseAddress
import platform.CoreVideo.CVPixelBufferRefVar
import platform.CoreVideo.CVPixelBufferRelease
import platform.CoreVideo.CVPixelBufferUnlockBaseAddress
import platform.CoreVideo.kCVPixelFormatType_32BGRA
import platform.CoreVideo.kCVPixelFormatType_OneComponent8
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.UIKit.UIColor
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIRectFill
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IosImageProcessorTest {
    @Test
    fun failedProbeCanRecoverAndSuccessfulProbeIsCached() = runBlocking {
        var attempts = 0
        val processor = IosImageProcessor {
            if (++attempts == 1) throw CutoutException(CutoutException.Reason.PROCESSING_FAILED)
        }
        val error = assertFailsWith<CutoutException> { processor.prepareModel() }
        assertEquals(CutoutException.Reason.MODEL_NOT_READY, error.reason)
        assertEquals(CutoutModelState.FAILED, processor.modelState.value)
        processor.prepareModel()
        processor.prepareModel()
        assertEquals(2, attempts)
        assertEquals(CutoutModelState.READY, processor.modelState.value)
    }

    @Test
    fun inferenceFailureInvalidatesReadyStateIfProbeAlsoFails() = runBlocking {
        var available = true
        val processor = IosImageProcessor {
            if (!available) throw CutoutException(CutoutException.Reason.PROCESSING_FAILED)
        }
        processor.prepareModel()
        available = false
        val error = assertFailsWith<CutoutException> {
            processor.runCutout { throw CutoutException(CutoutException.Reason.PROCESSING_FAILED) }
        }
        assertEquals(CutoutException.Reason.MODEL_NOT_READY, error.reason)
        assertEquals(CutoutModelState.FAILED, processor.modelState.value)
    }

    @Test
    fun individualImageErrorsKeepModelReady() = runBlocking {
        val processor = IosImageProcessor {}
        for (reason in listOf(CutoutException.Reason.NO_FACE, CutoutException.Reason.PROCESSING_FAILED)) {
            val error = assertFailsWith<CutoutException> {
                processor.runCutout { throw CutoutException(reason) }
            }
            assertEquals(reason, error.reason)
            assertEquals(CutoutModelState.READY, processor.modelState.value)
        }
    }

    @Test
    fun cancellationBeforeDeliveryRemovesSavedFiles() = runBlocking {
        val processor = IosImageProcessor {}
        val files = CutoutFiles()
        val image = UIGraphicsImageRenderer(size = CGSizeMake(8.0, 8.0)).imageWithActions {
            UIRectFill(CGRectMake(0.0, 0.0, 8.0, 8.0))
        }
        val result = files.save(image, image) as PortraitCutout
        val folder = checkNotNull(NSURL.URLWithString(result.previewUri)?.path).substringBeforeLast('/')
        try {
            assertTrue(NSFileManager.defaultManager.fileExistsAtPath(folder))
            val job = launch {
                processor.runCutout { context ->
                    context.cancel()
                    result
                }
            }
            job.join()
            assertTrue(job.isCancelled)
            assertFalse(NSFileManager.defaultManager.fileExistsAtPath(folder))
        } finally {
            files.delete(result)
        }
    }

    @Test
    fun unreadableFileIsRejected() {
        val error = assertFailsWith<CutoutException> { decodeImage("file:///missing.png") }
        assertEquals(CutoutException.Reason.IMAGE_UNREADABLE, error.reason)
    }

    @Test
    fun selectionUsesRowStrideAndClampsEdges() = memScoped {
        val ref = alloc<CVPixelBufferRefVar>()
        assertEquals(0, CVPixelBufferCreate(null, 3u, 2u, kCVPixelFormatType_OneComponent8, null, ref.ptr))
        val buffer = checkNotNull(ref.value)
        try {
            CVPixelBufferLockBaseAddress(buffer, 0u)
            val data = checkNotNull(CVPixelBufferGetBaseAddress(buffer)).reinterpret<UByteVar>()
            data[0] = 0u
            data[CVPixelBufferGetBytesPerRow(buffer).toInt() + 2] = 7u
            CVPixelBufferUnlockBaseAddress(buffer, 0u)
            assertEquals(0uL, buffer.labelAt(ClothingPoint(0f, 0f)))
            assertEquals(7uL, buffer.labelAt(ClothingPoint(1f, 1f)))
        } finally {
            CVPixelBufferRelease(buffer)
        }
    }

    @Test
    fun transparentMarginsAreCroppedOnlyForClothing() = memScoped {
        val ref = alloc<CVPixelBufferRefVar>()
        assertEquals(0, CVPixelBufferCreate(null, 16u, 16u, kCVPixelFormatType_32BGRA, null, ref.ptr))
        val buffer = checkNotNull(ref.value)
        try {
            CVPixelBufferLockBaseAddress(buffer, 0u)
            val pixels = checkNotNull(CVPixelBufferGetBaseAddress(buffer)).reinterpret<UIntVar>()
            val stride = CVPixelBufferGetBytesPerRow(buffer).toInt() / 4
            for (y in 0..15) {
                for (x in 0..15) pixels[y * stride + x] = if (x in 2..7 && y in 1..3) 0xffffffffu else 0u
            }
            CVPixelBufferUnlockBaseAddress(buffer, 0u)
            val clothing = renderForeground(buffer, null)
            assertEquals(6uL, CGImageGetWidth(clothing.CGImage))
            assertEquals(3uL, CGImageGetHeight(clothing.CGImage))
            val outline = listOf(MaskPoint(0f, 0f), MaskPoint(10f, 0f), MaskPoint(10f, 5f), MaskPoint(0f, 5f))
            val portrait = renderForeground(buffer) { foreground ->
                assertTrue(foreground(3, 2))
                assertFalse(foreground(3, 12))
                outline
            }
            val error = assertFailsWith<CutoutException> {
                renderForeground(buffer) { outline.map { MaskPoint(it.x, it.y + 8f) } }
            }
            assertEquals(CutoutException.Reason.NO_FOREGROUND, error.reason)
            assertEquals(16uL, CGImageGetWidth(portrait.CGImage))
            assertEquals(16uL, CGImageGetHeight(portrait.CGImage))
        } finally {
            CVPixelBufferRelease(buffer)
        }
    }

    @Test
    fun portraitFilesShareDimensionsAndAreDiscardedTogether() {
        val image = UIGraphicsImageRenderer(size = CGSizeMake(40.0, 20.0)).imageWithActions {
            UIColor.redColor.setFill()
            UIRectFill(CGRectMake(5.0, 5.0, 10.0, 10.0))
        }
        val files = CutoutFiles()
        val result = files.save(image, image) as PortraitCutout
        val uris = listOf(result.originalUri, result.maskUri, result.previewUri)
        try {
            uris.forEach {
                val decoded = decodeImage(it)
                try {
                    assertEquals(CGImageGetWidth(image.CGImage), CGImageGetWidth(decoded))
                    assertEquals(CGImageGetHeight(image.CGImage), CGImageGetHeight(decoded))
                } finally {
                    CGImageRelease(decoded)
                }
            }
        } finally {
            files.delete(result)
        }
        uris.forEach { uri ->
            val path = checkNotNull(NSURL.URLWithString(uri)?.path)
            assertFalse(NSFileManager.defaultManager.fileExistsAtPath(path))
        }
    }
}
