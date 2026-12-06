import kotlin.math.abs
import kotlin.math.sqrt

fun main() {
    class Grid<T> {
        private val connections = mutableMapOf<T, MutableSet<T>>()

        fun insert(a: T, b: T) {
            connections.getOrPut(a) { mutableSetOf() }.add(b)
            connections.getOrPut(b) { mutableSetOf() }.add(a)
        }

        fun nodesWithNeighbors(n: Int) = connections.filter { it.value.size == n }.keys

        fun traverse(start: T): Sequence<Set<T>> = sequence {
            val allTraversed = mutableSetOf<T>()
            var current = setOf(start)
            while (current.isNotEmpty()) {
                yield(current)
                allTraversed.addAll(current)
                current = current.flatMap { connections.getValue(it) }.filter { it !in allTraversed }.toSet()
            }
        }

        fun nodes(): Set<T> = connections.keys
        fun neighbors(node: T): Set<T> = connections.getValue(node)
    }

    fun readGrid(input: List<String>): Grid<Int> {
        val grid = Grid<Int>()
        input.forEach {
            val [a, bs] = it.split('-')
            bs.split(',').forEach { b ->
                grid.insert(a.toInt(), b.toInt())
            }
        }
        return grid
    }

    fun part1(input: List<String>): Int {
        val grid = readGrid(input)
        val corners = grid.nodesWithNeighbors(2)
        val iterators = corners.map { grid.traverse(it).iterator() }
        var intersection = emptySet<Int>()
        while (intersection.isEmpty()) {
            intersection = iterators.map { it.next() }.reduce(Set<Int>::intersect)
        }
        return intersection.single()
    }

    fun part2(input: List<String>, target: Int, expectedCoordinates: Map<Int, Coordinate>): String {
        val grid = readGrid(input)
        val nodes = grid.nodes()
        val coordRange = 0..<sqrt(nodes.size.toDouble()).toInt()
        val coordinateByNode = mutableMapOf<Int, Coordinate>()
        val nodeByCoordinate = mutableMapOf<Coordinate, Int>()

        fun setCoordinate(node: Int, coordinate: Coordinate) {
            coordinateByNode[node] = coordinate
            nodeByCoordinate[coordinate] = node
        }

        val corners = grid.nodesWithNeighbors(2)
        // use arbitrary top left corner, we'll worry about the actual coordinates and correct orientation later
        val topLeft = corners.first()
        setCoordinate(topLeft, Coordinate(0, 0))
        val neighbors = grid.neighbors(topLeft)

        var topEdge = neighbors.first()
        setCoordinate(topEdge, Coordinate(1, 0))
        while (grid.neighbors(topEdge).size == 3) {
            val next = grid.neighbors(topEdge).single {
                it !in coordinateByNode && grid.neighbors(it).size <= 3
            }
            setCoordinate(next, coordinateByNode.getValue(topEdge).next(Direction.RIGHT))
            topEdge = next
        }

        var leftEdge = neighbors.last()
        setCoordinate(leftEdge, Coordinate(0, 1))
        while (grid.neighbors(leftEdge).size == 3) {
            val next = grid.neighbors(leftEdge).single {
                it !in coordinateByNode && grid.neighbors(it).size <= 3
            }
            setCoordinate(next, coordinateByNode.getValue(leftEdge).next(Direction.DOWN))
            leftEdge = next
        }

        while (nodes.any { it !in coordinateByNode }) {
            coordinateByNode.toMap().forEach { [node, coordinate] ->
                val unplacedNeighbors = grid.neighbors(node).filter { neighbor -> neighbor !in coordinateByNode }
                if (unplacedNeighbors.size == 1) {
                    val coordinate = Direction.entries.map { coordinate.next(it) }.single {
                       it.x in coordRange && it.y in coordRange && it !in nodeByCoordinate
                    }
                    setCoordinate(unplacedNeighbors.single(), coordinate)
                }
            }
        }

        val pairs = expectedCoordinates.entries.allPairs()

        if (
            pairs.any { [e1, e2] ->
                val actual1 = coordinateByNode.getValue(e1.key)
                val actual2 = coordinateByNode.getValue(e2.key)
                abs(actual2.x - actual1.x) != abs(e2.value.x - e1.value.x)
            }) {
            // swap x and y axis
            coordinateByNode.replaceAll { _, (val x, val y) -> Coordinate(y, x) }
        }

        if (
            pairs.any { [e1, e2] ->
                val actual1 = coordinateByNode.getValue(e1.key)
                val actual2 = coordinateByNode.getValue(e2.key)
                e1.value.x < e2.value.x && actual1.x > actual2.x
            }) {
            // invert x axis
            coordinateByNode.replaceAll { _, c ->  c.copy(x = coordRange.last - c.x)}
        }

        if (
            pairs.any { [e1, e2] ->
                val actual1 = coordinateByNode.getValue(e1.key)
                val actual2 = coordinateByNode.getValue(e2.key)
                e1.value.y < e2.value.y && actual1.y > actual2.y
            }
        ) {
            // invert y axis
            coordinateByNode.replaceAll { _, c ->  c.copy(y = coordRange.last - c.y)}
        }

        val expected = expectedCoordinates.entries.first()
        val actual = coordinateByNode.getValue(expected.key)
        val xOffset = expected.value.x - actual.x
        val yOffset = expected.value.y - actual.y
        coordinateByNode.replaceAll { _, (val x, val y) -> Coordinate(x + xOffset, y + yOffset) }

        return coordinateByNode.getValue(target).toString()
    }

    val testInput = readInput("Day06_test")
    check(part1(testInput) == 6)
    check(
        part2(
            testInput,
            7,
            mapOf(
                1 to Coordinate(11, 20),
                2 to Coordinate(10, 22),
                3 to Coordinate(12, 20)
            )
        ) == "12,22"
    )

    val input = readInput("Day06")
    part1(input).println()
    // 42,47 wrong
    // 43,48 wrong
    part2(
        input,
        2026,
        mapOf(
            1 to Coordinate(47, 30),
            2 to Coordinate(29, 59),
            3 to Coordinate(56, 35)
        )
    ).println()
}
