import utils.AoCDay

class Day04 : AoCDay() {

    fun minInstructions(code: String): Int {
        // find the smallest possible window size...
        return (1..code.length).first { windowSize ->
            // ... such that for each index in the window ...
            (0 until windowSize).all { index ->
                // ... the characters at that index in each window are either the same or '?'.
                code.indices.asSequence()
                    .filter { it % windowSize == index }
                    .map { code[it] }
                    .filter { it != '?' }
                    .distinct()
                    .count() <= 1
            }
        }
    }

    override fun part1() = input.sumOf { minInstructions(it) }

    override fun part2() = minInstructions(input.joinToString(""))

}

fun main() {
    repeat(1000) { Day04().execute() }
}
