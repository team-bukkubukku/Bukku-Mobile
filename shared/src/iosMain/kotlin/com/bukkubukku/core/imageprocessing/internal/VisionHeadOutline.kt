package com.bukkubukku.core.imageprocessing.internal

import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutException.Reason
import kotlin.math.abs
import kotlin.math.hypot

// 눈 사이 거리를 1로 정규화해 고개를 들거나 옆으로 돌린 후보만 재검사
internal fun needsPoseConfirmation(left: MaskPoint, right: MaskPoint, nose: MaskPoint, mouth: MaskPoint): Boolean {
    val dx = right.x - left.x
    val dy = right.y - left.y
    val scale = dx * dx + dy * dy
    if (scale <= 0f || !scale.isFinite()) throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
    fun depth(p: MaskPoint) = ((p.y - left.y) * dx - (p.x - left.x) * dy) / scale
    fun offset(p: MaskPoint) = ((p.x - left.x) * dx + (p.y - left.y) * dy) / scale - 0.5f

    val raised = depth(nose) < 0.42f && depth(mouth) < 0.9f
    val profile = abs(offset(nose)) > 0.35f ||
        (abs(offset(mouth)) > 0.25f && abs(offset(mouth) - offset(nose)) > 0.16f)
    return raised || profile
}

// 이마 없이 양쪽 관자놀이와 턱만 잇는 Vision 얼굴 윤곽 기준
internal fun visionHeadOutline(
    contour: List<MaskPoint>,
    leftEye: MaskPoint,
    rightEye: MaskPoint,
    imageWidth: Int,
    imageHeight: Int,
    joints: List<MaskPoint> = emptyList(),
    yaw: Float = 0f,
    pitch: Float = 0f,
    isForeground: (Int, Int) -> Boolean = { _, _ -> false },
): List<MaskPoint> {
    val dx = rightEye.x - leftEye.x
    val dy = rightEye.y - leftEye.y
    val distance = hypot(dx, dy)
    if (!distance.isFinite() || distance <= 0f) throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
    val ux = dx / distance
    val uy = dy / distance
    fun world(x: Float, y: Float) = MaskPoint(leftEye.x + x * ux - y * uy, leftEye.y + x * uy + y * ux)

    fun local(point: MaskPoint): MaskPoint {
        val x = point.x - leftEye.x
        val y = point.y - leftEye.y
        return MaskPoint(x * ux + y * uy, y * ux - x * uy)
    }
    val aligned = contour.map(::local)
    val hands = joints.map(::local)
    val chin = aligned.maxOfOrNull { it.y } ?: throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
    val left = aligned.minOf { it.x }
    val right = aligned.maxOf { it.x }
    val width = right - left
    if (chin <= 0f || width <= 0f || !chin.isFinite() || !width.isFinite()) {
        throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
    }

    // 고개가 기울어져도 볼과 턱을 잇는 원래 점 순서 유지
    val jaw = aligned.filter { it.y >= chin * 0.55f }
    if (jaw.size < 3) throw CutoutException(Reason.FACE_CONTOUR_UNAVAILABLE)
    val ordered = if (jaw.first().x > jaw.last().x) jaw else jaw.asReversed()
    val side = width * 1.05f
    // 실제 정수리 경계는 전경 마스크가 결정하도록 상단을 이미지 밖까지 확장
    val top = -hypot(imageWidth.toFloat(), imageHeight.toFloat())
    fun nearbyJoints(edge: Float, direction: Float) = hands.filter {
        (it.x - edge) * direction / width in -0.24f..0.55f && it.y / chin in 0.2f..1.12f
    }
    val rightJoints = nearbyJoints(right, 1f)
    val leftJoints = nearbyJoints(left, -1f)
    val occluded = rightJoints.size >= 3 || leftJoints.size >= 3

    // 어깨와 구분하기 위해 귀 옆부터 턱 높이까지 전경이 이어지는 쪽만 확장
    fun hair(edge: Float, direction: Float): List<MaskPoint> {
        fun point(offset: Float, depth: Float) = MaskPoint(edge + direction * width * offset, chin * depth)
        fun coverage(depth: Float): Float {
            val samples = 32
            val count = (1..samples).count {
                val probe = point(it.toFloat() / samples, depth)
                val pixel = world(probe.x, probe.y)
                pixel.x >= 0 && pixel.x < imageWidth && pixel.y >= 0 && pixel.y < imageHeight &&
                    isForeground(pixel.x.toInt(), pixel.y.toInt())
            }
            return count.toFloat() / samples
        }

        val temple = coverage(0.58f)
        val bottom = coverage(1f)
        val spread = minOf(temple, coverage(0.8f), bottom)
        val start = point(1.05f, 0f)
        val nearJaw = if (direction > 0f) rightJoints else leftJoints
        if (nearJaw.size >= 3) {
            // 손 관절 바깥쪽 머리카락을 살리고 손가락 위를 지나 턱선에 합류
            val depth = (nearJaw.minOf { it.y } / chin - 0.12f).coerceIn(0.2f, 0.6f)
            val outer = (nearJaw.maxOf { (it.x - edge) * direction } / width + 0.14f).coerceIn(0.2f, 0.65f)
            return listOf(
                start,
                point(outer + 0.48f, 0.78f),
                point(outer + 0.16f, 1.04f),
                point(outer, 0.92f),
                point(outer, depth),
                point(0f, depth),
            )
        }
        // 숙인 얼굴 양옆이나 돌린 얼굴 뒤쪽은 목과 어깨가 머리카락처럼 이어지는 영역
        val behind = yaw * direction < -18f
        val bentForward = pitch > 15f && abs(yaw) > 20f
        val widensBelowJaw = coverage(1.25f) - spread > 0.15f
        if (bentForward && (bottom > 0.5f || widensBelowJaw)) {
            return listOf(start, point(0.24f, 0.26f), point(0.04f, 0.32f), point(-0.06f, 0.38f))
        }
        if (behind && spread >= 0.15f && (bottom > 0.8f || widensBelowJaw)) {
            return listOf(start, point(0.42f, 0.52f), point(0.14f, 0.48f), point(-0.04f, 0.42f))
        }
        // 어깨에서 갑자기 넓어지거나 턱 전에 끝나는 머리는 귀 높이까지만 보존
        if (temple >= 0.12f && (spread < 0.15f || bottom - spread > 0.25f && coverage(1.25f) < spread)) {
            return listOf(start, point(0.62f, 0.79f), point(0.32f, 0.71f), point(0.03f, 0.54f))
        }
        if (spread < 0.15f) {
            return listOf(start, point(0.32f, 0.40f), point(0.10f, 0.44f), point(-0.035f, 0.41f))
        }

        // 목을 피하도록 턱에서 머리끝 방향으로 안쪽 경계 조절
        val length = if (occluded) 1.02f else 1.34f
        val reach = (spread + 0.13f).coerceAtMost(0.64f)
        return listOf(
            start,
            point(reach + 0.15f, 0.68f),
            point(reach * 0.98f, length * 0.89f),
            point(reach * 0.78f, length),
            point(0.06f, length * 0.96f),
            point(-0.09f, length * 0.88f),
            point(-0.12f, length * 0.76f),
            point(-0.10f, 0.72f),
        )
    }
    val controls = buildList {
        addAll(hair(right, 1f))
        for (point in ordered) {
            val touching = occluded && hands.count { hypot(it.x - point.x, it.y - point.y) < width * 0.18f } >= 2
            if (touching) {
                add(MaskPoint(point.x + (distance / 2 - point.x) * 0.12f, point.y - chin * 0.04f))
            } else {
                add(MaskPoint(point.x, point.y + chin * 0.025f))
            }
        }
        addAll(hair(left, -1f).asReversed())
    }
    return buildList {
        add(world(left - side, top))
        add(world(right + side, top))
        add(world(controls.first().x, controls.first().y))
        // 턱선을 부드럽게 연결하기 위해 인접 구간의 중점을 끝점으로 사용
        for (i in 1 until controls.lastIndex) {
            val a = controls[i - 1]
            val b = controls[i]
            val c = controls[i + 1]
            for (step in (if (i == 1) 0 else 1)..8) {
                val t = step / 8f
                val start = (1 - t) * (1 - t) / 2
                val end = t * t / 2
                val middle = 1 - start - end
                add(world(a.x * start + b.x * middle + c.x * end, a.y * start + b.y * middle + c.y * end))
            }
        }
        add(world(controls.last().x, controls.last().y))
    }
}
