package com.bukkubukku.core.imageprocessing.internal

import com.bukkubukku.core.imageprocessing.ClothingPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ClothingSelectionTest {
    @Test
    fun selectsMostOpaqueSubjectAtLastPixel() {
        val selected = selectSubject(listOf(10, 235, 80), ClothingPoint(1f, 1f), 80, 40) { alpha, x, y ->
            assertEquals(79, x)
            assertEquals(39, y)
            alpha
        }
        assertEquals(235, selected)
    }

    @Test
    fun ignoresTransparentBackgroundAndFaintEdges() {
        val point = ClothingPoint(0.5f, 0.25f)
        assertNull(selectSubject(listOf(0, 16), point, 80, 40) { alpha, x, y ->
            assertEquals(40, x)
            assertEquals(10, y)
            alpha
        })
    }

    @Test
    fun rejectsInvalidCoordinates() {
        assertFailsWith<IllegalArgumentException> { ClothingPoint(-0.1f, 0f) }
        assertFailsWith<IllegalArgumentException> { ClothingPoint(0f, Float.NaN) }
        assertFailsWith<IllegalArgumentException> { ClothingPoint(0f, 1.1f) }
    }
}
