package com.bukkubukku.core.imageprocessing

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PhotoPickerTest {
    @Test
    fun ignoresDoubleTapAndAllowsReselectionAfterFinish() {
        val picker = PhotoPicker()
        var launches = 0
        repeat(2) { picker.open { launches++ } }
        assertEquals(1, launches)
        picker.finish()
        picker.open { launches++ }
        assertEquals(2, launches)
    }

    @Test
    fun allowsRetryAfterLaunchThrows() {
        val picker = PhotoPicker()
        assertFailsWith<IllegalStateException> { picker.open { error("launch failed") } }
        var launches = 0
        picker.open { launches++ }
        assertEquals(1, launches)
    }
}
