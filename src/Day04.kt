fun main() {
    fun calculateShortestInstructionLength(barcode: String): Int = (1..barcode.length).first { length ->
        val instructions = barcode.take(length)
        instructions.allIndexed { index, instruction ->
            val characters = (index..barcode.lastIndex step length).map {
                barcode[it]
            }.toSet()
            when (instruction) {
                '?' -> characters.size == 1 || (characters.size <= 2 && '?' in characters)
                else -> setOf(instruction, '?').containsAll(characters)
            }
        }
    }


    fun part1(input: List<String>): Int = input.sumOf {
        calculateShortestInstructionLength(it)
    }

    fun part2(input: List<String>): Int = calculateShortestInstructionLength(input.joinToString(""))

    val testInput = readInput("Day04_test")
    check(part1(testInput) == 16)
    val testInput2 = readInput("Day04_test2")
    check(part2(testInput2) == 16)

    val input = readInput("Day04")
    part1(input).println()
    part2(input).println()
}
