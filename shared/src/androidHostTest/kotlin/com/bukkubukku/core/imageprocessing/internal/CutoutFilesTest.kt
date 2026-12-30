package com.bukkubukku.core.imageprocessing.internal

import java.nio.file.Files
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours

class CutoutFilesTest {
    @Test
    fun deletesOnlyResultFoldersAtLeastOneDayOld() {
        val directory = Files.createTempDirectory("cutouts").toFile()
        try {
            val now = 1_800_000_000_000L
            fun result(ageHours: Int, name: String = UUID.randomUUID().toString()) =
                directory.resolve(name).apply {
                    check(mkdir())
                    listOf("original.png", "preview.png", "mask.png").forEach { resolve(it).writeText("test") }
                    check(setLastModified(now - ageHours.hours.inWholeMilliseconds))
                }

            val expired = result(25)
            val boundary = result(24)
            val recent = result(23)
            val unrelated = result(25, "other")
            val file = directory.resolve(UUID.randomUUID().toString()).apply {
                writeText("test")
                check(setLastModified(now - 25.hours.inWholeMilliseconds))
            }

            deleteExpiredCutouts(directory, now)

            assertFalse(expired.exists())
            assertFalse(boundary.exists())
            assertTrue(recent.resolve("original.png").exists())
            assertTrue(unrelated.resolve("preview.png").exists())
            assertTrue(file.exists())
        } finally {
            directory.deleteRecursively()
        }
    }
}
