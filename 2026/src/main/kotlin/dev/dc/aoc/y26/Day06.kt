package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput
import kotlin.math.sqrt

object Day06 {
    fun part1(input: String): Int {
        val (n, grid) = solve(input)

        return grid[n / 2][n / 2]
    }

    private fun solve(input: String): Pair<Int, Array<IntArray>> {
        val links = HashMap<Int, HashSet<Int>>()

        input.lines().forEach { line ->
            val (id, lights) = line.split("-")

            lights.split(",").forEach {
                links.getOrPut(id.toInt(), ::hashSetOf).add(it.toInt())
                links.getOrPut(it.toInt(), ::hashSetOf).add(id.toInt())
            }
        }

        val n = sqrt(links.keys.size.toFloat()).toInt()

        val corner = links.keys.first { links.getValue(it).size == 2 }

        val grid = Array(n) { IntArray(n) }
        grid[0][0] = corner
        grid[0][1] = links[corner]!!.first()
        grid[1][0] = links[corner]!!.last()
        grid[1][1] = (links[grid[1][0]]!! intersect links[grid[0][1]]!! - corner).first()

        for (x in 1 until n - 1) {
            grid[x + 1][0] = (links[grid[x][0]]!! - grid[x - 1][0] - grid[x][1]).first()
            grid[x + 1][1] = (links[grid[x + 1][0]]!! intersect links[grid[x][1]]!! - grid[x][0]).first()
        }

        for (y in 1 until n - 1) {
            grid[0][y + 1] = (links[grid[0][y]]!! - grid[0][y - 1] - grid[1][y]).first()

            for (x in 1 until n) {
                grid[x][y + 1] = (links[grid[x - 1][y + 1]]!! intersect links[grid[x][y]]!! - grid[x - 1][y]).first()
            }
        }
        return Pair(n, grid)
    }

    fun part2(input: String, anchors: Map<Int, Pair<Int, Int>>, target: Int): String {
        val (_, grid) = solve(input)

        val lookup = buildMap {
            grid.forEachIndexed { y, row ->
                row.forEachIndexed { x, id ->
                    this[id] = x to y
                }
            }
        }

        val (gx1, gy1) = lookup[1]!!
        val (gx2, gy2) = lookup[2]!!
        val (gx3, gy3) = lookup[3]!!

        val (wx1, wy1) = anchors[1]!!
        val (wx2, wy2) = anchors[2]!!
        val (wx3, wy3) = anchors[3]!!

        val dgx = gx2 - gx1
        val dgy = gy2 - gy1
        val dwx = wx2 - wx1
        val dwy = wy2 - wy1

        val transforms = listOf<(Int, Int) -> Pair<Int, Int>>(
            { x, y -> x to y },
            { x, y -> x to -y},
            { x, y -> -x to y},
            { x, y -> -x to -y },
            { x, y -> y to x},
            { x, y -> y to -x},
            { x, y -> -y to x },
            { x, y -> -y to -x},
        )

        for (r in transforms) {
            val (rx, ry) = r(dgx, dgy)
            val s = when {
                rx != 0 && dwx % rx == 0 -> dwx / rx
                ry != 0 && dwy % ry == 0 -> dwy / ry
                else -> continue
            }

            if (rx * s != dwx || ry * s != dwy) continue

            val (rgx1, rgy1) = r(gx1, gy1)
            val tx = wx1 - s * rgx1
            val ty = wy1 - s * rgy1

            val (rgx3, rgy3) = r(gx3, gy3)
            val wx3Mapped = tx + s * rgx3
            val wy3Mapped = ty + s * rgy3
            if (wx3Mapped != wx3 || wy3Mapped != wy3) continue

            return lookup.getValue(target)
                .let { (gxt, gyt) -> r(gxt, gyt) }
                .let { (rxt, ryt) -> (tx + s * rxt to ty + s * ryt) }
                .let { (wxt, wyt) -> "$wxt,$wyt" }
        }

        error("No solution!")
    }
}

suspend fun main() {
    val input = getInput(2026, 6)
    println(Day06.part1(input))
    println(
        Day06.part2(
            input,
            mapOf(1 to (47 to 30), 2 to (29 to 59), 3 to (56 to 35)),
            2026
        )
    )
}
