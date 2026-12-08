package dev.dc.aoc.y26

import kotlin.test.Test
import kotlin.test.assertEquals

class Day08Test {
    @Test
    fun part1() {
        assertEquals(
            "dceacbed",
            Day08.part1(
                """
                Seed: abcde
                Password start: 60
                Password length: 8
                """.trimIndent()
            )
        )
    }

    @Test
    fun part2() {
        assertEquals(
            "edebcaac",
            Day08.part2(
                """
                Seed: abcde
                Password start: 60
                Password length: 8
                """.trimIndent()
            )
        )
    }
}