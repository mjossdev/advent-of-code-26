import java.math.BigInteger
import java.security.MessageDigest
import kotlin.experimental.ExperimentalTypeInference
import kotlin.io.path.Path
import kotlin.io.path.readText
import kotlin.math.max
import kotlin.math.min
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
@OptIn(ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
fun <T> Iterable<T>.productOf(selector: (T) -> Int): Int = fold(1) { acc, element -> acc * selector(element) }
@OptIn(ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
fun <T> Iterable<T>.productOf(selector: (T) -> Long): Long = fold(1L) { acc, element -> acc * selector(element) }


data class Point(val row: Int, val col: Int)
enum class Direction {
    UP, RIGHT, DOWN, LEFT;

    val opposite
        get() = when (this) {
            UP -> DOWN
            DOWN -> UP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }

    fun isOpposite(other: Direction) = opposite == other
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
operator fun <T> List<List<T>>.get(point: Point): T? {
    (val row, val col) = point
    return getOrNull(row)?.getOrNull(col)
}
fun <T> List<List<T>>.get(point: Point, outOfBoundsValue: T): T {
    (val row, val col) = point
    if (row !in this.indices || col !in this[row].indices) {
        return outOfBoundsValue
    }
    return this[row][col]
}


operator fun <T> MutableList<MutableList<T>>.set(point: Point, element: T) {
    this[point.row][point.col] = element
}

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

fun <T> List<T>.split(predicate: (T) -> Boolean): List<List<T>> = buildList {
    var current = mutableListOf<T>()
    this@split.forEach {
        if (predicate(it)) {
            add(current)
            current = mutableListOf()
        } else {
            current.add(it)
        }
    }
    if (current.isNotEmpty()) {
        add(current)
    }
}

fun LongRange.overlaps(other: LongRange) = first in other || last in other || other.first in this || other.last in this
fun LongRange.shift(transform: (Long) -> Long): LongRange {
    val a = transform(first)
    val b = transform(last)
    return min(a,b)..max(a,b)
}
fun Iterable<LongRange>.merge(): List<LongRange> {
    val iterator = sortedBy { it.first }.iterator()
    if (!iterator.hasNext()) return emptyList()
    var current = iterator.next()
    return buildList {
        while (iterator.hasNext()) {
            val next = iterator.next()
            if (next.first <= current.last + 1) {
                current = current.first..max(current.last, next.last)
            } else {
                add(current)
                current = next
            }
        }
        add(current)
    }
}
