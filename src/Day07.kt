private sealed interface LocationInstruction {
    val name: String
}

private data class AbsoluteInstruction(override val name: String, val coordinate: Coordinate): LocationInstruction
private data class OffsetInstruction(override val name: String, val location: String, val xOffset: Int, val yOffset: Int): LocationInstruction
private data class BetweenInstruction(override val name: String, val location1: String, val location2: String): LocationInstruction

fun main() {
    val absoluteRegex = Regex("""^([A-Z]+) is at (\d+),(\d+)$""")
    val offsetRegex = Regex("""^([A-Z]+) is ([+-]\d+),([+-]\d+) from ([A-Z]+)$""")
    val betweenRegex = Regex("""^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$""")

    fun String.toInstruction(): LocationInstruction {
        absoluteRegex.matchEntire(this)?.let {
            val [name, x, y] = it.destructured
            return AbsoluteInstruction(name, Coordinate(x.toInt(), y.toInt()))
        }
        offsetRegex.matchEntire(this)?.let {
            val [name, x, y, location] = it.destructured
            return OffsetInstruction(name, location, x.toInt(), y.toInt())
        }
        betweenRegex.matchEntire(this)?.let {
            val [name, location1, location2] = it.destructured
            return BetweenInstruction(name, location1, location2)
        }
        error("Could not parse $this")
    }

    fun search(instructions: Iterable<LocationInstruction>, name: String): Coordinate {
        val [absoluteInstructions, relativeInstructions] = instructions.partition { it is AbsoluteInstruction }
        val locations = absoluteInstructions.filterIsInstance<AbsoluteInstruction>().associate { (val name, val coordinate) ->
            name to coordinate
        }.toMutableMap()
        val queue = ArrayDeque(relativeInstructions)
        while (name !in locations) {
            when (val instruction = queue.removeFirst()) {
                is OffsetInstruction -> {
                    (val name, val location, val xOffset, val yOffset) = instruction
                    val coordinate = locations[location]
                    if (coordinate != null) {
                        locations[name] = Coordinate(coordinate.x + xOffset, coordinate.y + yOffset)
                    } else {
                        queue.addLast(instruction)
                    }
                }
                is BetweenInstruction -> {
                    (val name, val location1, val location2) = instruction
                    val coordinate1 = locations[location1]
                    val coordinate2 = locations[location2]
                    if (coordinate1 != null && coordinate2 != null) {
                        locations[name] = Coordinate((coordinate1.x + coordinate2.x) / 2, (coordinate1.y + coordinate2.y) / 2)
                    } else {
                        queue.addLast(instruction)
                    }
                }
                is AbsoluteInstruction -> error("expected relative instruction")
            }
        }
        return locations.getValue(name)
    }

    fun part1(input: List<String>): String {
        val instructions = input.map { it.toInstruction() }
        return search(instructions, "SHOVEL").toString()
    }

    fun part2(input: List<String>): String {
        val instructions = input.map { it.toInstruction() }
        return search(instructions, "X").toString()
    }

    val testInput = readInput("Day07_test")
    check(part1(testInput) == "10185,13797")

    val input = readInput("Day07")
    part1(input).println()
    part2(input).println()
}
