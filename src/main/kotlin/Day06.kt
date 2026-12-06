import utils.AoCDay
import utils.Vec2D
import utils.splitAndMapToInt

class Day06 : AoCDay() {

    val adj = buildMap {
        input.forEach {
            val (node, rest) = it.split("-")
            val a = node.toInt()
            for (b in rest.splitAndMapToInt(",")) {
                getOrPut(a) { mutableListOf() } += b
                getOrPut(b) { mutableListOf() } += a
            }
        }
    }

    override fun part1(): Any {
        var remaining = adj.keys.toSet()
        while (remaining.size > 1) {
            val inner = remaining.filter {
                adj[it]!!.count() { it in remaining } == 4
            }.toSet()
            if (inner.isEmpty()) break
            remaining = inner
        }
        return remaining.single()
    }

    override fun part2(): Any {
        // Find the two corners of the grid
        val corners = adj.keys.filter { adj[it]!!.size == 2 }
        val a = corners.first()
        val distancesA = bfs(a)
        val side = corners.filter { it != a }.minOf { distancesA[it]!! }
        val b = corners.first { it != a && distancesA[it]!! == side }
        val distancesB = bfs(b)

        // Create a local coordinate system based on the distances from two corners
        val local = adj.keys.associateWith {
            val x = (distancesA[it]!! - distancesB[it]!! + side) / 2
            Vec2D(x, distancesA[it]!! - x)
        }

        val transforms: List<(Vec2D) -> Vec2D> = listOf(
            { Vec2D(it.x, it.y) }, { Vec2D(-it.y, it.x) }, { Vec2D(-it.x, -it.y) }, { Vec2D(it.y, -it.x) },
            { Vec2D(-it.x, it.y) }, { Vec2D(it.y, it.x) }, { Vec2D(it.x, -it.y) }, { Vec2D(-it.y, -it.x) },
        )

        val lamps = mapOf(
            1 to Vec2D(47, 30),
            2 to Vec2D(29, 59),
            3 to Vec2D(56, 35)
        )

        // Find the correct transformation and offset that maps the local coordinates to the actual lamp positions
        val (firstID, firstPos) = lamps.entries.first()
        for (transform in transforms) {
            val offset = firstPos - transform(local[firstID]!!)
            if (lamps.all { (id, pos) -> transform(local[id]!!) + offset == pos }) {
                val location = transform(local[2026]!!) + offset
                return "${location.x},${location.y}"
            }
        }
        error("No solution found")
    }

    fun bfs(start: Int): Map<Int, Int> {
        val distance = mutableMapOf(start to 0)
        val queue = ArrayDeque(listOf(start))
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (neighbor in adj[current]!!) {
                if (neighbor in distance) continue
                distance[neighbor] = distance[current]!! + 1
                queue += neighbor
            }
        }
        return distance
    }

}

fun main() {
    Day06().execute()
}
