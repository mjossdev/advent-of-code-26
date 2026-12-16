import java.util.EnumMap
import java.util.PriorityQueue

fun main() {
    data class Room(val name: Char, val recursive: List<String>, val mundane: List<String>)
    data class CacheKey(val roomName: Char, val entrance: Direction, val level: Int)
    data class PathNode(val point: Point, val entrance: Direction)
    class RecursivePathfinder(rooms: List<Room>) {
        private val roomByName = rooms.associateBy { it.name }
        private val cache = mutableMapOf<CacheKey, Map<Direction, Long>>()
        private val edge = rooms.first().mundane.lastIndex
        private val mid = rooms.first().mundane.size / 2
        private val indices = 0..edge
        private val entrances = EnumMap(
            mapOf(
                Direction.LEFT to Point(mid, 0),
                Direction.UP to Point(0, mid),
                Direction.DOWN to Point(edge, mid),
                Direction.RIGHT to Point(mid, edge),
            )
        )
        private val sides = EnumMap(
            mapOf(
                Direction.LEFT to indices.map { Point(it, 0) },
                Direction.UP to indices.map { Point(0, it) },
                Direction.RIGHT to indices.map { Point(it, edge) },
                Direction.DOWN to indices.map { Point(edge, it) },
            )
        )

        fun shortestPath(roomName: Char, entrance: Direction, level: Int): Map<Direction, Long> = cache.getOrPut(CacheKey(roomName, entrance, level)) {
            val room = roomByName.getValue(roomName)
            if (level == 0) {
                mundanePath(room, entrance)
            } else {
                val start = sides.getValue(entrance).map { PathNode(it, entrance) }
                val dist = start.associateWithTo(mutableMapOf()) { 0L }
                val priorityQueue = PriorityQueue<Pair<PathNode, Long>>(Comparator.comparingLong { it.second })
                priorityQueue.addAll(start.map { it to 0L })
                val results = EnumMap<Direction, Long>(Direction::class.java)
                while (priorityQueue.isNotEmpty()) {
                    val [u, priority] = priorityQueue.remove()
                    if (priority > dist.getValue(u)) {
                        // node was already handled, skip ahead
                        continue
                    }
                    val innerRoom = room.recursive[u.point]!!
                    val exits = shortestPath(innerRoom, u.entrance, level - 1)
                    exits.forEach { [exit, cost] ->
                        val nextPoint = u.point.next(exit)
                        if (nextPoint.row !in indices || nextPoint.col !in indices) {
                            results[exit] = dist.getValue(u) + cost
                            return@forEach
                        }
                        val nextEntrance = exit.opposite
                        val nextNode = PathNode(nextPoint, nextEntrance)
                        val nextDistance = dist.getValue(u) + cost + 1L
                        if (nextDistance < (dist[nextNode] ?: Long.MAX_VALUE)) {
                            dist[nextNode] = nextDistance
                            priorityQueue.add(nextNode to nextDistance)
                        }
                    }
                }
                results
            }
        }

        private fun mundanePath(room: Room, entrance: Direction): Map<Direction, Long> {
            val plan = room.mundane
            val startPoint = entrances.getValue(entrance)
            val explored = mutableSetOf(startPoint)
            val queue = ArrayDeque(explored)
            val parents = mutableMapOf<Point, Point>()
            while (queue.isNotEmpty()) {
                val v = queue.removeFirst()
                v.neighbors().filter {
                    plan[it] == '.' && it !in explored
                }.forEach {
                    explored.add(it)
                    parents[it] = v
                    queue.addLast(it)
                }
            }
            return entrances.filterTo(EnumMap(Direction::class.java)) { [_, point] ->
                point in parents
            }.mapValuesTo(EnumMap(Direction::class.java)) { [_, point] ->
                generateSequence(point) { parents[it] }.count() - 1L
            }
        }
    }

    fun parseRooms(input: List<String>): List<Room> =
        input.split { it.isBlank() }.chunked(4).map { [header, recursive, mundane] ->
            val nameLine = header.single()
            val name = nameLine[nameLine.lastIndexOf('"') - 1]
            Room(name, recursive, mundane)
        }

    fun part1(input: List<String>, expansions: Int = 9): Long {
        val rooms = parseRooms(input)
        val pathfinder = RecursivePathfinder(rooms)
        val paths = pathfinder.shortestPath('T', Direction.LEFT, expansions)
        return paths.getValue(Direction.RIGHT)
    }

    val testInput = readInput("Day12_test")
    check(part1(testInput, 0) == 6L)
    check(part1(testInput, 1) == 40L)
    check(part1(testInput) == 19472200L)

    val input = readInput("Day12")
    part1(input).println()
}
