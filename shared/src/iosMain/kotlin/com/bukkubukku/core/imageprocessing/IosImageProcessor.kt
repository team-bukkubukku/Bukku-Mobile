@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package com.bukkubukku.core.imageprocessing

import com.bukkubukku.core.imageprocessing.internal.CutoutFiles
import com.bukkubukku.core.imageprocessing.internal.decodeImage
import com.bukkubukku.core.imageprocessing.internal.foreground
import com.bukkubukku.core.imageprocessing.internal.headOutline
import com.bukkubukku.core.imageprocessing.internal.renderForeground
import com.bukkubukku.core.imageprocessing.internal.verifyVisionModel
import kotlinx.cinterop.autoreleasepool
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import platform.CoreGraphics.CGImageGetHeight
import platform.CoreGraphics.CGImageGetWidth
import platform.CoreGraphics.CGImageRelease
import platform.CoreVideo.CVPixelBufferRelease
import platform.UIKit.UIImage
import platform.Vision.VNImageRequestHandler
import kotlin.coroutines.CoroutineContext

internal class IosImageProcessor(
    private val verifyModel: () -> Unit = ::verifyVisionModel,
) : ImageProcessor {
    private val files = CutoutFiles()
    private val dispatcher = Dispatchers.Default.limitedParallelism(1)
    private val state = MutableStateFlow(CutoutModelState.NOT_CHECKED)
    override val modelState = state.asStateFlow()

    override suspend fun prepareModel() = withContext(dispatcher) { checkModel() }

    private fun checkModel(recheck: Boolean = false) {
        if (!recheck && state.value == CutoutModelState.READY) return
        state.value = CutoutModelState.CHECKING
        try {
            autoreleasepool { verifyModel() }
            state.value = CutoutModelState.READY
        } catch (error: CutoutException) {
            state.value = CutoutModelState.FAILED
            if (error.reason == CutoutException.Reason.MODEL_NOT_READY) throw error
            throw CutoutException(CutoutException.Reason.MODEL_NOT_READY, error)
        }
    }

    override suspend fun processPortrait(sourceUri: String) = process(sourceUri, true, null) as PortraitCutout

    override suspend fun processClothing(sourceUri: String, selection: ClothingPoint?) =
        process(sourceUri, false, selection) as ClothingCutout

    private suspend fun process(uri: String, portrait: Boolean, selection: ClothingPoint?) = runCutout { context ->
        val input = decodeImage(uri)
        try {
            val handler = VNImageRequestHandler(input, emptyMap<Any?, Any>())
            val outline = if (portrait) {
                handler.headOutline(CGImageGetWidth(input).toInt(), CGImageGetHeight(input).toInt())
            } else null
            context.ensureActive()
            val buffer = handler.foreground(selection)
            val preview = try {
                renderForeground(buffer, outline)
            } finally {
                CVPixelBufferRelease(buffer)
            }
            context.ensureActive()
            val original = if (portrait) UIImage.imageWithCGImage(input) else null
            files.save(preview, original)
        } finally {
            CGImageRelease(input)
        }
    }

    internal suspend fun runCutout(block: (CoroutineContext) -> CutoutResult): CutoutResult {
        var saved: CutoutResult? = null
        try {
            return withContext(dispatcher) {
                checkModel()
                val context = currentCoroutineContext()
                context.ensureActive()
                try {
                    autoreleasepool { block(context).also { saved = it } }
                } catch (error: CutoutException) {
                    when (error.reason) {
                        CutoutException.Reason.MODEL_NOT_READY -> state.value = CutoutModelState.FAILED
                        // 이미지별 처리 실패와 추론 환경 자체의 실패 구분
                        CutoutException.Reason.PROCESSING_FAILED -> checkModel(recheck = true)
                        else -> Unit
                    }
                    throw error
                }
            }
        } catch (error: CancellationException) {
            // 저장 직후 호출자에게 결과를 반환하기 전에 취소된 경우에도 임시 파일 정리
            saved?.let { result -> withContext(NonCancellable + dispatcher) { files.delete(result) } }
            throw error
        }
    }

    override suspend fun discard(result: CutoutResult) = withContext(dispatcher) { files.delete(result) }
}
