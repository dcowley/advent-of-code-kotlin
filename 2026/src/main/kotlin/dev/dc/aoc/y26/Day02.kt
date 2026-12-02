package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput

object Day02 {
    private const val WAYPOINTS = "roygbv"

    fun part1(input: String): Int {
        var position = 0
        var distance = 0

        input.forEach { instruction ->
            val target = WAYPOINTS.indexOf(instruction)
            distance += calculateDistance(position, target)
            position = target
        }

        return distance
    }

    private fun calculateDistance(from: Int, to: Int): Int {
        return if (from == to) {
            WAYPOINTS.length
        } else {
            (to - from + WAYPOINTS.length) % WAYPOINTS.length
        }
    }

    fun part2(input: String): Int {
        val program = input.toCharArray()
            .sortedBy(::sortSelector)
            .joinToString("")

        return part1(program)
    }

    private fun sortSelector(waypoint: Char) = (WAYPOINTS.length - WAYPOINTS.indexOf(waypoint)) % WAYPOINTS.length
}

suspend fun main() {
    val input = getInput(2026, 2).trim()
    println(Day02.part1(input))
    println(Day02.part2(input))
}
