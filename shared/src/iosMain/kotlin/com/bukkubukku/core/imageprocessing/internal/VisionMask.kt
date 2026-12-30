@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package com.bukkubukku.core.imageprocessing.internal

import com.bukkubukku.core.imageprocessing.ClothingPoint
import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutException.Reason
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.get
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.useContents
import kotlinx.cinterop.value
import platform.CoreGraphics.CGBitmapContextCreate
import platform.CoreGraphics.CGBitmapContextCreateImage
import platform.CoreGraphics.CGColorSpaceCreateDeviceRGB
import platform.CoreGraphics.CGColorSpaceRelease
import platform.CoreGraphics.CGContextFillRect
import platform.CoreGraphics.CGContextRelease
import platform.CoreGraphics.CGContextSetGrayFillColor
import platform.CoreGraphics.CGImageAlphaInfo
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.CoreVideo.CVPixelBufferGetBaseAddress
import platform.CoreVideo.CVPixelBufferGetBytesPerRow
import platform.CoreVideo.CVPixelBufferGetHeight
import platform.CoreVideo.CVPixelBufferGetPixelFormatType
import platform.CoreVideo.CVPixelBufferGetWidth
import platform.CoreVideo.CVPixelBufferLockBaseAddress
import platform.CoreVideo.CVPixelBufferRef
import platform.CoreVideo.CVPixelBufferUnlockBaseAddress
import platform.CoreVideo.kCVPixelBufferLock_ReadOnly
import platform.CoreVideo.kCVPixelFormatType_OneComponent8
import platform.CoreVideo.kCVReturnSuccess
import platform.Foundation.NSClassFromString
import platform.Foundation.NSError
import platform.Foundation.NSIndexSet
import platform.Foundation.NSNumber
import platform.Vision.VNDetectFaceLandmarksRequest
import platform.Vision.VNDetectHumanHandPoseRequest
import platform.Vision.VNErrorDomain
import platform.Vision.VNErrorUnsupportedRequest
import platform.Vision.VNErrorUnsupportedRevision
import platform.Vision.VNFaceLandmarkRegion2D
import platform.Vision.VNFaceObservation
import platform.Vision.VNGenerateForegroundInstanceMaskRequest
import platform.Vision.VNHumanHandPoseObservation
import platform.Vision.VNHumanHandPoseObservationJointsGroupNameAll
import platform.Vision.VNImageRequestHandler
import platform.Vision.VNInstanceMaskObservation
import platform.Vision.VNRecognizedPoint
import platform.Vision.VNRequest
import kotlin.math.PI

// 클래스와 요청 버전이 지원돼도 추론 환경 생성에 실패할 수 있어 실제 요청으로 확인
internal fun verifyVisionModel() {
    if (NSClassFromString("VNGenerateForegroundInstanceMaskRequest") == null) {
        throw CutoutException(Reason.MODEL_NOT_READY)
    }
    val space = CGColorSpaceCreateDeviceRGB() ?: throw CutoutException(Reason.MODEL_NOT_READY)
    val context = try {
        CGBitmapContextCreate(null, 512u, 512u, 8u, 0u, space, CGImageAlphaInfo.kCGImageAlphaPremultipliedLast.value)
            ?: throw CutoutException(Reason.MODEL_NOT_READY)
    } finally {
        CGColorSpaceRelease(space)
    }
    val image = try {
        CGContextSetGrayFillColor(context, 1.0, 1.0)
        CGContextFillRect(context, CGRectMake(0.0, 0.0, 512.0, 512.0))
        CGBitmapContextCreateImage(context) ?: throw CutoutException(Reason.MODEL_NOT_READY)
    } finally {
        CGContextRelease(context)
    }
    try {
        VNImageRequestHandler(image, emptyMap<Any?, Any>()).perform(VNGenerateForegroundInstanceMaskRequest())
    } finally {
        CGImageRelease(image)
    }
}

private fun VNImageRequestHandler.perform(request: VNRequest) {
    memScoped {
        val error = alloc<ObjCObjectVar<NSError?>>().apply { value = null }
        if (!performRequests(listOf(request), error.ptr)) {
            val reason = when (error.value?.takeIf { it.domain == VNErrorDomain }?.code) {
                VNErrorUnsupportedRevision, VNErrorUnsupportedRequest -> Reason.MODEL_NOT_READY
                else -> Reason.PROCESSING_FAILED
            }
            throw CutoutException(reason, error.value?.let { IllegalStateException(it.localizedDescription) })
        }
    }
}

internal fun interface PortraitOutline {
    fun points(isForeground: (Int, Int) -> Boolean): List<MaskPoint>
}

// 손 검출 미지원 시 얼굴 윤곽만 사용
private fun VNImageRequestHandler.handJoints(width: Int, height: Int): List<MaskPoint> {
    val request = VNDetectHumanHandPoseRequest()
    if (!performRequests(listOf(request), null)) return emptyList()
    return request.results.orEmpty().filterIsInstance<VNHumanHandPoseObservation>().flatMap { hand ->
        val points = hand.recognizedPointsForGroupKey(VNHumanHandPoseObservationJointsGroupNameAll, null)
        points?.values.orEmpty().filterIsInstance<VNRecognizedPoint>()
            .filter { it.confidence >= 0.4f }
            .map { it.location.useContents { MaskPoint((x * width).toFloat(), ((1 - y) * height).toFloat()) } }
    }
}

internal fun VNImageRequestHandler.headOutline(width: Int, height: Int): PortraitOutline {
    val request = VNDetectFaceLandmarksRequest()
    perform(request)
    val faces = request.results.orEmpty()
    requireSingleFace(faces.size)
    val face = faces.single() as VNFaceObservation
    fun degrees(value: NSNumber?) = ((value?.doubleValue ?: 0.0) * 180 / PI).toFloat()
    checkPose(degrees(face.yaw), degrees(face.pitch), degrees(face.roll))

    val landmarks = face.landmarks ?: throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
    fun VNFaceLandmarkRegion2D?.points(): List<MaskPoint> {
        val size = CGSizeMake(width.toDouble(), height.toDouble())
        val buffer = this?.pointsInImageOfSize(size) ?: throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
        // Vision의 좌하단 원점을 좌상단 기준으로 변환
        return List(pointCount.toInt()) { MaskPoint(buffer[it].x.toFloat(), height - buffer[it].y.toFloat()) }
    }
    fun VNFaceLandmarkRegion2D?.center(): MaskPoint {
        val points = points()
        if (points.isEmpty()) throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
        return MaskPoint(points.map { it.x }.average().toFloat(), points.map { it.y }.average().toFloat())
    }
    val (left, right) = listOf(landmarks.leftEye.center(), landmarks.rightEye.center()).sortedBy { it.x }
    val contour = landmarks.faceContour.points()
    val joints = handJoints(width, height)
    return PortraitOutline { isForeground ->
        visionHeadOutline(contour, left, right, width, height, joints, isForeground)
    }
}

internal fun VNImageRequestHandler.foreground(selection: ClothingPoint?): CVPixelBufferRef {
    val request = VNGenerateForegroundInstanceMaskRequest()
    perform(request)
    val observation = request.results?.firstOrNull() as? VNInstanceMaskObservation
        ?: throw CutoutException(Reason.NO_FOREGROUND)
    val instances = if (selection == null) {
        observation.allInstances
    } else {
        val label = observation.instanceMask?.labelAt(selection) ?: throw CutoutException(Reason.PROCESSING_FAILED)
        if (label == 0uL || !observation.allInstances.containsIndex(label)) throw CutoutException(Reason.NO_FOREGROUND)
        NSIndexSet.indexSetWithIndex(label)
    }
    if (instances.count == 0uL) throw CutoutException(Reason.NO_FOREGROUND)
    return observation.generateMaskedImageOfInstances(instances, this, false, null)
        ?: throw CutoutException(Reason.PROCESSING_FAILED)
}

internal fun CVPixelBufferRef.labelAt(point: ClothingPoint): ULong {
    if (CVPixelBufferGetPixelFormatType(this) != kCVPixelFormatType_OneComponent8 ||
        CVPixelBufferLockBaseAddress(this, kCVPixelBufferLock_ReadOnly) != kCVReturnSuccess
    ) throw CutoutException(Reason.PROCESSING_FAILED)
    try {
        val width = CVPixelBufferGetWidth(this).toInt()
        val height = CVPixelBufferGetHeight(this).toInt()
        val x = (point.x * width).toInt().coerceAtMost(width - 1)
        val y = (point.y * height).toInt().coerceAtMost(height - 1)
        val bytes = CVPixelBufferGetBaseAddress(this)?.reinterpret<UByteVar>()
            ?: throw CutoutException(Reason.PROCESSING_FAILED)
        return bytes[y * CVPixelBufferGetBytesPerRow(this).toInt() + x].toULong()
    } finally {
        CVPixelBufferUnlockBaseAddress(this, kCVPixelBufferLock_ReadOnly)
    }
}
