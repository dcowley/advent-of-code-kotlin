package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput
import dev.dc.aoc.shared.x
import dev.dc.aoc.shared.y
import kotlin.math.sqrt

object Day06 {
    private val transforms = listOf<(Int, Int) -> Pair<Int, Int>>(
        { x, y -> x to y },
        { x, y -> x to -y },
        { x, y -> -x to y },
        { x, y -> -x to -y },
        { x, y -> y to x },
        { x, y -> y to -x },
        { x, y -> -y to x },
        { x, y -> -y to -x },
    )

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

        val g1 = lookup[1]!!
        val g2 = lookup[2]!!
        val g3 = lookup[3]!!
        val gn = lookup[target]!!

        val w1 = anchors[1]!!
        val w2 = anchors[2]!!
        val w3 = anchors[3]!!

        val dgx = g2.x - g1.x
        val dgy = g2.y - g1.y
        val dwx = w2.x - w1.x
        val dwy = w2.y - w1.y

        for (r in transforms) {
            val (rx, ry) = r(dgx, dgy)
            val s = when {
                rx != 0 && dwx % rx == 0 -> dwx / rx
                ry != 0 && dwy % ry == 0 -> dwy / ry
                else -> continue
            }

            if (dwx == s * rx && dwy == s * ry) {
                val t = translation(g1, w1, s, r)
                if (transform(g3, t, s, r) == w3) {
                    return transform(gn, t, s, r).let {
                        (x, y) -> "$x,$y"
                    }
                }
            }
        }

        error("No solution!")
    }

    private fun translation(
        g: Pair<Int, Int>,
        w: Pair<Int, Int>,
        s: Int,
        r: (Int, Int) -> Pair<Int, Int>
    ): Pair<Int, Int> {
        val (gx, gy) = g
        val (wx, wy) = w
        val (rx, ry) = r(gx, gy)

        return (wx - s * rx) to (wy - s * ry)
    }

    private fun transform(
        g: Pair<Int, Int>,
        t: Pair<Int, Int>,
        s: Int,
        r: (Int, Int) -> Pair<Int, Int>
    ): Pair<Int, Int> {
        val (gx, gy) = g
        val (tx, ty) = t
        val (rx, ry) = r(gx, gy)

        return (tx + s * rx) to (ty + s * ry)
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
