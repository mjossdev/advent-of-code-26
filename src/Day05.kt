private sealed interface Button {
    fun press(display: Int): Int
}

private class AppendButton(val value: Int) : Button {
    override fun press(display: Int): Int = display * 10 + value
}

private class MultiplyButton(val value: Int) : Button {
    override fun press(display: Int): Int = display * value
}

private class DivideButton(val value: Int) : Button {
    override fun press(display: Int): Int = display / value
}

private class ReplaceButton(val oldDigit: Char, val newDigit: Char) : Button {
    init {
        require(oldDigit.isDigit() && newDigit.isDigit())
    }

    override fun press(display: Int): Int = display.toString().replace(oldDigit, newDigit).toInt()
}

private object OctButton : Button {
    override fun press(display: Int): Int = display.toString(8).toInt()
}

private object BackspaceButton : Button {
    override fun press(display: Int): Int = display / 10
}

fun main() {
    val appendRegex = Regex("""^\[(\d+)]$""")
    val multiplyRegex = Regex("""^\[\*(\d+)]$""")
    val divideRegex = Regex("""^\[/(\d+)]$""")
    val replaceRegex = Regex("""^\[(\d)->(\d)]$""")

    fun String.toButton(): Button {
        when (this) {
            "[oct]" -> return OctButton
            "[bksp]" -> return BackspaceButton
        }
        appendRegex.matchEntire(this)?.let {
            return AppendButton(it.groupValues[1].toInt())
        }
        multiplyRegex.matchEntire(this)?.let {
            return MultiplyButton(it.groupValues[1].toInt())
        }
        divideRegex.matchEntire(this)?.let {
            return DivideButton(it.groupValues[1].toInt())
        }
        replaceRegex.matchEntire(this)?.let {
            val [oldDigit, newDigit] = it.destructured
            return ReplaceButton(oldDigit.single(), newDigit.single())
        }
        error("no button found")
    }

    fun part1(input: String): Int {
        val buttons = input.split(' ').map(String::toButton)
        val numbers = mutableSetOf(0)
        repeat(3) {
            numbers.addAll(numbers.flatMap { display ->
                buttons.map {
                    it.press(display)
                }
            })
        }
        return numbers.sum()
    }

    fun part2(input: String): Int {
        val buttons = input.split(' ').map(String::toButton)
        val numbers = mutableSetOf(0)
        while (
            numbers.addAll(numbers.flatMap { display ->
                buttons.mapNotNull { button ->
                    button.press(display).takeIf { it < 10000 }
                }
            })
        ) {
        }
        return numbers.sum()
    }

    val testInput = readInputAsString("Day05_test")
    check(part1(testInput) == 4268)
    check(part2(testInput) == 35332647)


    val input = readInputAsString("Day05")
    part1(input).println()
    part2(input).println()
}
