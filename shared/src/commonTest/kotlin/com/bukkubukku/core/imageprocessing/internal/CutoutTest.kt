package com.bukkubukku.core.imageprocessing.internal

import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutException.Reason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CutoutTest {
    private val origin = MaskPoint(0f, 0f)
    private val contour = listOf(
        MaskPoint(-5f, 0f),
        MaskPoint(5f, 0f),
        MaskPoint(-4f, 8f),
        MaskPoint(0f, 10f),
        MaskPoint(4f, 8f),
    )

    @Test
    fun distinguishesFaceCountAndPoseErrors() {
        assertReason(Reason.NO_FACE) { requireSingleFace(0) }
        assertReason(Reason.MULTIPLE_FACES) { requireSingleFace(2) }
        requireSingleFace(1)
        checkPose(-35f, 30f, 40f)
        assertReason(Reason.UNSUPPORTED_POSE) { checkPose(-36f, 0f, 0f) }
        assertReason(Reason.UNSUPPORTED_POSE) { checkPose(0f, 31f, 0f) }
        assertReason(Reason.UNSUPPORTED_POSE) { checkPose(0f, 0f, -41f) }
    }

    @Test
    fun rejectsMissingLandmarks() {
        assertReason(Reason.FACE_CONTOUR_UNAVAILABLE) { HeadGeometry(contour, origin, origin) }
        assertReason(Reason.FACE_CONTOUR_UNAVAILABLE) {
            HeadGeometry(contour.take(3), origin, MaskPoint(1f, 0f))
        }
    }

    @Test
    fun followsJawAndRotatesWithEyes() {
        val points = HeadGeometry(contour, origin, MaskPoint(1f, 0f)).outline()
        assertEquals(MaskPoint(-11f, -8f), points.first())
        assertEquals(listOf(contour[4], contour[3], contour[2]), points.subList(3, 6))
        fun rotate(point: MaskPoint) = MaskPoint(20f - point.y, 20f + point.x)
        val rotated = HeadGeometry(contour.map(::rotate), rotate(origin), MaskPoint(0f, 1f))
        assertEquals(points.map(::rotate), rotated.outline())
    }

    @Test
    fun ignoresTransparentNoiseAndKeepsPadding() {
        val bounds = clothingBounds(100, 80) { y, row ->
            row.fill(0x10FFFFFF)
            if (y in 20..40) row.fill(0x11FFFFFF, 10, 61)
        }
        assertEquals(CutoutBounds(9, 19, 53, 23), bounds)
    }

    @Test
    fun keepsEdgePixelsAndClampsPadding() {
        val bounds = clothingBounds(100, 80) { _, row -> row.fill(-1) }
        assertEquals(CutoutBounds(0, 0, 100, 80), bounds)
    }

    @Test
    fun rejectsEmptyMask() {
        assertReason(Reason.NO_FOREGROUND) { clothingBounds(3, 3) { _, row -> row.fill(0) } }
    }

    private fun assertReason(reason: Reason, block: () -> Unit) {
        assertEquals(reason, assertFailsWith<CutoutException>(block = block).reason)
    }
}
