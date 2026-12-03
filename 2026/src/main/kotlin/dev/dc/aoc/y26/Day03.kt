package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput

object Day03 {
    private fun trees(input: String): Set<Pair<Int, Int>> = input.lines()
        .flatMapIndexed { r, line ->
            line.mapIndexedNotNull { c, char ->
                if (char == '#') c to r else null
            }
        }
        .toSet()

    fun part1(input: String): Int {
        val trees = trees(input)

        val squares = mutableSetOf<Set<Pair<Int, Int>>>()
        trees.forEachIndexed { i, a ->
            trees.drop(i + 1).forEach { b ->
                val (col1, row1) = a
                val (col2, row2) = b

                if (col1 == col2 || row1 == row2) {
                    val dx = col2 - col1
                    val dy = row2 - row1

                    val c = (col1 + dy) to (row1 - dx)
                    val d = (col2 + dy) to (row2 - dx)
                    if (c in trees && d in trees) {
                        squares += setOf(a, b, c, d)
                    }
                }
            }
        }

        return squares.size
    }

    fun part2(input: String): Int {
        val trees = trees(input)

        val squares = mutableSetOf<Set<Pair<Int, Int>>>()
        trees.forEachIndexed { i, a ->
            trees.drop(i + 1).forEach { b ->
                val (col1, row1) = a
                val (col2, row2) = b

                val dx = col2 - col1
                val dy = row2 - row1

                val c = (col1 + dy) to (row1 - dx)
                val d = (col2 + dy) to (row2 - dx)
                if (c in trees && d in trees) {
                    squares += setOf(a, b, c, d)
                }
            }
        }

        return squares.size
    }
}

suspend fun main() {
    val input = getInput(2026, 3)
    println(Day03.part1(input))
    println(Day03.part2(input))
}
