@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bukkubukku.core.imageprocessing

import com.bukkubukku.core.imageprocessing.internal.CutoutFiles
import com.bukkubukku.core.imageprocessing.internal.decodeImage
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.UIKit.UIGraphicsImageRenderer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs

class PhotoPickerIosTest {
    @Test
    fun copyIsReadableAfterProviderRemovesOriginal() {
        val image = UIGraphicsImageRenderer(size = CGSizeMake(40.0, 20.0)).imageWithActions {}
        val files = CutoutFiles()
        val source = files.save(image, image)
        val selected = try {
            assertIs<PhotoInput.Selected>(copyPickerPhoto(checkNotNull(NSURL.URLWithString(source.previewUri))))
        } finally {
            files.delete(source)
        }
        try {
            CGImageRelease(decodeImage(selected.uri))
        } finally {
            selected.release()
        }
        assertFalse(NSFileManager.defaultManager.fileExistsAtPath(selected.uri))
    }

    @Test
    fun missingPhotoReportsReadFailure() {
        val url = NSURL.fileURLWithPath("/missing/photo.png")
        assertEquals(PhotoInput.Failure(CutoutException.Reason.IMAGE_UNREADABLE), copyPickerPhoto(url))
    }
}
