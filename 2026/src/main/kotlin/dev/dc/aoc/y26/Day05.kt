package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput

object Day05 {
    @Suppress("LocalVariableName")
    private val matchers: Map<Regex, (MatchResult.Destructured, String) -> String> = mapOf(
        Regex("\\[(?<A>\\d)]") to { (A), input ->
            input + A
        },
        Regex("\\[\\*(?<A>\\d)]") to { (A), input ->
            "${input.toInt() * A.toInt()}"
        },
        Regex("\\[/(?<A>\\d)]") to { (A), input ->
            "${input.toInt().floorDiv(A.toInt())}"
        },
        Regex("\\[(?<A>\\d)->(?<B>\\d)]") to { (A, B), input ->
            input.replace(A, B)
        },
        Regex("\\[oct]") to { _, input ->
            input.toInt().toString(8)
        },
        Regex("\\[bksp]") to { _, input ->
            input.dropLast(1).takeUnless { it.isEmpty() } ?: "0"
        },
    )

    fun part1(input: String): Int {
        val buttons = input.split(" ")
        val numbers = mutableSetOf<Int>()

        fun dfs(value: String, depth: Int) {
            numbers += value.toInt()

            if (depth == 3) return

            buttons.forEach {
                dfs(update(value, it), depth + 1)
            }
        }

        dfs("0", 0)

        return numbers.sum()
    }

    private fun update(number: String, button: String): String {
        matchers.forEach { (regex, block) ->
            regex.matchEntire(button)?.let { matchResult ->
                return block(matchResult.destructured, number)
            }
        }

        error("No matcher found for $button")
    }

    fun part2(input: String): Int {
        val buttons = input.split(" ")
        val numbers = mutableSetOf<Int>()

        fun dfs(value: String, depth: Int) {
            val number = value.toInt()

            if ("$number".length > 4 || !numbers.add(number)) return

            buttons.forEach {
                dfs(update(value, it), depth + 1)
            }
        }

        dfs("0", 0)

        return numbers.sum()
    }
}

suspend fun main() {
    val input = getInput(2026, 5)
    println(Day05.part1(input))
    println(Day05.part2(input))
}
