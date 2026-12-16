import java.util.PriorityQueue

fun main() {
    class Pathfinder(val region: List<String>) {
        private val distanceCache = mutableMapOf<Point, Int>()

        fun shortestPath(start: Point): Int {
            if (start in distanceCache) {
                return distanceCache.getValue(start)
            }
            val explored = mutableSetOf(start)
            val queue = ArrayDeque(explored)
            val parents = mutableMapOf<Point, Point>()
            while (queue.isNotEmpty()) {
                val v = queue.removeFirst()
                if (region[v] == 'S') {
                    distanceCache[v] = 0
                }
                if (v in distanceCache) {
                    val distance = distanceCache.getValue(v)
                    generateSequence(v) { parents[it] }.forEachIndexed { index, point ->
                        distanceCache[point] = distance + index
                    }
                    return distanceCache.getValue(start)
                }
                Direction.entries.asSequence()
                    .map {
                        v.next(it)
                    }.filter {
                        it !in explored && region[it] != '#'
                    }.forEach {
                        explored.add(it)
                        parents[it] = v
                        queue.addLast(it)
                    }
            }
            error("no path found")
        }
    }

    fun List<String>.shortestBroadcastPath(start: List<Point>): Int {
        val pathfinder = Pathfinder(this)
        val dist = mutableMapOf(start to 0)
        val queue = PriorityQueue<Pair<List<Point>, Int>>(Comparator.comparingInt { it.second })
        queue.add(start to 0)
        val parents = mutableMapOf<List<Point>, List<Point>>()
        while (queue.isNotEmpty()) {
            val v = queue.remove().first
            if (v.all { this[it] == 'S' }) {
                return dist.getValue(v)
            }
            Direction.entries.asSequence()
                .map { direction ->
                    v.map {
                        val next = it.next(direction)
                        if (this[next] != '#') {
                            next
                        } else {
                            it
                        }
                    }
                }.forEach { w ->
                    val distance = dist.getValue(v) + 1
                    if (distance < (dist[w] ?: Int.MAX_VALUE)) {
                        dist[w] = distance
                        parents[w] = v
                        queue.add(w to dist.getValue(w) + w.maxOf { pathfinder.shortestPath(it) })
                    }
                }
        }
        error("no path found")
    }


    fun part1(input: List<String>): Long {
        val regions = input.split { it.isBlank() }
        return regions.productOf { region: List<String> ->
            val pathfinder = Pathfinder(region)
            val starts = region.points().filter { region[it] == '@' }
            starts.sumOf {
                pathfinder.shortestPath(it)
            }.toLong()
        }
    }

    fun part2(input: List<String>): Long {
        val regions = input.split { it.isBlank() }
        return regions.productOf { region ->
            val starts = region.points().filter { region[it] == '@' }
            region.shortestBroadcastPath(starts).toLong()
        }
    }

    val testInput = readInput("Day10_test")
    check(part1(testInput) == 48384L)
    check(part2(testInput) == 21L * 16L * 34L)

    val input = readInput("Day10")
    part1(input).println()
    part2(input).println()
}
