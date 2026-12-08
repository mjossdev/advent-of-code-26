import java.math.BigInteger
import java.security.MessageDigest
import kotlin.io.path.Path
import kotlin.io.path.readText
import kotlin.math.sqrt

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = readInputAsString(name).lines()
fun readInputAsString(name: String) = Path("src/$name.txt").readText().trim()

/**
 * Converts string to md5 hash.
 */
fun String.md5() = BigInteger(1, MessageDigest.getInstance("MD5").digest(toByteArray()))
    .toString(16)
    .padStart(32, '0')

/**
 * The cleaner shorthand for printing output.
 */
fun Any?.println() = println(this)

fun <T> Iterable<T>.eachCount(): Map<T, Int> = groupingBy { it }.eachCount()
fun <T> Sequence<T>.eachCount(): Map<T, Int> = groupingBy { it }.eachCount()

fun <T> Sequence<T>.productOf(selector: (T) -> Int): Int = fold(1) { acc, element -> acc * selector(element) }

data class Point(val row: Int, val col: Int)
enum class Direction {
    UP, RIGHT, DOWN, LEFT
}

fun Point.verticalNeighbors() = listOf(
    next(Direction.UP),
    next(Direction.DOWN)
)

fun Point.horizontalNeighbors() = listOf(
    next(Direction.LEFT),
    next(Direction.RIGHT)
)

fun Point.diagonalNeighbors() = listOf(
    Point(row - 1, col - 1),
    Point(row - 1, col + 1),
    Point(row + 1, col - 1),
    Point(row + 1, col + 1)
)

fun Point.neighbors(): List<Point> = verticalNeighbors() + horizontalNeighbors()
fun Point.allNeighbors() = neighbors() + diagonalNeighbors()

fun Point.next(direction: Direction) = when (direction) {
    Direction.UP -> copy(row = row - 1)
    Direction.RIGHT -> copy(col = col + 1)
    Direction.DOWN -> copy(row = row + 1)
    Direction.LEFT -> copy(col = col - 1)
}

operator fun List<String>.get(point: Point) = getOrNull(point.row)?.getOrNull(point.col)
operator fun <T> List<List<T>>.get(point: Point) = getOrNull(point.row)?.getOrNull(point.col)

@JvmName("pointsListList")
fun List<List<Any?>>.points() = indices.flatMap { row ->
    this[row].indices.map { Point(row, it) }
}

@JvmName("pointsStringList")
fun List<String>.points() = indices.flatMap { row ->
    this[row].indices.map { Point(row, it) }
}

inline fun <T> Iterable<T>.sumOfIndexed(selector: (Int, T) -> Int): Int = foldIndexed(0) { index, acc, e ->
    acc + selector(index, e)
}

inline fun CharSequence.allIndexed(predicate: (Int, Char) -> Boolean): Boolean {
    forEachIndexed { index, c ->
        if (!predicate(index, c)) {
            return false
        }
    }
    return true
}

data class Coordinate(val x: Int, val y: Int) {
    override fun toString(): String = "$x,$y"
}

fun Coordinate.next(direction: Direction) = when (direction) {
    Direction.UP -> copy(y = y - 1)
    Direction.DOWN -> copy(y = y + 1)
    Direction.RIGHT -> copy(x = x + 1)
    Direction.LEFT -> copy(x = x - 1)
}

fun <T> Iterable<T>.allPairs(): List<Pair<T, T>> = flatMapIndexed { index, e ->
    drop(index + 1).map {
        Pair(e, it)
    }
}

fun midnightFormula(a: Double, b: Double, c: Double): Pair<Double, Double> {
    return Pair(
        (-b + sqrt(b * b - 4 * a * c)) / (2 * a),
        (-b - sqrt(b * b - 4 * a * c)) / (2 * a)
    )
}

fun littleGauss(n: Long) = (n * (n + 1)) / 2

fun <T: Comparable<T>> Pair<T, T>.max() = maxOf(first, second)
