import utils.AoCDay
import utils.Direction
import utils.Direction.*
import utils.Vec2D

class Day09 : AoCDay() {

    enum class Trace(val symbol: Char, val cost: Int, vararg val connections: Direction) {
        VERTICAL('|', 2, UP, DOWN),
        HORIZONTAL('-', 3, LEFT, RIGHT),
        DOWN_RIGHT('F', 5, DOWN, RIGHT),
        DOWN_LEFT('7', 7, DOWN, LEFT),
        UP_RIGHT('L', 11, UP, RIGHT),
        UP_LEFT('J', 13, UP, LEFT);

        val bit = 1 shl ordinal
    }

    private val height = input.size
    private val width = input.first().length
    private val all = (1 shl Trace.entries.size) - 1
    private val directions = Direction.entries

    private val connectsMask = IntArray(directions.size) { d ->
        Trace.entries.filter { directions[d] in it.connections }.sumOf { it.bit }
    }

    private fun index(x: Int, y: Int) = y * width + x
    private val isTrace = BooleanArray(width * height) { input[it / width][it % width] != '#' }
    private val traceCount = isTrace.count { it }

    private val neighbour = Array(width * height) { i ->
        IntArray(directions.size) { d ->
            val p = Vec2D(i % width, i / width) + directions[d].pointPositiveDown
            val inside = p.y in 0 until height && p.x in 0 until width
            if (inside && isTrace[index(p.x, p.y)]) index(p.x, p.y) else -1
        }
    }

    // The initial bitmask for each cell based on the input
    private val initial = IntArray(width * height) { i ->
        when (val c = input[i / width][i % width]) {
            '#' -> 0
            '.' -> all
            else -> Trace.entries.first { it.symbol == c }.bit
        }
    }

    private fun connects(mask: Int, d: Int) = mask and connectsMask[d] != 0
    private fun avoids(mask: Int, d: Int) = mask and connectsMask[d].inv() and all != 0

    // Drop shapes that disagree with neighbours about the edge between them, repeating until nothing changes.
    // Returns false on a contradiction
    private fun propagate(masks: IntArray): Boolean {
        val queue = ArrayDeque<Int>()
        val queued = BooleanArray(masks.size)
        for (i in masks.indices) if (isTrace[i]) {
            queue += i; queued[i] = true
        }

        while (queue.isNotEmpty()) {
            val i = queue.removeFirst()
            queued[i] = false
            val mask = masks[i]
            var reduced = mask
            for (d in directions.indices) {
                val n = neighbour[i][d]
                val other = if (n < 0) 0 else masks[n]
                val opposite = directions[d].opposite.ordinal
                if (!connects(other, opposite)) reduced = reduced and connectsMask[d].inv()
                if (n >= 0 && !avoids(other, opposite)) reduced = reduced and connectsMask[d]
            }
            if (reduced == 0) return false
            if (reduced == mask) continue
            masks[i] = reduced
            for (n in neighbour[i]) if (n >= 0 && !queued[n]) {
                queued[n] = true; queue += n
            }
        }
        return true
    }

    // This is a bit of a hack, but it works for the small boards in the puzzle.
    // It would be better to use a proper graph library to check for connectivity and cycles,
    // but that would be overkill for this problem.
    // The idea is to do a DFS from one trace and see if we can reach all other traces.
    // Then we do a union-find to check if the forced connections form a single cycle.
    private fun canFormSingleCircuit(masks: IntArray): Boolean {
        val start = isTrace.indexOfFirst { it }
        val seen = BooleanArray(masks.size)
        val stack = ArrayDeque(listOf(start))
        seen[start] = true
        var reached = 0
        while (stack.isNotEmpty()) {
            val i = stack.removeLast()
            reached++
            for (d in directions.indices) {
                val n = neighbour[i][d]
                if (n >= 0 && !seen[n] && connects(masks[i], d)) {
                    seen[n] = true; stack += n
                }
            }
        }
        if (reached != traceCount) return false

        val parent = IntArray(masks.size) { it }
        val size = IntArray(masks.size) { 1 }
        fun find(i: Int): Int {
            var r = i
            while (parent[r] != r) r = parent[r]
            var c = i
            while (parent[c] != r) {
                val next = parent[c]; parent[c] = r; c = next
            }
            return r
        }
        for (i in masks.indices) {
            if (!isTrace[i]) continue
            for (d in listOf(RIGHT.ordinal, DOWN.ordinal)) {
                val n = neighbour[i][d]
                if (n < 0 || avoids(masks[i], d)) continue
                val a = find(i)
                val b = find(n)
                if (a == b) return size[a] == traceCount
                parent[a] = b
                size[b] += size[a]
            }
        }
        return true
    }

    // Recursively try all possible traces for the first open cell, and propagate the constraints.
    // Stop when we find the first solution, or when we find more than one solution.
    private fun solve(masks: IntArray, found: MutableList<IntArray>, limit: Int) {
        if (found.size >= limit || !propagate(masks) || !canFormSingleCircuit(masks)) return
        val open = masks.indices
            .filter { isTrace[it] && masks[it].countOneBits() > 1 }
            .minByOrNull { masks[it].countOneBits() }
        if (open == null) {
            found += masks
            return
        }
        for (trace in Trace.entries) {
            if (masks[open] and trace.bit == 0) continue
            solve(masks.copyOf().also { it[open] = trace.bit }, found, limit)
        }
    }

    private fun printTime(masks: IntArray): Long = masks.indices.sumOf { i ->
        val trace = Trace.entries.singleOrNull { it.bit == masks[i] } ?: return@sumOf 0L
        trace.cost.toLong() * (1 + i / width + 1000L * (i % width))
    }

    override fun part1(): Long {
        val masks = initial.copyOf()
        check(propagate(masks)) { "Board has no valid layout" }
        return printTime(masks)
    }

    override fun part2(): Long {
        val solutions = mutableListOf<IntArray>()
        solve(initial.copyOf(), solutions, limit = 2)
        check(solutions.size == 1) { "Expected exactly one circuit, found ${solutions.size}" }
        return printTime(solutions.single())
    }
}

fun main() {
    Day09().execute()
}
