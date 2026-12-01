import utils.AoCDay

class Day01 : AoCDay() {

    val counts = input.groupingBy { it.toInt() }.eachCount()
    val byFreq = counts.entries.sortedBy { it.value }

    override fun part1() = byFreq.takeLast(3).fold(1L) { acc, entry -> acc * entry.key }
    override fun part2() = byFreq.take(3).fold(1L) { acc, entry -> acc * entry.key }
}

fun main() {
    Day01().execute()
}