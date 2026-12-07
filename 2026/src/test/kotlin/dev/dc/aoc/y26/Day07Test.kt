package dev.dc.aoc.y26

import kotlin.test.Test
import kotlin.test.assertEquals

class Day07Test {
    @Test
    fun part1() {
        assertEquals(
            "10185,13797",
            Day07.part1(
                """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                SHOVEL is between F and C
                F is at 9960,13817
                D is between E and B
                """.trimIndent()
            )
        )
    }
}
