import utils.AoCDay
import utils.Direction
import utils.Direction.DOWN
import utils.Direction.LEFT
import utils.Direction.RIGHT
import utils.Direction.UP
import utils.Vec2D
import utils.chunkedInput
import java.util.PriorityQueue

class Day12 : AoCDay() {

    data class Room(val recursive: List<String>, val mundane: List<String>)

    private val rooms = input.chunkedInput()
        .map { chunk -> chunk.filter(String::isNotEmpty) }
        .filter(List<String>::isNotEmpty)
        .chunked(3)
        .associate { (header, recursive, mundane) -> header.single()[6] to Room(recursive, mundane) }

    private fun door(side: Direction, n: Int) = when (side) {
        UP -> Vec2D(n / 2, 0)
        DOWN -> Vec2D(n / 2, n - 1)
        LEFT -> Vec2D(0, n / 2)
        RIGHT -> Vec2D(n - 1, n / 2)
    }

    private fun combine(grid: List<String>, parts: Map<Char, Array<LongArray>>): Array<LongArray> {
        val n = grid.size
        fun index(cell: Vec2D, side: Direction) = (cell.y * n + cell.x) * 4 + side.ordinal

        return Array(4) { from ->
            val dist = LongArray(n * n * 4) { Long.MAX_VALUE }
            val queue = PriorityQueue<Triple<Long, Vec2D, Direction>>(compareBy { it.first })
            queue += Triple(0L, door(Direction.entries[from], n), Direction.entries[from])
            while (queue.isNotEmpty()) {
                val (d, cell, side) = queue.poll()
                if (d >= dist[index(cell, side)]) continue
                dist[index(cell, side)] = d
                val steps = parts.getValue(grid[cell.y][cell.x])[side.ordinal]
                for (to in Direction.entries) if (steps[to.ordinal] != Long.MAX_VALUE) queue += Triple(
                    d + steps[to.ordinal],
                    cell,
                    to
                )
                val next = cell + side.pointPositiveDown
                if (next.x in 0..<n && next.y in 0..<n) queue += Triple(d + 1, next, side.opposite)
            }
            LongArray(4) { to -> dist[index(door(Direction.entries[to], n), Direction.entries[to])] }
        }
    }

    override fun part1(): Any {
        val cells = mapOf('.' to Array(4) { LongArray(4) }, '#' to Array(4) { LongArray(4) { Long.MAX_VALUE } })
        var doors = rooms.mapValues { (_, room) -> combine(room.mundane, cells) }
        repeat(9) { doors = rooms.mapValues { (_, room) -> combine(room.recursive, doors) } }
        return doors.getValue('T')[LEFT.ordinal][RIGHT.ordinal]
    }

    override fun part2() = "Merry Christmas"

}

fun main() {
    Day12().execute()
}
