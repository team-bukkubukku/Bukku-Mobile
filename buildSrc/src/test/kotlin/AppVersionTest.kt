import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AppVersionTest {
    @Test
    fun calculatesCodeFromNameAndBuild() {
        assertEquals(1_000_000, AppVersion.codeOf("1.0.0", 0))
        assertEquals(2_030_405, AppVersion.codeOf("2.3.4", 5))
    }

    @Test
    fun continuesFromLastBuildToNextPatch() {
        val last = AppVersion.codeOf("1.0.0", 99)
        assertEquals(1_000_099, last)
        assertEquals(last + 1, AppVersion.codeOf("1.0.1", 0))
    }

    @Test
    fun continuesFromLastPatchToNextMinor() {
        val last = AppVersion.codeOf("1.0.99", 99)
        assertEquals(1_009_999, last)
        assertEquals(last + 1, AppVersion.codeOf("1.1.0", 0))
    }

    @Test
    fun continuesFromLastMinorToNextMajor() {
        val last = AppVersion.codeOf("1.99.99", 99)
        assertEquals(1_999_999, last)
        assertEquals(last + 1, AppVersion.codeOf("2.0.0", 0))
    }

    @Test
    fun returnsAllowedCodesForName() {
        assertEquals(1_000_000..1_000_099, AppVersion.codesOf("1.0.0"))
        assertEquals(1_000_100..1_000_199, AppVersion.codesOf("1.0.1"))
    }

    @Test
    fun rejectsBuildOutOfRange() {
        assertFailsWith<IllegalArgumentException> { AppVersion.codeOf("1.0.0", -1) }
        assertFailsWith<IllegalArgumentException> { AppVersion.codeOf("1.0.0", 100) }
    }

    @Test
    fun rejectsInvalidNames() {
        listOf("1.0", "1.0.0.0", "1.0.100", "1.100.0", "1000.0.0", "1.0.a", "1.0.0-beta").forEach { name ->
            assertFailsWith<IllegalArgumentException>(name) { AppVersion.codesOf(name) }
        }
    }
}
