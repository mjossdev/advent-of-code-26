import java.util.EnumMap

private enum class Waypoint {
    R, O, Y, G, B, V;

    fun distanceTo(other: Waypoint): Int = when {
        this == other -> Waypoint.entries.size
        this < other -> other.ordinal - ordinal
        this > other -> Waypoint.entries.size - ordinal + other.ordinal
        else -> error("unreachable")
    }

    val prev get() = when (this) {
        R -> V
        else -> entries[ordinal - 1]
    }

    companion object {
        fun valueOf(c: Char) = valueOf(c.uppercase())
    }
}

fun main() {
    fun part1(input: String): Int {
        var pos = Waypoint.R
        var distance = 0
        input.map(Waypoint::valueOf).forEach {
            distance += pos.distanceTo(it)
            pos = it
        }
        return distance
    }

    fun part2(input: String): Int {
        var pos = Waypoint.R
        val program = EnumMap(input.map(Waypoint::valueOf).eachCount()).withDefault { 0 }
        var distance = 0
        while (program.values.sum() > 0) {
            var nextPos = pos
            while (program.getValue(nextPos) == 0) {
                nextPos = nextPos.prev
            }
            program[nextPos] = program.getValue(nextPos) - 1
            distance += pos.distanceTo(nextPos)
            pos = nextPos
        }
        return distance
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    check(part1("obbvb") == 16)
    check(part1("roygbv") == 11)
    check(part1("vbgyor") == 30)
    check(part1("vvvvvv") == 35)

    check(part2("rybryb") == 32)
    check(part2("vrvbvg") == 33)
    check(part2("groovyyoyo") == 55)
    check(part2("roygbvroygbvroygbv") == 103)


    // Read the input from the `src/Day01.txt` file.
    val input = readInputAsString("Day02")
    part1(input).println()
    part2(input).println()
}
