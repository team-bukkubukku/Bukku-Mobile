@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bukkubukku.core.imageprocessing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import com.bukkubukku.core.imageprocessing.internal.checkImageSize
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileModificationDate
import platform.Foundation.NSProgress
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.timeIntervalSince1970
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIAdaptivePresentationControllerDelegateProtocol
import platform.UIKit.UIPresentationController
import platform.UIKit.UIViewController
import platform.UIKit.presentationController
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
internal actual fun rememberSystemPhotoPicker(onResult: (PhotoInput) -> Unit): () -> Unit {
    val controller = LocalUIViewController.current
    val callback by rememberUpdatedState(onResult)
    val delegate = remember { PhotoPickerDelegate { callback(it) } }
    DisposableEffect(delegate) {
        onDispose { delegate.dispose() }
    }
    return { delegate.present(controller) }
}

internal class PhotoPickerDelegate(
    private val onResult: (PhotoInput) -> Unit,
) : NSObject(), PHPickerViewControllerDelegateProtocol, UIAdaptivePresentationControllerDelegateProtocol {
    private var picker: PHPickerViewController? = null
    private var progress: NSProgress? = null
    private var disposed = false

    fun present(controller: UIViewController) {
        if (controller.presentedViewController != null || controller.view.window == null) {
            onResult(PhotoInput.Unavailable)
            return
        }
        controller.presentViewController(createPicker(), animated = true, completion = null)
    }

    internal fun createPicker(): PHPickerViewController {
        val configuration = PHPickerConfiguration().apply {
            selectionLimit = 1
            filter = PHPickerFilter.imagesFilter
        }
        val sheet = PHPickerViewController(configuration)
        sheet.delegate = this
        sheet.presentationController?.delegate = this
        picker = sheet
        return sheet
    }

    override fun presentationControllerDidDismiss(presentationController: UIPresentationController) {
        if (presentationController.presentedViewController != picker) return
        picker = null
        onResult(PhotoInput.Cancelled)
    }

    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        if (picker != this.picker) return
        this.picker = null
        picker.dismissViewControllerAnimated(true, completion = null)
        val result = didFinishPicking.firstOrNull() as? PHPickerResult
        if (result == null) {
            onResult(PhotoInput.Cancelled)
            return
        }
        progress = result.itemProvider.loadFileRepresentationForTypeIdentifier("public.image") { url, error ->
            val input = if (url == null || error != null) {
                PhotoInput.Failure(CutoutException.Reason.IMAGE_UNREADABLE)
            } else {
                copyPickerPhoto(url)
            }
            dispatch_async(dispatch_get_main_queue()) {
                progress = null
                if (!disposed) onResult(input) else if (input is PhotoInput.Selected) input.release()
            }
        }
    }

    fun dispose() {
        disposed = true
        progress?.cancel()
        picker?.presentationController?.delegate = null
        picker?.delegate = null
        picker?.dismissViewControllerAnimated(false, completion = null)
        picker = null
    }
}

// 제공된 URL은 콜백이 끝나면 만료되므로 누끼 처리 동안만 사용할 사본 생성
internal fun copyPickerPhoto(source: NSURL): PhotoInput {
    val unreadable = PhotoInput.Failure(CutoutException.Reason.IMAGE_UNREADABLE)
    val sourcePath = source.takeIf { it.isFileURL() }?.path ?: return unreadable
    try {
        checkImageSize(sourcePath)
    } catch (error: CutoutException) {
        return PhotoInput.Failure(error.reason)
    }
    val files = NSFileManager.defaultManager
    val root = NSTemporaryDirectory().trimEnd('/') + "/picked-photos"
    if (!files.createDirectoryAtPath(root, true, null, null)) return unreadable

    // 앱 강제 종료로 남은 사본만 다음 선택 시 정리
    val cutoff = NSDate().timeIntervalSince1970 - 24 * 3600
    files.contentsOfDirectoryAtPath(root, null)?.filterIsInstance<String>()?.forEach { name ->
        val path = "$root/$name"
        val date = files.attributesOfItemAtPath(path, null)?.get(NSFileModificationDate) as? NSDate
        if (date != null && date.timeIntervalSince1970 < cutoff) files.removeItemAtPath(path, null)
    }

    // 원본의 수정일이 오래된 경우에도 정리 기준은 선택 시점인 상위 폴더의 수정일
    val directory = "$root/${NSUUID().UUIDString}"
    if (!files.createDirectoryAtPath(directory, false, null, null)) return unreadable
    val path = "$directory/input"
    if (!files.copyItemAtPath(sourcePath, path, null)) {
        files.removeItemAtPath(directory, null)
        return unreadable
    }
    return PhotoInput.Selected(path) { files.removeItemAtPath(directory, null) }
}
