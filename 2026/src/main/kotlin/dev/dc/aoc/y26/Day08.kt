package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput

object Day08 {
    fun part1(input: String): String {
        val lines = input.split("\n")
        val seed = lines[0].substringAfter("Seed: ")
        val from = lines[1].substringAfter("Password start: ").toInt()
        val size = lines[2].substringAfter("Password length: ").toInt()

        val password = buildString {
            append(seed)

            var i = 0
            var step = 1
            while (length < (from + size)) {
                append(this.substring(i, i + step).reversed())
                i += 1
                step += 1
            }
        }

        return password.substring(from - 1, from + size - 1)
    }

    fun part2(input: String): String {
        val lines = input.lines()
        val seed = lines[0].substringAfter("Seed: ")
        val from = lines[1].substringAfter("Password start: ").toLong() + 100000000000000L
        val size = lines[2].substringAfter("Password length: ").toInt()

        return buildString(size) {
            for (offset in 0 until size) {
                append(charAt(seed, (from - 1) + offset))
            }
        }
    }

    private fun charAt(seed: String, index: Long): Char {
        fun expandedLength(seed: String, n: Long) = seed.length + n * (n + 1) / 2

        var currentIndex = index
        while (currentIndex >= seed.length) {
            var high = 1L
            while (expandedLength(seed, high) <= currentIndex) {
                high *= 2
            }

            var low = 1L
            while (low < high) {
                val middle = (high + low) / 2
                if (expandedLength(seed, middle) > currentIndex) {
                    high = middle
                } else {
                    low = middle + 1
                }
            }

            val previousLength = expandedLength(seed, low - 1)
            currentIndex = 2 * low - 2 - (currentIndex - previousLength)
        }

        return seed[currentIndex.toInt()]
    }
}

suspend fun main() {
    val input = getInput(2026, 8)
    println(Day08.part1(input))
    println(Day08.part2(input))
}
