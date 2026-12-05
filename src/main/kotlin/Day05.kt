import utils.AoCDay

class Day05 : AoCDay() {

    sealed class MicrowaveButton {

        companion object {
            fun fromInput(input: String): MicrowaveButton {
                return when {
                    input == "oct" -> Octal
                    input == "bksp" -> Backspace
                    "*" in input -> Multiply(input.split("*")[1])
                    "/" in input -> Divide(input.split("/")[1])
                    "->" in input -> {
                        val parts = input.split("->")
                        ReplaceDigit(parts[0], parts[1])
                    }

                    else -> Digit(input)
                }
            }
        }

        abstract fun execute(currentNumber: String): String

        class Digit(val digit: String) : MicrowaveButton() {
            override fun execute(currentNumber: String): String {
                if (currentNumber == "0") return digit
                if (currentNumber.length == 4) return currentNumber
                return currentNumber + digit
            }
        }

        class Multiply(val times: String) : MicrowaveButton() {
            override fun execute(currentNumber: String): String {
                val current = currentNumber.toLong()
                val multiplier = times.toLong()
                val output = current * multiplier
                if (output > 9999) return currentNumber
                return output.toString()
            }
        }

        class Divide(val times: String) : MicrowaveButton() {
            override fun execute(currentNumber: String): String {
                val current = currentNumber.toLong()
                val divisor = times.toLong()
                return (current / divisor).toString()
            }
        }

        class ReplaceDigit(val originalDigit: String, val newDigit: String) : MicrowaveButton() {
            override fun execute(currentNumber: String): String {
                return currentNumber.replace(originalDigit, newDigit)
            }
        }

        data object Octal : MicrowaveButton() {
            override fun execute(currentNumber: String): String {
                val decimal = currentNumber.toLong()
                val octal = decimal.toString(8)
                if (octal.length > 4) return currentNumber
                return octal
            }
        }

        data object Backspace : MicrowaveButton() {
            override fun execute(currentNumber: String): String {
                if (currentNumber.length <= 1) return "0"
                return currentNumber.dropLast(1)
            }
        }
    }

    val buttons = input[0].split(" ").map { MicrowaveButton.fromInput(it.drop(1).dropLast(1)) }

    fun reachableNumbers(maxPresses: Int): Set<Long> {
        val visited = mutableSetOf("0")
        var states = setOf("0")
        var presses = 0
        while (states.isNotEmpty() && presses < maxPresses) {
            states = states
                .flatMap { display -> buttons.map { it.execute(display) } }
                .filterTo(mutableSetOf()) { visited.add(it) }
            presses++
        }
        return visited.mapTo(mutableSetOf()) { it.toLong() }
    }

    override fun part1() = reachableNumbers(3).sum()

    override fun part2() = reachableNumbers(Int.MAX_VALUE).sum()
}

fun main() {
    Day05().execute()
}
