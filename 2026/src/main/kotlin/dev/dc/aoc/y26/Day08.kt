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
}

suspend fun main() {
    val input = getInput(2026, 8)
    println(Day08.part1(input))
    println(Day08.part2(input))
}