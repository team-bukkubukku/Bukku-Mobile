@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bukkubukku.core.imageprocessing.internal

import com.bukkubukku.core.imageprocessing.ClothingCutout
import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutResult
import com.bukkubukku.core.imageprocessing.PortraitCutout
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileModificationDate
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile
import platform.UIKit.UIColor
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.UIImageRenderingMode

internal class CutoutFiles {
    private val folderName = Regex("[0-9A-F]{8}-(?:[0-9A-F]{4}-){3}[0-9A-F]{12}")
    private val files = NSFileManager.defaultManager
    private val root = NSTemporaryDirectory().trimEnd('/') + "/cutouts"

    fun save(preview: UIImage, original: UIImage?): CutoutResult {
        val directory = "$root/${NSUUID().UUIDString}"
        if (!files.createDirectoryAtPath(directory, true, null, null)) {
            throw CutoutException(CutoutException.Reason.SAVE_FAILED)
        }

        fun write(name: String, image: UIImage): String {
            val path = "$directory/$name.png"
            if (UIImagePNGRepresentation(image)?.writeToFile(path, true) != true) {
                throw CutoutException(CutoutException.Reason.SAVE_FAILED)
            }
            return NSURL.fileURLWithPath(path).absoluteString
                ?: throw CutoutException(CutoutException.Reason.SAVE_FAILED)
        }
        try {
            deleteExpired()
            val uri = write("preview", preview)
            if (original == null) return ClothingCutout(uri)
            val mask = preview.imageWithTintColor(
                UIColor.whiteColor,
                UIImageRenderingMode.UIImageRenderingModeAlwaysOriginal,
            )
            return PortraitCutout(uri, write("original", original), write("mask", mask))
        } catch (error: Throwable) {
            files.removeItemAtPath(directory, null)
            throw error
        }
    }

    private fun deleteExpired() {
        val cutoff = NSDate().timeIntervalSince1970 - 24 * 3600
        files.contentsOfDirectoryAtPath(root, null)?.filterIsInstance<String>()?.forEach { id ->
            if (!folderName.matches(id)) return@forEach
            val directory = "$root/$id"
            val date = files.attributesOfItemAtPath(directory, null)?.get(NSFileModificationDate) as? NSDate
            if (date != null && date.timeIntervalSince1970 < cutoff) files.removeItemAtPath(directory, null)
        }
    }

    fun delete(result: CutoutResult) {
        val url = NSURL.URLWithString(result.previewUri) ?: return
        val path = url.path ?: return
        val id = path.substringBeforeLast('/').substringAfterLast('/')
        if (url.isFileURL() && folderName.matches(id) && path == "$root/$id/preview.png") {
            files.removeItemAtPath("$root/$id", null)
        }
    }
}
