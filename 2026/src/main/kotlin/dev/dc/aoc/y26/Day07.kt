package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput

object Day07 {
    private val parsers = mapOf<Regex, (MatchResult) -> Unit>(

    )

    data class Coordinates(val x: Int, val y: Int)

    sealed interface Operation {
        data class At(val coordinates: Coordinates) : Operation
        data class DistanceFrom(val location: String, val vector: Coordinates) : Operation
        data class Midpoint(val location1: String, val location2: String) : Operation
    }

    fun part1(input: String): String {
        val directions = mutableMapOf<String, Operation>()
        // TODO: build map, find all matches instead of matching per line
        for (line in input.lines()) {
            Regex("(?<l>\\w+) is at (?<x>\\d+),(?<y>\\d+)").find(line)?.let { result ->
                val (l, x, y) = result.destructured
                directions[l] = Operation.At(Coordinates(x.toInt(), y.toInt()))
                continue
            }

            Regex("(?<l0>\\w+) is (?<x>[+-]\\d+),(?<y>[+-]\\d+) from (?<l1>\\w+)").find(line)?.let { matchResult ->
                val (l0, x, y, l1) = matchResult.destructured
                directions[l0] = Operation.DistanceFrom(l1, Coordinates(x.toInt(), y.toInt()))
                continue
            }

            Regex("(?<l0>\\w+) is between (?<l1>\\w+) and (?<l2>\\w+)").find(line)?.let { matchResult ->
                val (l0, l1, l2) = matchResult.destructured
                directions[l0] = Operation.Midpoint(l1, l2)
                continue
            }
        }

        val memo = mutableMapOf<String, Coordinates>()

        fun search(location: String): Coordinates = memo.getOrPut(location) {
            when (val op = directions.getValue(location)) {
                is Operation.At -> {
                    op.coordinates
                }

                is Operation.DistanceFrom -> {
                    val a = search(op.location)

                    Coordinates(a.x + op.vector.x, a.y + op.vector.y)
                }

                is Operation.Midpoint -> {
                    val a = search(op.location1)
                    val b = search(op.location2)

                    Coordinates((a.x + b.x) / 2, (a.y + b.y) / 2) // TODO: operator overload
                }
            }
        }

        return search("SHOVEL").let { "${it.x},${it.y}" }
    }

    fun part2(input: String): String = TODO("Not implemented")
}

suspend fun main() {
    val input = getInput(2026, 7)
    println(Day07.part1(input))
    println(Day07.part2(input))
}
