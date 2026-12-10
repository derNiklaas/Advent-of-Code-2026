import de.derniklaas.utils.Pathfinding
import utils.AoCDay
import utils.Vec2D
import utils.chunkedInput
import utils.toPointMap

class Day10 : AoCDay() {

    val labyrinths = input.chunkedInput().map { it.toPointMap() }

    fun bfs(labyrinth: Map<Vec2D, Char>, start: Vec2D): Int {
        val distance = mutableMapOf(start to 0)
        val queue = ArrayDeque<Vec2D>()
        queue += start
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in current.getNeighbours(true)) {
                if (labyrinth[next] == '.' && next !in distance) {
                    distance[next] = distance[current]!! + 1
                    queue += next
                } else if (labyrinth[next] == 'S') {
                    return distance[current]!! + 1
                }
            }
        }
        return -1
    }

    class Maze(labyrinth: Map<Vec2D, Char>) {
        val cells = labyrinth.filterValues { it != '#' }.keys.toList()
        val size = cells.size
        val index = cells.withIndex().associate { (i, cell) -> cell to i }
        val move = Vec2D.CARDINAL_DIRECTIONS.map { dir -> IntArray(size) { index[cells[it] + dir] ?: it } }
        val inShelter = BooleanArray(size) { labyrinth[cells[it]] == 'S' }
    }

    fun pairDistances(maze: Maze): IntArray {
        val n = maze.size
        val back =
            maze.move.map { m -> List(n) { mutableListOf<Int>() }.also { b -> m.forEachIndexed { from, to -> b[to] += from } } }
        val distance = IntArray(n * n) { -1 }
        val queue = ArrayDeque<Int>()
        for (x in 0 until n) for (y in 0 until n) {
            if (maze.inShelter[x] && maze.inShelter[y]) {
                distance[x * n + y] = 0
                queue += x * n + y
            }
        }
        while (queue.isNotEmpty()) {
            val state = queue.removeFirst()
            for (d in Vec2D.CARDINAL_DIRECTIONS.indices) for (px in back[d][state / n]) for (py in back[d][state % n]) {
                val previous = px * n + py
                if (distance[previous] == -1) {
                    distance[previous] = distance[state] + 1
                    queue += previous
                }
            }
        }
        return distance
    }

    fun broadcast(labyrinth: Map<Vec2D, Char>): Int {
        val maze = Maze(labyrinth)
        val pairDistance = pairDistances(maze)

        fun lowerBound(robots: List<Int>): Int? {
            var bound = 0
            for (i in robots.indices) for (j in i until robots.size) {
                val d = pairDistance[robots[i] * maze.size + robots[j]]
                if (d < 0) return null
                bound = maxOf(bound, d)
            }
            return bound
        }

        return Pathfinding.search(
            start = labyrinth.filterValues { it == '@' }.keys.map { maze.index.getValue(it) },
            neighbours = { robots ->
                maze.move.map { m -> robots.map { m[it] } }.filter { lowerBound(it) != null }.map { it to 1 }
            },
            goalFunction = { robots -> robots.all { maze.inShelter[it] } },
            heuristic = { robots -> lowerBound(robots)!! },
        )!!.cost
    }

    override fun part1() = labyrinths.fold(1L) { acc, lab ->
        acc * lab.filter { it.value == '@' }.keys.sumOf { bfs(lab, it).toLong() }
    }

    override fun part2() = labyrinths.fold(1L) { acc, lab ->
        acc * broadcast(lab)
    }
}

fun main() {
    Day10().execute()
}
