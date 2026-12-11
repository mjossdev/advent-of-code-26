import kotlin.math.max
import kotlin.math.min

fun main() {
    abstract class Instruction(val value: Long, val range: LongRange) {
        fun apply(acc: Long): Long = if (acc in range) {
            operation(acc)
        } else {
            acc
        }

        abstract fun operation(acc: Long): Long
        abstract fun reverseOperation(acc: Long): Long
    }

    class AddInstruction(value: Long, range: LongRange) : Instruction(value, range) {
        override fun operation(acc: Long): Long = acc + value
        override fun reverseOperation(acc: Long): Long = acc - value
    }

    class SubInstruction(value: Long, range: LongRange) : Instruction(value, range) {
        override fun operation(acc: Long): Long = value - acc
        override fun reverseOperation(acc: Long): Long = operation(acc)
    }

    val addInstructionRegex = Regex("""^acc = acc \+ (-?\d+)(?: if acc ([><]) (-?\d+))?$""")
    val subInstructionRegex = Regex("""^acc = (-?\d+) - acc(?: if acc ([><]) (-?\d+))?$""")

    fun parseRange(operator: String, value: String): LongRange = when (operator) {
        "<" -> Long.MIN_VALUE..<value.toLong()
        ">" -> value.toLong() + 1L..Long.MAX_VALUE
        else -> Long.MIN_VALUE..Long.MAX_VALUE
    }

    fun List<Instruction>.run(acc: Long): Long = fold(acc) { acc, instruction -> instruction.apply(acc) }

    fun String.toInstruction(): Instruction {
        addInstructionRegex.matchEntire(this)?.let {
            val [value, conditionOperator, conditionValue] = it.destructured
            val range = parseRange(conditionOperator, conditionValue)
            return AddInstruction(value.toLong(), range)
        }
        subInstructionRegex.matchEntire(this)?.let {
            val [value, conditionOperator, conditionValue] = it.destructured
            val range = parseRange(conditionOperator, conditionValue)
            return SubInstruction(value.toLong(), range)
        }
        error("Could not parse $this")
    }

    fun part1(input: List<String>): Long {
        val instructions = input.map { it.toInstruction() }
        return instructions.run(2026L)
    }

    fun part2(input: List<String>): Long {
        val instructions = input.map { it.toInstruction() }
        val target = 2026L
        val ranges = instructions.asReversed().fold(listOf(target..target)) { acc, instruction ->
            acc.flatMap {
                val prev = it.shift(instruction::reverseOperation)
                buildList {
                    if (prev.overlaps(instruction.range)) {
                        add(max(prev.first, instruction.range.first)..min(prev.last, instruction.range.last))
                    }
                    if (it.overlaps(instruction.range)) {
                        if (it.first !in instruction.range) {
                            add(it.first..<instruction.range.first)
                        }
                        if (it.last !in instruction.range) {
                            add(instruction.range.last + 1..it.last)
                        }
                    } else {
                        add(it)
                    }
                }
            }.merge()
        }
        return ranges.sumOf { it.last - it.first + 1 }
    }

    val testInput = readInput("Day11_test")
    check(part1(testInput) == 3545L)
    check(part2(testInput) == 40L)

    val input = readInput("Day11")
    part1(input).println()
    part2(input).println()
}
