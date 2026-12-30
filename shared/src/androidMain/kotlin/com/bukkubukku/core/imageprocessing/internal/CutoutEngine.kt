package com.bukkubukku.core.imageprocessing.internal

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.bukkubukku.core.imageprocessing.ClothingPoint
import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutException.Reason
import com.bukkubukku.core.imageprocessing.CutoutModelState
import com.bukkubukku.core.imageprocessing.CutoutResult
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentationResult
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenter
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

internal class CutoutEngine(context: Context, private val files: CutoutFiles) {
    private val context = context.applicationContext
    private val state = MutableStateFlow(CutoutModelState.NOT_CHECKED)
    val modelState = state.asStateFlow()

    suspend fun prepareModel() = withContext(Dispatchers.IO) {
        gate.withLock {
            newSegmenter().use { prepare(it) }
        }
    }

    suspend fun <T : CutoutResult> process(
        uri: Uri,
        selection: ClothingPoint? = null,
        transform: suspend (Bitmap, Bitmap) -> T,
    ): T {
        var saved: T? = null
        try {
            return withContext(Dispatchers.IO) {
                processLocked(uri, selection, transform).also { saved = it }
            }
        } catch (e: CancellationException) {
            withContext(NonCancellable + Dispatchers.IO) { saved?.let { files.delete(it) } }
            throw e
        }
    }

    private suspend fun <T : CutoutResult> processLocked(
        uri: Uri,
        selection: ClothingPoint?,
        transform: suspend (Bitmap, Bitmap) -> T,
    ): T =
        gate.withLock {
            try {
                newSegmenter(selection != null).use { segmenter ->
                    prepare(segmenter)
                    val input = CutoutImageIO.decode(context, uri)
                    try {
                        currentCoroutineContext().ensureActive()
                        val result = segmenter.process(InputImage.fromBitmap(input, 0)).awaitSettled()
                        try {
                            currentCoroutineContext().ensureActive()
                            val foreground = if (selection == null) {
                                result.foregroundBitmap
                            } else {
                                result.selectedBitmap(input, selection)
                            }
                            transform(input, foreground ?: throw CutoutException(Reason.NO_FOREGROUND))
                        } finally {
                            result.foregroundBitmap?.takeUnless { it === input }?.recycle()
                            result.subjects.forEach { subject ->
                                subject.bitmap?.takeUnless { it === input }?.recycle()
                            }
                        }
                    } finally {
                        input.recycle()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                throw CutoutException(Reason.IMAGE_TOO_LARGE, e)
            } catch (e: CutoutException) {
                currentCoroutineContext().ensureActive()
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                throw CutoutException(Reason.PROCESSING_FAILED, e)
            }
        }

    private suspend fun prepare(segmenter: SubjectSegmenter) {
        state.value = CutoutModelState.CHECKING
        if (GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) != ConnectionResult.SUCCESS) {
            state.value = CutoutModelState.FAILED
            throw CutoutException(Reason.PLAY_SERVICES_UNAVAILABLE)
        }
        try {
            val installer = ModuleInstall.getClient(context)
            if (!installer.areModulesAvailable(segmenter).awaitSettled().areModulesAvailable()) {
                state.value = CutoutModelState.DOWNLOADING
                installer.installModules(ModuleInstallRequest.newBuilder().addApi(segmenter).build()).awaitSettled()
                // 설치 요청의 성공은 다운로드 완료가 아니므로 준비 상태를 다시 확인
                withTimeout(60_000) {
                    while (!installer.areModulesAvailable(segmenter).awaitSettled().areModulesAvailable()) delay(1_000)
                }
            }
            currentCoroutineContext().ensureActive()
            state.value = CutoutModelState.READY
        } catch (e: TimeoutCancellationException) {
            state.value = CutoutModelState.FAILED
            currentCoroutineContext().ensureActive()
            throw CutoutException(Reason.MODEL_NOT_READY, e)
        } catch (e: CancellationException) {
            state.value = CutoutModelState.NOT_CHECKED
            throw e
        } catch (e: Exception) {
            state.value = CutoutModelState.FAILED
            currentCoroutineContext().ensureActive()
            throw CutoutException(Reason.MODEL_NOT_READY, e)
        }
    }

    private fun SubjectSegmentationResult.selectedBitmap(input: Bitmap, point: ClothingPoint): Bitmap? =
        selectSubject(subjects, point, input.width, input.height) { subject, x, y ->
            val bitmap = subject.bitmap ?: return@selectSubject 0
            val localX = x - subject.startX
            val localY = y - subject.startY
            if (localX in 0 until bitmap.width && localY in 0 until bitmap.height) {
                bitmap.getPixel(localX, localY) ushr 24
            } else {
                0
            }
        }?.bitmap

    private fun newSegmenter(individual: Boolean = false): SubjectSegmenter {
        val options = SubjectSegmenterOptions.Builder()
        if (individual) {
            // 객체 비트맵만 요청할 때 발생하는 일부 GPU의 네이티브 추론 오류 방지
            options.enableMultipleSubjects(
                SubjectSegmenterOptions.SubjectResultOptions.Builder().enableConfidenceMask().enableSubjectBitmap().build(),
            )
        } else {
            options.enableForegroundBitmap()
        }
        return SubjectSegmentation.getClient(options.build())
    }

    companion object {
        // 화면과 처리기 인스턴스가 달라도 대형 비트맵 추론은 한 번에 하나만 실행
        private val gate = Mutex()
    }
}
