import io.ksmt.KContext
import io.ksmt.expr.KApp
import io.ksmt.solver.z3.KZ3Solver
import io.ksmt.sort.KRealSort

private sealed interface LocationInstruction {
    val name: String
}

private data class AbsoluteInstruction(override val name: String, val coordinate: Coordinate) : LocationInstruction
private data class OffsetInstruction(
    override val name: String,
    val location: String,
    val xOffset: Int,
    val yOffset: Int
) : LocationInstruction

private data class BetweenInstruction(override val name: String, val location1: String, val location2: String) :
    LocationInstruction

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
        val locations =
            absoluteInstructions.filterIsInstance<AbsoluteInstruction>().associate { (val name, val coordinate) ->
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
                        locations[name] =
                            Coordinate((coordinate1.x + coordinate2.x) / 2, (coordinate1.y + coordinate2.y) / 2)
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
        val target = "X"
        val instructions = input.map { it.toInstruction() }
        val ctx = KContext()
        with(ctx) {
            KZ3Solver(this).use { solver ->
                val variables = mutableMapOf<String, Pair<KApp<KRealSort, *>, KApp<KRealSort, *>>>()
                fun getVariables(name: String) = variables.getOrPut(name) {
                    val x = mkConst("${name}_x", realSort)
                    val y = mkConst("${name}_y", realSort)
                    Pair(x, y)
                }

                val exprs = instructions.flatMap {
                    when (it) {
                        is AbsoluteInstruction -> {
                            val [x, y] = getVariables(it.name)
                            listOf(
                                x eq it.coordinate.x.expr.toRealExpr(),
                                y eq it.coordinate.y.expr.toRealExpr()
                            )
                        }

                        is OffsetInstruction -> {
                            val [x, y] = getVariables(it.name)
                            val [xl, yl] = getVariables(it.location)
                            listOf(
                                x eq xl + it.xOffset.expr.toRealExpr(),
                                y eq yl + it.yOffset.expr.toRealExpr()
                            )
                        }

                        is BetweenInstruction -> {
                            val [x, y] = getVariables(it.name)
                            val [x1, y1] = getVariables(it.location1)
                            val [x2, y2] = getVariables(it.location2)
                            listOf(
                                x eq (x1 + x2) / 2.expr.toRealExpr(),
                                y eq (y1 + y2) / 2.expr.toRealExpr()
                            )
                        }
                    }
                }
                solver.assert(exprs)
                solver.check()
                val model = solver.model()
                val [x, y] = getVariables(target)
                solver.check()
                model.println()
                return "${model.eval(x).toIntExpr()},${model.eval(y).toIntExpr()}"
            }
        }
    }

    val testInput = readInput("Day07_test")
    check(part1(testInput) == "10185,13797")

    val input = readInput("Day07")
    part1(input).println()
    part2(input).println()
}
