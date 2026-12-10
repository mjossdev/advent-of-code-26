fun main() {
    fun List<String>.shortestPath(start: Point): Int {
        val explored = mutableSetOf(start)
        val queue = ArrayDeque(explored)
        val parents = mutableMapOf<Point, Point>()
        while (queue.isNotEmpty()) {
            val v = queue.removeFirst()
            if (this[v] == 'S') {
                return generateSequence(v) { parents[it] }.count() - 1
            }
            Direction.entries.asSequence()
                .map {
                    v.next(it)
                }.filter {
                    it !in explored && this[it] != '#'
                }.forEach {
                    explored.add(it)
                    parents[it] = v
                    queue.addLast(it)
                }
        }
        error("no path found")
    }

    fun List<String>.shortestBroadcastPath(start: List<Point>): Int {
        val explored = mutableSetOf(start)
        val queue = ArrayDeque(explored)
        val parents = mutableMapOf<List<Point>, List<Point>>()
        while (queue.isNotEmpty()) {
            val v = queue.removeFirst()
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
                }.filter {
                    it !in explored
                }.forEach { w ->
                    explored.add(w)
                    parents[w] = v
                    queue.addLast(w)
                    if (w.all { this[it] == 'S' }) {
                        return generateSequence(w) { parents[it] }.count() - 1
                    }
                }
        }
        error("no path found")
    }


    fun part1(input: List<String>): Long {
        val regions = input.split { it.isBlank() }
        return regions.productOf { region: List<String> ->
            val starts = region.points().filter { region[it] == '@' }
            starts.sumOf {
                region.shortestPath(it)
            }.toLong()
        }
    }

    fun part2(input: List<String>): Long {
        val regions = input.split { it.isBlank() }
        return regions.parallelStream().mapToLong { region ->
            val starts = region.points().filter { region[it] == '@' }
            region.shortestBroadcastPath(starts).toLong()
        }.reduce(1L, Long::times)
    }

    val testInput = readInput("Day10_test")
    check(part1(testInput) == 48384L)
    check(part2(testInput) == 21L * 16L * 34L)

    val input = readInput("Day10")
    part1(input).println()
    part2(input).println()
}
