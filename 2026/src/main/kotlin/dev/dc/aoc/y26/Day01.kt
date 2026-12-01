package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput

object Day01 {
    private fun parse(input: String) = input
        .lines()
        .map(String::toInt)

    private fun counts(ids: List<Int>) = ids.asIterable()
        .groupingBy { it }
        .eachCount()

    fun part1(input: String) = parse(input).let { ids ->
        counts(ids).entries
            .sortedByDescending { it.value }
            .take(3)
            .fold(1) { acc, entry -> acc * entry.key }
    }

    fun part2(input: String) = parse(input).let { ids ->
        counts(ids).entries
            .sortedBy { it.value }
            .take(3)
            .fold(1) { acc, entry -> acc * entry.key }
    }
}

suspend fun main() {
    val input = getInput(2026, 1)
    println(Day01.part1(input))
    println(Day01.part2(input))
}
