import utils.AoCDay
import utils.Vec2D
import utils.toPointMap

class Day03 : AoCDay() {

    val trees = input.toPointMap().filter { it.value == '#' }.keys.toSet()

    fun countSquares(isPartB: Boolean): Int {
        var count = 0
        for (a in trees) {
            for (b in trees) {
                if (a == b) continue
                val offset = b - a
                if (!isPartB && offset.x != 0 && offset.y != 0) continue
                val r = Vec2D(-offset.y, offset.x)
                if (a + r in trees && b + r in trees) count++
            }
        }
        return count / 4
    }

    override fun part1(): Any = countSquares(false)

    override fun part2(): Any = countSquares(true)

}

fun main() {
    Day03().execute()
}