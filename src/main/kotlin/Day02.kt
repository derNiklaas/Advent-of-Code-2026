import utils.AoCDay

class Day02 : AoCDay() {

    val instructions =
        buildList {
            add(0)
            input[0].split("").filter(String::isNotEmpty).forEach { add(parseWaypoint(it)) }
        }

    fun parseWaypoint(value: String): Int {
        return when (value) {
            "r" -> 0
            "o" -> 1
            "y" -> 2
            "g" -> 3
            "b" -> 4
            "v" -> 5
            else -> throw IllegalArgumentException("Invalid waypoint: '$value'")
        }
    }

    fun distance(start: Int, end: Int): Int {
        var distance = end - start
        if (distance <= 0) distance += 6
        return distance
    }

    override fun part1() = instructions.windowed(2).sumOf { (start, end) -> distance(start, end) }

    override fun part2(): Any {
        var current = instructions.first()
        val choices = instructions.drop(1).toMutableList()
        var distance = 0L
        while (choices.isNotEmpty()) {
            val next = choices.maxBy { distance(current, it) }
            distance += distance(current, next)
            current = next
            choices.removeAt(choices.indexOfFirst { it == next })
        }
        return distance
    }


}

fun main() {
    Day02().execute()
}