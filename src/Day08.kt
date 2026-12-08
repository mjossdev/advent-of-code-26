import kotlin.math.ceil

fun main() {
    data class PasswordSpec(val seed: String, val start: Int, val length: Int)

    fun List<String>.toPasswordSpec(): PasswordSpec {
        val [seed, start, length] = map { it.split(": ").last() }
        return PasswordSpec(seed, start.toInt(), length.toInt())
    }

    fun String.generate() = sequence {
        // use ArrayDeque instead of StringBuilder for O(1) removeFirst
        val characters = ArrayDeque(toList())
        yieldAll(characters)
        for (step in 1..Int.MAX_VALUE) {
            val nextPart = characters.take(step).reversed()
            yieldAll(nextPart)
            characters.removeFirst()
            characters.addAll(nextPart)
        }
    }

    fun part1(input: List<String>): String {
        (val seed, val start, val length) = input.toPasswordSpec()
        return seed.generate()
            .drop(start - 1)
            .take(length)
            .joinToString("")
    }

    tailrec fun String.charAtIndex(index: Long): Char {
        if (index < length) {
            return this[index.toInt()]
        }
        val x = midnightFormula(1.0, 1.0, -2.0 * (index + 1 - length)).max()
        val step = ceil(x).toLong()
        val minIndex = length + littleGauss(step - 1)
        val indexInStep = index - minIndex
        return charAtIndex(step + step - 2 - indexInStep)
    }

    fun part2(input: List<String>): String {
        (val seed, val start, val length) = input.toPasswordSpec()
        val startIndex = start - 1L + 100000000000000
        return (startIndex..<startIndex + length).joinToString("") {
            seed.charAtIndex(it).toString()
        }
    }

    val testInput = readInput("Day08_test")
    check(part1(testInput) == "dceacbed")
    check(part2(testInput) == "edebcaac")

    val input = readInput("Day08")
    part1(input).println()
    part2(input).println()
}
