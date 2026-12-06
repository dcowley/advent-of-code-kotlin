package dev.dc.aoc.y26

import kotlin.test.Test
import kotlin.test.assertEquals

class Day06Test {
    @Test
    fun part1() {
        assertEquals(
            6,
            Day06.part1(
                """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
                """.trimIndent()
            )
        )
    }

    @Test
    fun part2() {
        val input = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """.trimIndent()

        assertEquals(
            "12,22",
            Day06.part2(
                input,
                mapOf(1 to (11 to 20), 2 to (10 to 22), 3 to (12 to 20)),
                7
            )
        )
    }
}
