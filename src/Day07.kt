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

    fun search(instructions: Iterable<LocationInstruction>, target: String): Coordinate {
        val locationCache = mutableMapOf<String, Coordinate>()
        val instructionByName = instructions.associateBy { it.name }
        fun resolve(name: String): Coordinate = locationCache.getOrPut(name) {
            when (val instruction = instructionByName.getValue(name)) {
                is AbsoluteInstruction -> instruction.coordinate
                is OffsetInstruction -> {
                    (val x, val y) = resolve(instruction.location)
                    Coordinate(x + instruction.xOffset, y + instruction.yOffset)
                }
                is BetweenInstruction -> {
                    (val x1 = x, val y1 = y) = resolve(instruction.location1)
                    (val x2 = x, val y2 = y) = resolve(instruction.location2)
                    val xSum = x1 + x2
                    val ySum = y1 + y2
                    check(xSum % 2 == 0)
                    check(ySum % 2 == 0)
                    Coordinate(xSum / 2, ySum / 2)
                }
            }
        }

        return resolve(target)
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
