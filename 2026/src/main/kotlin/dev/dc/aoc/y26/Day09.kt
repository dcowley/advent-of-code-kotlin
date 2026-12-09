package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput

enum class Port(val dy: Int, val dx: Int) {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    fun opposite() = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }
}

data class Trace(val cost: Long, val ports: Set<Port>)

object Day09 {
    private val traces = mapOf(
        '|' to Trace(cost = 2, ports = setOf(Port.UP, Port.DOWN)),
        '-' to Trace(cost = 3, ports = setOf(Port.LEFT, Port.RIGHT)),
        'F' to Trace(cost = 5, ports = setOf(Port.DOWN, Port.RIGHT)),
        '7' to Trace(cost = 7, ports = setOf(Port.DOWN, Port.LEFT)),
        'L' to Trace(cost = 11, ports = setOf(Port.UP, Port.RIGHT)),
        'J' to Trace(cost = 13, ports = setOf(Port.UP, Port.LEFT)),
    )

    fun part1(input: String): Long {
        val mainboard = input.lines()
            .map(String::toCharArray)
            .toTypedArray()

        do {
            var changed = false
            mainboard.forEachIndexed { y, tiles ->
                tiles.forEachIndexed { x, tile ->
                    if (tile == '.') {
                        val mustConnect = mutableSetOf<Port>()
                        val cannotConnect = mutableSetOf<Port>()

                        Port.entries.forEach { port ->
                            val neighbour = mainboard
                                .getOrNull(y + port.dy)
                                ?.getOrNull(x + port.dx)

                            when (neighbour) {
                                '.' -> {}
                                null, '#' -> cannotConnect += port
                                else -> {
                                    traces[neighbour]?.let {
                                        if (port.opposite() in it.ports) {
                                            mustConnect += port
                                        } else {
                                            cannotConnect += port
                                        }
                                    }
                                }
                            }
                        }

                        traces.entries
                            .singleOrNull { (_, candidate) -> mustConnect.all { it in candidate.ports } && cannotConnect.none { it in candidate.ports } }
                            ?.let { mainboard[y][x] = it.key }

                        changed = changed || mainboard[y][x] != tile
                    }
                }
            }
        } while (changed)

        return mainboard.withIndex().sumOf { (y, tiles) ->
            tiles.withIndex().sumOf { (x, tile) ->
                (traces[tile]?.cost ?: 0) * (1000 * x + y + 1)
            }
        }
    }

    fun part2(input: String): Int = TODO("Not implemented")
}

suspend fun main() {
    val input = getInput(2026, 9)
    println(Day09.part1(input))
    println(Day09.part2(input))
}