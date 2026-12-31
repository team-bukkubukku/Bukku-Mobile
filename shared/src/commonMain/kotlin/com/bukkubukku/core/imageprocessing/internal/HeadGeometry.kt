package com.bukkubukku.core.imageprocessing.internal

import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutException.Reason
import kotlin.math.abs
import kotlin.math.hypot

internal data class MaskPoint(val x: Float, val y: Float)

internal fun requireSingleFace(count: Int) {
    if (count == 0) throw CutoutException(Reason.NO_FACE)
    if (count > 1) throw CutoutException(Reason.MULTIPLE_FACES)
}

internal fun checkPose(yaw: Float, pitch: Float, roll: Float) {
    if (abs(yaw) > 35f || abs(pitch) > 30f || abs(roll) > 40f) {
        throw CutoutException(Reason.UNSUPPORTED_POSE)
    }
}

internal class HeadGeometry(
    contour: List<MaskPoint>,
    origin: MaskPoint,
    rightEyeDirection: MaskPoint,
) {
    private val origin = origin
    private val magnitude = hypot(rightEyeDirection.x, rightEyeDirection.y)

    init {
        if (magnitude <= 0f || !magnitude.isFinite() || contour.isEmpty()) {
            throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
        }
    }

    private val ux = rightEyeDirection.x / magnitude
    private val uy = rightEyeDirection.y / magnitude
    private val local = contour.map {
        val dx = it.x - origin.x
        val dy = it.y - origin.y
        MaskPoint(dx * ux + dy * uy, -dx * uy + dy * ux)
    }
    private val minX = local.minOf { it.x }
    private val maxX = local.maxOf { it.x }
    private val minY = local.minOf { it.y }
    private val maxY = local.maxOf { it.y }
    private val width = maxX - minX
    private val height = maxY - minY
    private val cutoff = minY + height * 0.70f
    private val jaw = local.filter { it.y >= cutoff }.sortedByDescending { it.x }

    init {
        if (width <= 0f || height <= 0f || jaw.size < 3) {
            throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
        }
    }

    // 양눈을 수평으로 맞춘 좌표계에서 머리카락 여유 공간과 턱선을 연결
    fun outline(): List<MaskPoint> = buildList {
        val left = minX - width * 0.6f
        val right = maxX + width * 0.6f
        val top = minY - height * 0.8f
        add(world(left, top))
        add(world(right, top))
        add(world(right, cutoff))
        jaw.forEach { add(world(it.x, it.y)) }
        add(world(left, cutoff))
    }

    private fun world(x: Float, y: Float) = MaskPoint(origin.x + x * ux - y * uy, origin.y + x * uy + y * ux)
}
