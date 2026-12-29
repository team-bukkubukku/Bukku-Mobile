object AppVersion {
    private val NAME_REGEX = Regex("""\d{1,3}\.\d{1,2}\.\d{1,2}""")

    fun codesOf(name: String): IntRange {
        require(NAME_REGEX.matches(name)) { "Version name must be x.y.z: $name" }
        val (major, minor, patch) = name.split(".").map { it.toInt() }
        val first = major * 1_000_000 + minor * 10_000 + patch * 100
        return first..first + 99
    }

    fun codeOf(name: String, build: Int): Int {
        require(build in 0..99) { "Build must be 0..99: $build" }
        return codesOf(name).first + build
    }
}
