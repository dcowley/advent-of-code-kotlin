package dev.dc.aoc.y26

import kotlin.test.Test
import kotlin.test.assertEquals

class Day01Test {
    private val testData = """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
    """.trimIndent()

    @Test
    fun part1() {
        assertEquals(186276, Day01.part1(testData))
    }

    @Test
    fun part2() {
        assertEquals(193050, Day01.part2(testData))
    }
}
