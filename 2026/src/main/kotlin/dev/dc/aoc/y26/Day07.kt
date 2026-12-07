package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput
import kotlin.math.abs
import kotlin.math.roundToInt

object Day07 {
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

    // Part 2 AI-assisted with OpenCode (Big Pickle).
    fun part2(input: String): String {
        val rules = mutableListOf<Pair<String, Operation>>()
        Regex("(?<l>\\w+) is at (?<x>\\d+),(?<y>\\d+)").findAll(input).forEach {
            val (l, x, y) = it.destructured
            rules += l to Operation.At(Coordinates(x.toInt(), y.toInt()))
        }
        Regex("(?<l0>\\w+) is (?<x>[+-]\\d+),(?<y>[+-]\\d+) from (?<l1>\\w+)").findAll(input).forEach { matchResult ->
            val (l0, x, y, l1) = matchResult.destructured
            rules += l0 to Operation.DistanceFrom(l1, Coordinates(x.toInt(), y.toInt()))
        }
        Regex("(?<l0>\\w+) is between (?<l1>\\w+) and (?<l2>\\w+)").findAll(input).forEach { matchResult ->
            val (l0, l1, l2) = matchResult.destructured
            rules += l0 to Operation.Midpoint(l1, l2)
        }

        val names = buildSet {
            rules.forEach { (location, op) ->
                add(location)

                when (op) {
                    is Operation.At -> {}
                    is Operation.DistanceFrom -> add(op.location)
                    is Operation.Midpoint -> {
                        add(op.location1)
                        add(op.location2)
                    }
                }
            }
        }

        val idx = names.withIndex().associate { it.value to it.index }
        val m = names.size

        fun solve(axis: (Coordinates) -> Int): FloatArray {
            // one row per rule, m variable columns + 1 rhs column
            val a = Array(rules.size) { FloatArray(m + 1) }

            rules.forEachIndexed { row, (name, op) ->
                when (op) {
                    is Operation.At -> {
                        a[row][idx.getValue(name)] = 1f
                        a[row][m] = axis(op.coordinates).toFloat()
                    }

                    is Operation.DistanceFrom -> {
                        a[row][idx.getValue(name)] = 1f
                        a[row][idx.getValue(op.location)] = -1f
                        a[row][m] = axis(op.vector).toFloat()
                    }

                    is Operation.Midpoint -> {
                        a[row][idx.getValue(name)] = 2f
                        a[row][idx.getValue(op.location1)] = -1f
                        a[row][idx.getValue(op.location2)] = -1f
                        a[row][m] = 0f
                    }
                }
            }
            return gauss(a, m)
        }

        val xs = solve { it.x }
        val ys = solve { it.y }
        val i = idx.getValue("X")
        return "${xs[i].roundToInt()},${ys[i].roundToInt()}"
    }

    private fun gauss(a: Array<FloatArray>, m: Int): FloatArray {
        var row = 0
        for (col in 0 until m) {
            val pivot = (row until a.size)
                .firstOrNull { abs(a[it][col]) != 0f }
                ?: continue

            val tmp = a[row]
            a[row] = a[pivot]
            a[pivot] = tmp

            val div = a[row][col]
            for (j in col..m) {
                a[row][j] /= div
            }

            for (r in a.indices) {
                val factor = a[r][col]
                if (r == row || factor == 0f) continue
                for (j in col..m) a[r][j] -= factor * a[row][j]
            }

            row++
            if (row == a.size) {
                break
            }
        }

        val result = FloatArray(m)
        for (r in a.indices) {
            val col = (0 until m).firstOrNull { abs(a[r][it]) != 0f } ?: continue
            result[col] = a[r][m]
        }

        return result
    }
}

suspend fun main() {
    val input = getInput(2026, 7)
    println(Day07.part1(input))
    println(Day07.part2(input))
}
