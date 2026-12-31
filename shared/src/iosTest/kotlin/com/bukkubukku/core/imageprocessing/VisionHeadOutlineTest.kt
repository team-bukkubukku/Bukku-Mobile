package com.bukkubukku.core.imageprocessing

import com.bukkubukku.core.imageprocessing.internal.MaskPoint
import com.bukkubukku.core.imageprocessing.internal.needsPoseConfirmation
import com.bukkubukku.core.imageprocessing.internal.visionHeadOutline
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class VisionHeadOutlineTest {
    private val left = MaskPoint(137f, 118f)
    private val right = MaskPoint(171f, 118f)
    private val contour = listOf(
        MaskPoint(192f, 118f),
        MaskPoint(190f, 148f),
        MaskPoint(187f, 157f),
        MaskPoint(174f, 170f),
        MaskPoint(155f, 177f),
        MaskPoint(136f, 170f),
        MaskPoint(121f, 157f),
        MaskPoint(118f, 148f),
        MaskPoint(116f, 118f),
    )

    private fun List<MaskPoint>.includes(x: Float, y: Float) =
        (this + first()).zipWithNext().count { (a, b) ->
            (a.y > y) != (b.y > y) && x < a.x + (y - a.y) * (b.x - a.x) / (b.y - a.y)
        } % 2 == 1

    @Test
    fun extendsOnlyContinuousSideHairAndExcludesNeck() {
        val path = visionHeadOutline(contour, left, right, 285, 200) { x, y -> x < 116 || y > 175 }
        assertTrue(path.includes(105f, 184f))
        assertTrue(!path.includes(200f, 184f))
        assertTrue(!path.includes(155f, 184f))
    }

    @Test
    fun handBesideCheekCutsIntoHairButNotFace() {
        val fingers = listOf(MaskPoint(199f, 153f), MaskPoint(204f, 154f), MaskPoint(205f, 160f))
        val path = visionHeadOutline(contour, left, right, 285, 200, fingers) { _, _ -> true }
        assertTrue(!path.includes(201f, 159f))
        assertTrue(path.includes(155f, 162f))
        val far = fingers.map { MaskPoint(it.x, it.y + 40f) }
        assertEquals(
            visionHeadOutline(contour, left, right, 285, 200),
            visionHeadOutline(contour, left, right, 285, 200, far),
        )
    }

    @Test
    fun crownRemainsInsideAndNeckOutside() {
        val path = visionHeadOutline(contour, left, right, 285, 200)
        assertTrue(path.includes(155f, 53f))
        assertTrue(path.includes(155f, 175f))
        assertTrue(!path.includes(155f, 184f))
        assertTrue(!path.includes(120f, 172f))
        assertEquals(path, visionHeadOutline(contour.reversed(), left, right, 285, 200))
    }

    @Test
    fun rejectsMissingJawOrCoincidentEyes() {
        for (points in listOf(emptyList(), contour.take(2), contour)) {
            val error = assertFailsWith<CutoutException> {
                visionHeadOutline(points, left, if (points == contour) left else right, 285, 200)
            }
            assertEquals(CutoutException.Reason.FACE_CONTOUR_UNAVAILABLE, error.reason)
        }
    }

    @Test
    fun confirmsProfileAndRaisedChinInEyeCoordinates() {
        fun confirm(nose: MaskPoint, mouth: MaskPoint) = needsPoseConfirmation(left, right, nose, mouth)
        assertTrue(!confirm(MaskPoint(154f, 138f), MaskPoint(154f, 156f)))
        assertTrue(confirm(MaskPoint(154f, 128f), MaskPoint(154f, 145f)))
        assertTrue(confirm(MaskPoint(168f, 138f), MaskPoint(165f, 156f)))
        assertTrue(!needsPoseConfirmation(
            MaskPoint(0f, 0f), MaskPoint(40f, 30f), MaskPoint(2f, 39f), MaskPoint(-13f, 59f),
        ))
    }

    @Test
    fun limitsShouldersWhenLookingDownAndSideways() {
        for (yaw in listOf(-28f, 28f)) {
            val path = visionHeadOutline(contour, left, right, 285, 200, yaw = yaw, pitch = 20f) { _, _ -> true }
            assertTrue(!path.includes(105f, 171f))
            assertTrue(!path.includes(204f, 171f))
            assertTrue(path.includes(155f, 172f))
        }
    }
}
