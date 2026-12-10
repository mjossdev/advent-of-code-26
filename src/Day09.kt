import java.util.EnumSet

private typealias Trace = Set<Direction>
private typealias Mainboard = List<List<Trace?>>


fun main() {
    val vertical: Set<Direction> = EnumSet.of(Direction.UP, Direction.DOWN)
    val horizontal: Set<Direction> = EnumSet.of(Direction.LEFT, Direction.RIGHT)
    val f: Set<Direction> = EnumSet.of(Direction.DOWN, Direction.RIGHT)
    val seven: Set<Direction> = EnumSet.of(Direction.DOWN, Direction.LEFT)
    val l: Set<Direction> = EnumSet.of(Direction.UP, Direction.RIGHT)
    val j: Set<Direction> = EnumSet.of(Direction.UP, Direction.LEFT)
    val obstructed = emptySet<Direction>()

    fun Char.toTrace(): Set<Direction>? = when(this) {
        '#' -> obstructed
        '|' -> vertical
        '-' -> horizontal
        'F' -> f
        '7' -> seven
        'L' -> l
        'J' -> j
        '.' -> null
        else -> error("invalid character: $this")
    }

    fun List<String>.toMainboard() = map { line ->
        line.map { it.toTrace() }
    }

    fun Trace?.printTime(): Long = when(this) {
        null, obstructed -> 0L
        vertical -> 2L
        horizontal -> 3L
        f -> 5L
        seven -> 7L
        l -> 11L
        j -> 13L
        else -> error("invalid trace $this")
    }

    fun Point.positionFactor() = 1L + row + col * 1000L

    fun Mainboard.printTime(): Long = points().sumOf { p ->
        this[p].printTime() * p.positionFactor()
    }

    fun Mainboard.isSingleLoop(): Boolean {
        val points = points()
        if (points.any { this[it] == null }) {
            return false
        }
        val tracePoints = points.filter { this[it] != obstructed }
        val start = tracePoints.first()
        val traversedPoints = mutableSetOf<Point>()
        var current = start
        var previousDirection: Direction? = null
        do {
            traversedPoints.add(current)
            val nextDirection = this[current]!!.first { it != previousDirection?.opposite }
            current = current.next(nextDirection)
            previousDirection = nextDirection
        } while (current != start)
        return traversedPoints == tracePoints.toSet()
    }

    fun Mainboard.repair(): Mainboard? {
        val mainboard = map { it.toMutableList() }.toMutableList()
        var points = mainboard.points()
        do {
            var changed = false
            points = points.filter {
                mainboard[it] == null
            }
            points.forEach { p ->
                var directions = Direction.entries.filter {
                    val trace = mainboard.get(p.next(it), obstructed)
                    trace != null && it.opposite in trace
                }
                if (directions.size > 2) {
                    return null
                }
                if (directions.size < 2) {
                    directions = Direction.entries.filter {
                        val trace = mainboard.get(p.next(it), obstructed)
                        trace == null || it.opposite in trace
                    }
                }
                // mainboard is invalid
                if (directions.size < 2) {
                    return null
                }
                if (directions.size == 2) {
                    mainboard[p] = EnumSet.copyOf(directions)
                    changed = true
                }
            }
        } while (changed)
        return mainboard
    }

    fun Mainboard.fullyRepair(): Mainboard? {
        val mainboard = repair() ?: return null
        val point = mainboard.points().filter { p ->
            mainboard[p] == null && Direction.entries.any {
                val trace = mainboard.get(p.next(it), obstructed)
                trace != null && it.opposite in trace
            }
        }.minByOrNull { p ->
            Direction.entries.count {
                mainboard.get(p.next(it), obstructed) == null
            }
        }

        if (point == null) {
            return if (mainboard.isSingleLoop()) {
                mainboard
            } else {
                null
            }
        }
        val clearDirection = Direction.entries.singleOrNull {
            val trace = mainboard.get(point.next(it), obstructed)
            trace != null && it.opposite in trace
        }
        if (clearDirection == null) {
            return null
        }
        val otherDirections = Direction.entries.filter {
            mainboard.get(point.next(it), obstructed) == null
        }
        return otherDirections.firstNotNullOfOrNull { direction ->
            val attempt = mainboard.map { it.toMutableList() }.toMutableList()
            attempt[point] = EnumSet.of(clearDirection, direction)
            attempt.fullyRepair()
        }
    }

    fun part1(input: List<String>): Long = input.toMainboard().repair()!!.printTime()

    fun part2(input: List<String>): Long = input
        .toMainboard()
        .fullyRepair()!!
        .printTime()

    val testInput = readInput("Day09_test")
    val testInput2 = readInput("Day09_test2")
    val testInput3 = readInput("Day09_test3")
    check(part1(testInput) == 290521L)
    check(part1(testInput2) == 50104L)
    check(part1(testInput3) == 1853455L)

    check(part2(testInput) == 662985L)
    check(part2(testInput2) == 50104L)
    check(part2(testInput3) == 2663193L)



    val input = readInput("Day09")
    part1(input).println()
    part2(input).println()
}
