import utils.AoCDay

class Day11 : AoCDay() {

    data class Segment(val start: Long, val end: Long, val count: Long)

    data class Operation(val operation: String, val value: Long, val trueRange: LongRange, val falseRange: LongRange?) {

        companion object {
            const val BIG_NUMBER = 1_000_000_000_000_000_000L

            fun fromInput(line: String): Operation {
                val parts = line.split(" ")
                val operation = parts[3]
                val value = if (parts[2] == "acc") parts[4].toLong() else parts[2].toLong()
                if (parts.size == 5) {
                    return Operation(operation, value, -BIG_NUMBER..BIG_NUMBER, null)
                }
                val conditionOp = parts[7]
                val condition = parts[8].toLong()
                return if (conditionOp == ">") {
                    Operation(operation, value, (condition + 1)..BIG_NUMBER, (-BIG_NUMBER)..condition)
                } else {
                    Operation(operation, value, (-BIG_NUMBER)..<condition, condition..BIG_NUMBER)
                }
            }
        }

        fun condition(acc: Long) = acc in trueRange

        fun apply(acc: Long): Long {
            if (!condition(acc)) return acc

            return when (operation) {
                "+" -> acc + value
                "-" -> value - acc
                else -> error("Invalid operation $operation")
            }
        }

        fun transform(segment: Segment) = when (operation) {
            "+" -> Segment(segment.start + value, segment.end + value, segment.count)
            "-" -> Segment(value - segment.end, value - segment.start, segment.count)
            else -> error("Invalid operation $operation")
        }
    }

    private fun List<Segment>.clip(range: LongRange) = mapNotNull {
        val from = maxOf(it.start, range.first)
        val to = minOf(it.end, range.last)
        if (from <= to) Segment(from, to, it.count) else null
    }

    private fun merge(a: List<Segment>, b: List<Segment>): List<Segment> {
        val all = a + b
        val points = all.flatMap { listOf(it.start, it.end + 1) }.toSortedSet().toList()
        val results = mutableListOf<Segment>()
        for ((start, next) in points.zipWithNext()) {
            val count = all.filter { start in it.start..it.end }.sumOf { it.count }
            if (count == 0L) continue
            val last = results.lastOrNull()
            if (last != null && last.count == count && last.end == start - 1) {
                results[results.lastIndex] = last.copy(end = next - 1)
            } else {
                results += Segment(start, next - 1, count)
            }
        }
        return results
    }

    val operations = input.map(Operation::fromInput)

    override fun part1(): Any {
        var current = 2026L
        operations.forEach {
            current = it.apply(current)
        }
        return current
    }

    override fun part2(): Any {
        var candidates = listOf(Segment(-Operation.BIG_NUMBER, Operation.BIG_NUMBER, 1))
        operations.forEach {
            val skipped = it.falseRange?.let { candidates.clip(it) } ?: emptyList()
            val applied = candidates.clip(it.trueRange).map(it::transform)
            candidates = merge(skipped, applied)
        }
        return candidates.filter { 2026 in it.start..it.end }.sumOf { it.count }
    }

}

fun main() {
    Day11().execute()
}
