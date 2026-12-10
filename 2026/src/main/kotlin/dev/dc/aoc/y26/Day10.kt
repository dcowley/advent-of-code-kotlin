package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput
import dev.dc.aoc.shared.Direction
import dev.dc.aoc.shared.Point
import dev.dc.aoc.shared.move
import dev.dc.aoc.shared.toGrid
import java.util.PriorityQueue

object Day10 {
    private data class Region(
        val shelters: Set<Point>,
        val neighbours: Map<Point, List<Point>>,
        val distancesToShelters: List<Map<Point, Int>>,
        val startingPositions: List<Point>
    )

    private data class SearchState(val positions: List<Point>, val instructions: Int)
    private data class SearchEntry(val state: SearchState, val estimatedTotal: Int)

    private val pointOrder = compareBy<Point> { it.second }.thenBy { it.first }
    private const val UNREACHABLE = Int.MAX_VALUE / 4
    private const val MAX_ASSIGNMENT_ROBOTS = 20

    private fun solve(input: String): Int {
        val region = buildRegion(input)
        val start = SearchState(region.startingPositions, instructions = 0)
        val startEstimate = estimateRemainingCost(start.positions, region.distancesToShelters)

        val queue = PriorityQueue(
            compareBy<SearchEntry> { it.estimatedTotal }
                .thenByDescending { it.state.instructions }
        )
        val bestInstructions = mutableMapOf(start.positions to 0)
        if (startEstimate != UNREACHABLE) {
            queue.add(SearchEntry(start, start.instructions + startEstimate))
        }

        while (queue.isNotEmpty()) {
            val current = queue.remove().state
            if (bestInstructions[current.positions] != current.instructions) continue
            if (current.positions.all { it in region.shelters }) return current.instructions

            current.positions.forEachIndexed { robotIndex, position ->
                region.neighbours.getValue(position).forEach { nextPosition ->
                    if (nextPosition in current.positions) return@forEach

                    val nextPositions = current.positions.toMutableList().apply {
                        this[robotIndex] = nextPosition
                    }.sortedWith(pointOrder)
                    val nextInstructions = current.instructions + 1
                    if (nextInstructions >= (bestInstructions[nextPositions] ?: Int.MAX_VALUE)) {
                        return@forEach
                    }

                    val remainingCost = estimateRemainingCost(nextPositions, region.distancesToShelters)
                    if (remainingCost == UNREACHABLE) return@forEach

                    bestInstructions[nextPositions] = nextInstructions
                    val nextState = SearchState(nextPositions, nextInstructions)
                    queue.add(SearchEntry(nextState, nextInstructions + remainingCost))
                }
            }
        }

        error("Robots got lost in a time vortex")
    }

    private fun buildRegion(input: String): Region {
        val tiles = input.toGrid()
        val shelters = tiles.filterValues { it == 'S' }.keys.toSet()
        val walkable = tiles.filterValues { it == '.' || it == '@' || it == 'S' }.keys
        val neighbours = walkable.associateWith { position ->
            Direction.entries.mapNotNull { direction ->
                position.move(direction).takeIf { it in walkable }
            }
        }

        return Region(
            shelters = shelters,
            neighbours = neighbours,
            distancesToShelters = shelters.map { distancesFrom(it, neighbours) },
            startingPositions = tiles.filterValues { it == '@' }.keys.sortedWith(pointOrder)
        )
    }

    private fun distancesFrom(start: Point, neighbours: Map<Point, List<Point>>): Map<Point, Int> {
        val distances = mutableMapOf(start to 0)
        val queue = ArrayDeque<Point>()
        queue.addLast(start)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            neighbours.getValue(current).forEach { neighbour ->
                if (neighbour !in distances) {
                    distances[neighbour] = distances.getValue(current) + 1
                    queue.addLast(neighbour)
                }
            }
        }

        return distances
    }

    private fun estimateRemainingCost(
        robots: List<Point>,
        distancesToShelters: List<Map<Point, Int>>
    ): Int {
        if (robots.size > distancesToShelters.size) return UNREACHABLE

        if (robots.size > MAX_ASSIGNMENT_ROBOTS) {
            var estimate = 0
            for (robot in robots) {
                val distance = distancesToShelters.minOfOrNull { it[robot] ?: UNREACHABLE } ?: UNREACHABLE
                if (distance == UNREACHABLE || estimate >= UNREACHABLE - distance) return UNREACHABLE
                estimate += distance
            }
            return estimate
        }

        var assignmentCosts = IntArray(1 shl robots.size) { UNREACHABLE }
        assignmentCosts[0] = 0

        distancesToShelters.forEach { distances ->
            val nextCosts = assignmentCosts.copyOf()
            assignmentCosts.forEachIndexed { assignedRobots, cost ->
                if (cost != UNREACHABLE) {
                    robots.forEachIndexed { robotIndex, robot ->
                        val robotBit = 1 shl robotIndex
                        if (assignedRobots and robotBit == 0) {
                            val distance = distances[robot] ?: UNREACHABLE
                            if (distance != UNREACHABLE && cost < UNREACHABLE - distance) {
                                val nextMask = assignedRobots or robotBit
                                nextCosts[nextMask] = minOf(nextCosts[nextMask], cost + distance)
                            }
                        }
                    }
                }
            }
            assignmentCosts = nextCosts
        }

        return assignmentCosts.last()
    }

    fun part1(input: String): Long {
        return input.split("\n\n").fold(1L) { acc, area ->
            acc * solve(area)
        }
    }

    fun part2(input: String): Int = TODO("Not implemented")
}

suspend fun main() {
    val input = getInput(2026, 10)
    println(Day10.part1(input))
    println(Day10.part2(input))
}
