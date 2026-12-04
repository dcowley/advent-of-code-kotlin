package dev.dc.aoc.y26

import dev.dc.aoc.data.getInput

object Day04 {
    fun part1(input: String): Int {
        val barcodes = input.lineSequence()

        return barcodes.sumOf(::minInstructionCount)
    }

    private fun minInstructionCount(barcode: String): Int = (1..barcode.length).first { step ->
        barcode.indices.all { index ->
            val chars = barcode.slice(index until barcode.length step step).toSet()

            when (chars.size) {
                1 -> true
                2 -> chars.contains('?')
                else -> false
            }
        }
    }

    fun part2(input: String): Int {
        val barcode = input.replace("\n", "")

        return minInstructionCount(barcode)
    }
}

suspend fun main() {
    val input = getInput(2026, 4)
    println(Day04.part1(input))
    println(Day04.part2(input))
}
