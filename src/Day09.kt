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

    fun Char.toTrace(): Set<Direction>? = when (this) {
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

    fun Trace?.printTime(): Long = when (this) {
        null, obstructed -> 0L
        vertical -> 2L
        horizontal -> 3L
        f -> 5L
        seven -> 7L
        l -> 11L
        j -> 13L
        else -> error("invalid trace $this")
    }

    fun Mainboard.getTrace(point: Point): Trace? = get(point, obstructed)

    fun Mainboard.mutableCopy() = mapTo(mutableListOf()) { it.toMutableList() }

    fun Point.positionFactor() = 1L + row + col * 1000L

    fun Mainboard.printTime(): Long = points().sumOf { p ->
        getTrace(p).printTime() * p.positionFactor()
    }

    fun Mainboard.repair(): Mainboard {
        val mainboard = map { it.toMutableList() }.toMutableList()
        var points = mainboard.points()
        do {
            var changed = false
            points = points.filter {
                mainboard[it] == null
            }
            points.forEach { p ->
                var directions = Direction.entries.filter {
                    val trace = mainboard.getTrace(p.next(it))
                    trace != null && it.opposite in trace
                }
                if (directions.size < 2) {
                    directions = Direction.entries.filter {
                        val trace = mainboard.getTrace(p.next(it))
                        trace == null || it.opposite in trace
                    }
                }
                if (directions.size == 2) {
                    mainboard[p] = EnumSet.copyOf(directions)
                    changed = true
                }
            }
        } while (changed)
        return mainboard
    }

    class MainboardRepairer(mainboard: Mainboard) {
        private val mainboard = mainboard.repair().mutableCopy()

        fun fullyRepair(): Mainboard {
            val segments = createSegmentMap().toMutableMap()
            do {
                var changed = false
                var completePoints = segments.keys.filter { mainboard.getTrace(it)!!.size == 2 }
                while (completePoints.isNotEmpty()) {
                    completePoints = buildList {
                        for (completePoint in completePoints) {
                            val trace = mainboard.getTrace(completePoint)!!
                            val directions = trace.filter {
                                val trace = mainboard.getTrace(completePoint.next(it))
                                trace == null || trace.size == 1
                            }
                            for (direction in directions) {
                                val segmentEnd = segments.remove(completePoint)!!
                                val nextPoint = completePoint.next(direction)
                                val nextTrace = mainboard.getTrace(nextPoint)
                                changed = true
                                if (nextTrace == null) {
                                    mainboard[nextPoint] = EnumSet.of(direction.opposite)
                                    segments[nextPoint] = segmentEnd
                                    segments[segmentEnd] = nextPoint
                                } else {
                                    mainboard[nextPoint] = EnumSet.of(nextTrace.single(), direction.opposite)
                                    add(nextPoint)
                                    val otherSegmentEnd = segments.remove(nextPoint)!!
                                    segments[otherSegmentEnd] = segmentEnd
                                    segments[segmentEnd] = otherSegmentEnd
                                }
                            }
                        }
                    }
                }
                segments.keys.filter { mainboard.getTrace(it)!!.size == 1 }.forEach {  incompletePoint ->
                    val trace = mainboard.getTrace(incompletePoint)!!
                    var onlyDirection = Direction.entries.singleOrNull {
                        val otherPoint = incompletePoint.next(it)
                        val otherTrace = mainboard.getTrace(otherPoint)
                        it !in trace && otherTrace != null && it.opposite in otherTrace
                    }
                    if (onlyDirection == null) {
                        val possibleDirections = Direction.entries.filter {
                            val otherPoint = incompletePoint.next(it)
                            val otherTrace = mainboard.getTrace(otherPoint)
                            it !in trace && (otherTrace == null || otherTrace.size == 1 || it.opposite in otherTrace)
                        }
                        onlyDirection = if (possibleDirections.size == 1) {
                            possibleDirections.single()
                        } else {
                            val segmentEnd = segments.getValue(incompletePoint)
                            possibleDirections.singleOrNull {
                                incompletePoint.next(it) != segmentEnd
                            }
                        }
                    }
                    if (onlyDirection != null) {
                        changed = true
                        val trace = mainboard.getTrace(incompletePoint)!!
                        mainboard[incompletePoint] = EnumSet.of(trace.single(), onlyDirection)
                        val nextPoint = incompletePoint.next(onlyDirection)
                        val nextTrace = mainboard.getTrace(nextPoint)
                        if (nextTrace != null && onlyDirection.opposite in nextTrace) {
                            val segmentEnd = segments.remove(incompletePoint)!!
                            val otherSegmentEnd = segments.remove(nextPoint)!!
                            segments[segmentEnd] = otherSegmentEnd
                            segments[otherSegmentEnd] = segmentEnd
                        }
                    }
                }
                if (!changed) {
                    for (point in mainboard.points()) {
                        val trace = mainboard.getTrace(point)
                        if (trace != null) {
                            continue
                        }
                        val possibleDirections = Direction.entries.filter {
                            val otherPoint = point.next(it)
                            val otherTrace = mainboard.getTrace(otherPoint)
                            otherTrace == null || otherTrace.size == 1
                        }
                        if (possibleDirections.size == 2) {
                            mainboard[point] = EnumSet.copyOf(possibleDirections)
                            segments[point] = point
                            break
                        }
                    }
                }
            } while (mainboard.any { line -> line.any { it == null || it.size == 1 } })
            return mainboard
        }

        private fun createSegmentMap(): Map<Point, Point> {
            val startPoints = mainboard.points().filter { p ->
                val trace = mainboard.getTrace(p)
                trace != null && (trace.any { mainboard.getTrace(p.next(it)) == null } || trace.size == 1)
            }
            return buildMap {
                for (startPoint in startPoints) {
                    if (startPoint in this) {
                        continue
                    }
                    var currentPoint = startPoint
                    var direction = mainboard.getTrace(startPoint)!!.singleOrNull { mainboard.getTrace(startPoint.next(it)) != null }
                    while (direction != null) {
                        currentPoint = currentPoint.next(direction)
                        direction = mainboard.getTrace(currentPoint)!!.singleOrNull { !it.isOpposite(direction) && mainboard.getTrace(currentPoint.next(it)) != null }
                    }
                    this[startPoint] = currentPoint
                    this[currentPoint] = startPoint
                }
            }
        }
    }


    fun part1(input: List<String>): Long = input.toMainboard().repair().printTime()

    fun part2(input: List<String>): Long {
        val mainboard = input.toMainboard()

        return MainboardRepairer(mainboard)
            .fullyRepair()
            .printTime()
    }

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
