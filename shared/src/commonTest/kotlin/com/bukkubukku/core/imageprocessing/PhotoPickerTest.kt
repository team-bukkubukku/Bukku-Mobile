package com.bukkubukku.core.imageprocessing

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

class PhotoPickerTest {
    private val processor = FakeProcessor()
    private val picker = PhotoPicker(PhotoTarget.Portrait, processor)

    @Test
    fun ignoresDoubleTapAndAllowsReselectionAfterCancel() = runBlocking {
        var launches = 0
        repeat(2) { picker.open { launches++ } }
        assertEquals(1, launches)
        assertEquals(PhotoPickResult.Cancelled, picker.finish(PhotoInput.Cancelled))
        assertNull(processor.source)
        picker.open { launches++ }
        assertEquals(2, launches)
        val result = picker.finish(PhotoInput.Selected("content://photos/2"))
        assertIs<PortraitCutout>(assertIs<PhotoPickResult.Success>(result).cutout)
        assertEquals("content://photos/2", processor.source)
    }

    @Test
    fun processesClothingBeforeReleasingCopy() = runBlocking {
        val clothing = PhotoPicker(PhotoTarget.Clothing, processor)
        var releases = 0
        val result = clothing.finish(PhotoInput.Selected("/tmp/photo") {
            assertEquals("/tmp/photo", processor.source)
            releases++
        })
        assertIs<ClothingCutout>(assertIs<PhotoPickResult.Success>(result).cutout)
        assertEquals(1, releases)
    }

    @Test
    fun reportsPickerAndReadFailuresWithoutProcessing() = runBlocking {
        val reason = CutoutException.Reason.IMAGE_UNREADABLE
        assertEquals(PhotoPickResult.Unavailable, picker.finish(PhotoInput.Unavailable))
        assertEquals(PhotoPickResult.Failure(reason), picker.finish(PhotoInput.Failure(reason)))
        assertNull(processor.source)
    }

    @Test
    fun releasesCopyOnFailureAndPropagatesCancellation() = runBlocking {
        var releases = 0
        fun photo() = PhotoInput.Selected("file:///tmp/image") { releases++ }
        val reason = CutoutException.Reason.NO_FACE
        processor.error = CutoutException(reason)
        assertEquals(PhotoPickResult.Failure(reason), picker.finish(photo()))
        processor.error = CancellationException()
        assertFailsWith<CancellationException> { picker.finish(photo()) }
        assertEquals(2, releases)
    }

    @Test
    fun releasesLateSelectionWhenScreenIsAlreadyGone() = runBlocking {
        var releases = 0
        val job = launch {
            cancel()
            launch(start = CoroutineStart.UNDISPATCHED) {
                picker.finish(PhotoInput.Selected("/tmp/late") { releases++ })
            }
        }
        job.join()
        assertNull(processor.source)
        assertEquals(1, releases)
    }

    @Test
    fun allowsRetryAfterFailedLaunchOrProcessing() = runBlocking {
        var launches = 0
        assertFailsWith<IllegalStateException> { picker.open { error("launch failed") } }
        picker.open { launches++ }
        processor.error = CutoutException(CutoutException.Reason.NO_FACE)
        assertIs<PhotoPickResult.Failure>(picker.finish(PhotoInput.Selected("first")))
        picker.open { launches++ }
        processor.error = null
        assertIs<PhotoPickResult.Success>(picker.finish(PhotoInput.Selected("second")))
        assertEquals(2, launches)
        assertEquals("second", processor.source)
    }

    private class FakeProcessor : ImageProcessor {
        override val modelState = MutableStateFlow(CutoutModelState.READY)
        var source: String? = null
        var error: Exception? = null

        override suspend fun prepareModel() = Unit

        override suspend fun processPortrait(sourceUri: String): PortraitCutout {
            error?.let { throw it }
            source = sourceUri
            return PortraitCutout("preview", "original", "mask")
        }

        override suspend fun processClothing(sourceUri: String, selection: ClothingPoint?): ClothingCutout {
            assertNull(selection)
            source = sourceUri
            return ClothingCutout("preview")
        }

        override suspend fun discard(result: CutoutResult) = Unit
    }
}
