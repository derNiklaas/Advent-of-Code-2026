package utils

import kotlin.time.measureTimedValue

abstract class AoCDay {
    private val name: String = javaClass.simpleName

    val input: List<String> by lazy { readFile(name) }

    open fun part1(): Any = TODO()
    open fun part2(): Any = TODO()

    fun execute() {
        println("Running Day ${name.removePrefix("Day")}")
        check(input.isNotEmpty()) { "Input file for $name is empty" }
        runPart(1, ::part1)
        runPart(2, ::part2)
    }

    private fun runPart(number: Int, part: () -> Any) {
        try {
            val (result, duration) = measureTimedValue(part)
            println("Part $number: $result ($duration)")
        } catch (_: NotImplementedError) {
            println("Part $number: not implemented")
        }
    }
}
