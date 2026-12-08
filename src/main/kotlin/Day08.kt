import utils.AoCDay
import kotlin.math.sqrt

class Day08 : AoCDay() {

    val seed = input.first().removePrefix("Seed: ")
    val startIndex = input[1].removePrefix("Password start: ").toInt()
    val length = input[2].removePrefix("Password length: ").toInt()

    fun password(offset: Long): String {
        val start = startIndex - 1 + offset
        return (start until start + length).map(::charAt).joinToString("")
    }

    private fun charAt(position: Long): Char {
        var pos = position
        while (pos >= seed.length) {
            val appendedIndex = pos - seed.length
            val step = ((sqrt(8.0 * appendedIndex + 1) - 1) / 2).toLong() + 1
            val offsetInBlock = appendedIndex - blockStart(step)
            pos = 2 * step - 2 - offsetInBlock
        }
        return seed[pos.toInt()]
    }

    private fun blockStart(step: Long) = step * (step - 1) / 2

    override fun part1() = password(0)

    override fun part2(): Any = password(100_000_000_000_000L)

}

fun main() {
    repeat(100) {
        Day08().execute()
    }
}
