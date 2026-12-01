fun main() {
    fun part1(input: List<String>): Int {
        return input.map { it.toInt() }
            .eachCount()
            .asSequence()
            .sortedByDescending { it.value }
            .take(3)
            .productOf { it.key }
    }

    fun part2(input: List<String>): Int {
        return input.map { it.toInt() }
            .eachCount()
            .asSequence()
            .sortedBy{ it.value }
            .take(3)
            .productOf { it.key }
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day01_test")
    check(part1(testInput) == 186276)
    check(part2(testInput) == 193050)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
