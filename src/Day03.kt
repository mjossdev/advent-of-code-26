fun main() {
    fun part1(input: List<String>): Int {
        return input.points().filter { input[it] == '#' }.sumOf { topLeft ->
            val verticalNeighbors = (topLeft.row + 1..input.lastIndex).map {
                topLeft.copy(row = it)
            }.filter { input[it] == '#' }
            verticalNeighbors.count { bottomLeft ->
                val topRight = topLeft.copy(col = topLeft.col + (bottomLeft.row - topLeft.row))
                val bottomRight = Point(bottomLeft.row, topRight.col)
                input[topRight] == '#' && input[bottomRight] == '#'
            }
        }
    }

    fun part2(input: List<String>): Int {
        val trees = input.points().filter { input[it] == '#' }
        val squares = mutableSetOf<Set<Point>>()
        trees.forEachIndexed { index, a ->
            trees.drop(index + 1).forEach { b ->
                // https://math.stackexchange.com/questions/506785/given-two-diagonally-opposite-points-on-a-square-how-to-calculate-the-other-two
                val x1 = a.col.toDouble()
                val y1 = a.row.toDouble()

                val x2 = b.col.toDouble()
                val y2 = b.row.toDouble()

                val xc = (x1 + x2) / 2
                val yc = (y1 + y2) / 2

                val xd = (x1 - x2) / 2
                val yd = (y1 - y2) / 2

                val x3 = xc - yd
                val y3 = yc + xd

                val x4 = xc + yd
                val y4 = yc - xd

                val c = Point(y3.toInt(), x3.toInt())
                val d = Point(y4.toInt(), x4.toInt())

                if (c.col.toDouble() == x3
                    && c.row.toDouble() == y3
                    && d.col.toDouble() == x4
                    && d.row.toDouble() == y4
                    && input[c] == '#' && input[d] == '#'
                    ) {
                    squares.add(setOf(a, b, c, d))
                }
            }
        }
        return squares.size
    }

    check(part1("""
        #...#
        .....
        .....
        .....
        #...#
    """.trimIndent().lines()) == 1)
    check(part1("""
        .#..#
        .....
        .....
        .#..#
        .....
    """.trimIndent().lines()) == 1)
    check(part1("""
        .....
        .....
        .##..
        .##..
        .....
    """.trimIndent().lines()) == 1)
    check(part1("""
        .....
        .....
        .##..
        .##..
        .....
    """.trimIndent().lines()) == 1)
    check(part1("""
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
    """.trimIndent().lines()) == 1)
    check(part1("""
        #..#
        .##.
        .##.
        #..#
    """.trimIndent().lines()) == 2)
    check(part1("""
        #...#
        .....
        ..#.#
        .....
        #.#.#
    """.trimIndent().lines()) == 2)
    check(part1("""
        #...#..
        .......
        ..#...#
        .......
        #...#..
        .......
        ..#...#
    """.trimIndent().lines()) == 2)
    check(part1("""
        .##..
        .##.#
        .....
        #.##.
        ..##.
    """.trimIndent().lines()) == 2)
    check(part1("""
        #.#.#
        .....
        #.#.#
        .....
        #.#.#
    """.trimIndent().lines()) == 5)
    check(part1("""
        #####
        #####
        #####
        #####
        #####
    """.trimIndent().lines()) == 30)
    check(part2("""
        #...#
        .....
        .....
        .....
        #...#
    """.trimIndent().lines()) == 1)
    check(part2("""
        .#...
        ....#
        .....
        #....
        ...#.
    """.trimIndent().lines()) == 1)
    check(part2("""
        ..#..
        .....
        #...#
        .....
        ..#..
    """.trimIndent().lines()) == 1)
    check(part2("""
        ....#..
        .......
        #......
        .......
        ......#
        .......
        ..#....
    """.trimIndent().lines()) == 1)
    check(part2("""
        #..#..#
        .......
        .......
        #..#..#
        .......
        .......
        #..#..#
    """.trimIndent().lines()) == 6)
    check(part2("""
        ..#....
        ....#..
        .#....#
        ...#...
        #....#.
        ..#....
        ....#..
    """.trimIndent().lines()) == 6)
    check(part2("""
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
    """.trimIndent().lines()) == 5)
    check(part2("""
        #######
        #######
        #######
        #######
        #######
        #######
        #######
    """.trimIndent().lines()) == 196)


    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
