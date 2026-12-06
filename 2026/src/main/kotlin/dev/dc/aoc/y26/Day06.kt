package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput
import dev.dc.aoc.shared.x
import dev.dc.aoc.shared.y
import kotlin.math.sqrt

object Day06 {
    private enum class Orientation(private val transform: (Int, Int) -> Pair<Int, Int>) {
        IDENTITY({ x, y -> x to y }),
        REFLECT_X_AXIS({ x, y -> x to -y }),
        REFLECT_Y_AXIS({ x, y -> -x to y }),
        ROTATE_180({ x, y -> -x to -y }),
        REFLECT_DIAGONAL({ x, y -> y to x }),
        ROTATE_CLOCKWISE({ x, y -> y to -x }),
        ROTATE_ANTICLOCKWISE({ x, y -> -y to x }),
        REFLECT_ANTIDIAGONAL({ x, y -> -y to -x });

        fun apply(point: Pair<Int, Int>) = transform(point.x, point.y)
    }

    private data class AffineTransform(
        val orientation: Orientation,
        val scale: Int,
        val translation: Pair<Int, Int>,
    ) {
        fun apply(point: Pair<Int, Int>): Pair<Int, Int> {
            val (x, y) = orientation.apply(point)
            return (translation.x + scale * x) to (translation.y + scale * y)
        }
    }

    fun part1(input: String): Int {
        val grid = solve(input)
        val n = grid.size

        return grid[n / 2][n / 2]
    }

    private fun solve(input: String): Array<IntArray> {
        val links = HashMap<Int, HashSet<Int>>()
        input.lines().forEach { line ->
            val (id, lights) = line.split("-")

            lights.split(",").forEach {
                links.getOrPut(id.toInt(), ::hashSetOf).add(it.toInt())
                links.getOrPut(it.toInt(), ::hashSetOf).add(id.toInt())
            }
        }

        fun commonNeighbour(id1: Int, id2: Int, parent: Int) = buildSet {
            addAll(links.getValue(id1) intersect links.getValue(id2))
            remove(parent)
        }.single()

        fun remainingNeighbour(id: Int, vararg neighbours: Int) = buildSet {
            addAll(links.getValue(id))
            neighbours.forEach {
                remove(it)
            }
        }.single()

        val n = sqrt(links.size.toFloat()).toInt()
        val corner = links.entries.first { it.value.size == 2 }.key

        val grid = Array(n) { IntArray(n) }
        grid[0][0] = corner
        grid[0][1] = links.getValue(corner).first()
        grid[1][0] = links.getValue(corner).last()
        grid[1][1] = commonNeighbour(grid[1][0], grid[0][1], corner)

        for (x in 1 until n - 1) {
            grid[0][x + 1] = remainingNeighbour(grid[0][x], grid[0][x - 1], grid[1][x])
            grid[1][x + 1] = commonNeighbour(grid[0][x + 1], grid[1][x], grid[0][x])
        }

        for (y in 1 until n - 1) {
            grid[y + 1][0] = remainingNeighbour(grid[y][0], grid[y - 1][0], grid[y][1])

            for (x in 1 until n) {
                grid[y + 1][x] = commonNeighbour(grid[y + 1][x - 1], grid[y][x], grid[y][x - 1])
            }
        }

        return grid
    }

    fun part2(input: String, anchors: Map<Int, Pair<Int, Int>>, target: Int): String {
        val grid = solve(input)
        val requestedIds = setOf(1, 2, 3, target)
        val positions = mutableMapOf<Int, Pair<Int, Int>>()

        grid.forEachIndexed { y, row ->
            row.forEachIndexed { x, id ->
                if (id in requestedIds) {
                    positions[id] = x to y
                }
            }
        }

        val g1 = positions.getValue(1)
        val g2 = positions.getValue(2)
        val g3 = positions.getValue(3)
        val gn = positions.getValue(target)

        val w1 = anchors.getValue(1)
        val w2 = anchors.getValue(2)
        val w3 = anchors.getValue(3)

        val dg = g2 - g1
        val dw = w2 - w1
        val (dwx, dwy) = dw

        for (orientation in Orientation.entries) {
            val r = orientation.apply(dg)

            val scale = r.let { (rx, ry) ->
                when {
                    rx != 0 && dwx % rx == 0 -> dwx / rx
                    ry != 0 && dwy % ry == 0 -> dwy / ry
                    else -> continue
                }
            }

            if (scale != 0 && dw == scale * r) {
                val translation = w1 - scale * orientation.apply(g1)

                val transform = AffineTransform(orientation, scale, translation)
                if (transform.apply(g3) == w3) {
                    return transform.apply(gn).let { (x, y) ->
                        "$x,$y"
                    }
                }
            }
        }

        error("No solution!")
    }
}

private operator fun Pair<Int, Int>.minus(subtrahend: Pair<Int, Int>) = first - subtrahend.first to second - subtrahend.second
private operator fun Int.times(pair: Pair<Int, Int>) = this * pair.first to this * pair.second

suspend fun main() {
    val input = getInput(2026, 6)
    println(Day06.part1(input))
    println(
        Day06.part2(
            input = input,
            anchors = mapOf(
                1 to (47 to 30),
                2 to (29 to 59),
                3 to (56 to 35)
            ), target = 2026
        )
    )
}
