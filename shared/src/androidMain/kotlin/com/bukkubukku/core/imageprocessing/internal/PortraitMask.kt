package com.bukkubukku.core.imageprocessing.internal

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutException.Reason
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceContour
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal object PortraitMask {
    suspend fun apply(input: Bitmap, foreground: Bitmap): Bitmap {
        val image = InputImage.fromBitmap(input, 0)
        // 윤곽 모드의 대표 얼굴만 선택되는 동작을 피하기 위한 별도 다중 얼굴 검사
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setMinFaceSize(0.05f)
                .build(),
        ).use { detector ->
            val faces = detector.process(image).awaitSettled()
            currentCoroutineContext().ensureActive()
            requireSingleFace(faces.size)
        }
        return FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
                .build(),
        ).use { detector ->
            val faces = detector.process(image).awaitSettled()
            currentCoroutineContext().ensureActive()
            requireSingleFace(faces.size)
            val face = faces.single()
            checkPose(face.headEulerAngleY, face.headEulerAngleX, face.headEulerAngleZ)
            val points = face.getContour(FaceContour.FACE)?.points
                ?.takeIf { it.size == 36 } ?: throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
            val eyeA = face.eyeCenter(FaceContour.LEFT_EYE)
            val eyeB = face.eyeCenter(FaceContour.RIGHT_EYE)
            val left = if (eyeA.x < eyeB.x) eyeA else eyeB
            val right = if (eyeA.x < eyeB.x) eyeB else eyeA
            val geometry = HeadGeometry(
                points.map { MaskPoint(it.x, it.y) },
                MaskPoint(face.boundingBox.exactCenterX(), face.boundingBox.exactCenterY()),
                MaskPoint(right.x - left.x, right.y - left.y),
            )
            val output = compose(foreground, geometry)
            try {
                val row = IntArray(output.width)
                for (y in 0 until output.height) {
                    currentCoroutineContext().ensureActive()
                    output.getPixels(row, 0, row.size, 0, y, row.size, 1)
                    if (row.any { it ushr 24 > 16 }) return@use output
                }
                throw CutoutException(Reason.NO_FOREGROUND)
            } catch (e: Throwable) {
                output.recycle()
                throw e
            }
        }
    }

    private fun Face.eyeCenter(type: Int): PointF {
        val points = getContour(type)?.points?.takeIf { it.isNotEmpty() }
            ?: throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
        return PointF(points.map { it.x }.average().toFloat(), points.map { it.y }.average().toFloat())
    }

    private fun compose(foreground: Bitmap, g: HeadGeometry): Bitmap {
        val outline = g.outline()
        val head = Path().apply {
            moveTo(outline.first().x, outline.first().y)
            outline.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
        val output = Bitmap.createBitmap(foreground.width, foreground.height, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(output)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
            canvas.drawPath(head, paint)
            paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            canvas.drawBitmap(foreground, 0f, 0f, paint)
            return output
        } catch (e: Throwable) {
            output.recycle()
            throw e
        }
    }
}
