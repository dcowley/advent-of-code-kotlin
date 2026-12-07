package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput
import kotlin.math.abs
import kotlin.math.roundToInt

private data class Point(val x: Int, val y: Int) {
    operator fun plus(other: Point) = Point(x + other.x, y + other.y)
    operator fun div(other: Int) = Point(x / other, y / other)

    operator fun plus(other: Offset) = Point(x + other.dx, y + other.dy)
}

private data class Offset(val dx: Int, val dy: Int)

private sealed interface LocationRule
private data class At(val point: Point) : LocationRule
private data class OffsetFrom(val location: String, val offset: Offset) : LocationRule
private data class MidpointOf(val location1: String, val location2: String) : LocationRule

private data class LocationRuleDefinition(
    val location: String,
    val rule: LocationRule
)

object Day07 {
    private fun parse(input: String) = buildList {
        Regex("(?<l>\\w+) is at (?<x>\\d+),(?<y>\\d+)").findAll(input).forEach {
            it.destructured.let { (l, x, y) ->
                add(LocationRuleDefinition(l, At(Point(x.toInt(), y.toInt()))))
            }
        }
        Regex("(?<l0>\\w+) is (?<x>[+-]\\d+),(?<y>[+-]\\d+) from (?<l1>\\w+)").findAll(input).forEach {
            it.destructured.let { (l0, x, y, l1) ->
                add(LocationRuleDefinition(l0, OffsetFrom(l1, Offset(x.toInt(), y.toInt()))))
            }
        }
        Regex("(?<l0>\\w+) is between (?<l1>\\w+) and (?<l2>\\w+)").findAll(input).forEach {
            it.destructured.let { (l0, l1, l2) ->
                add(LocationRuleDefinition(l0, MidpointOf(l1, l2)))
            }
        }
    }

    fun part1(input: String): String {
        val rules = parse(input).associate { it.location to it.rule }
        val memo = mutableMapOf<String, Point>()

        fun resolve(location: String): Point = memo.getOrPut(location) {
            when (val rule = rules.getValue(location)) {
                is At -> rule.point
                is OffsetFrom -> resolve(rule.location) + rule.offset
                is MidpointOf -> (resolve(rule.location1) + resolve(rule.location2)) / 2
            }
        }

        return resolve("SHOVEL").let { "${it.x},${it.y}" }
    }

    // Part 2 AI-assisted with OpenCode (Big Pickle).
    fun part2(input: String): String {
        val rules = parse(input)
        val names = buildSet {
            rules.forEach { (location, rule) ->
                add(location)

                when (rule) {
                    is At -> {}
                    is OffsetFrom -> add(rule.location)
                    is MidpointOf -> {
                        add(rule.location1)
                        add(rule.location2)
                    }
                }
            }
        }

        val idx = names.withIndex().associate { it.value to it.index }
        val m = names.size

        fun solve(axis: (Int, Int) -> Int): FloatArray {
            // one row per rule, m variable columns + 1 rhs column
            val a = Array(rules.size) { FloatArray(m + 1) }

            rules.forEachIndexed { row, (name, rule) ->
                when (rule) {
                    is At -> {
                        a[row][idx.getValue(name)] = 1f
                        a[row][m] = axis(rule.point.x, rule.point.y).toFloat()
                    }

                    is OffsetFrom -> {
                        a[row][idx.getValue(name)] = 1f
                        a[row][idx.getValue(rule.location)] = -1f
                        a[row][m] = axis(rule.offset.dx, rule.offset.dy).toFloat()
                    }

                    is MidpointOf -> {
                        a[row][idx.getValue(name)] = 2f
                        a[row][idx.getValue(rule.location1)] = -1f
                        a[row][idx.getValue(rule.location2)] = -1f
                        a[row][m] = 0f
                    }
                }
            }
            return gauss(a, m)
        }

        val xs = solve { x, _ -> x }
        val ys = solve { _, y -> y }
        val i = idx.getValue("X")
        return "${xs[i].roundToInt()},${ys[i].roundToInt()}"
    }

    private fun gauss(a: Array<FloatArray>, m: Int): FloatArray {
        var row = 0
        for (col in 0 until m) {
            val pivot = (row until a.size).firstOrNull { abs(a[it][col]) != 0f } ?: continue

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
