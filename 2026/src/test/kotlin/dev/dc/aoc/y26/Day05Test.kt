package dev.dc.aoc.y26

import kotlin.test.Test
import kotlin.test.assertEquals

class Day05Test {
    @Test
    fun part1() {
        assertEquals(4268, Day05.part1("[9] [*9] [/2] [1->9] [oct] [bksp]"))
    }

    @Test
    fun part2() {
        assertEquals(35332647, Day05.part2("[9] [*9] [/2] [1->9] [oct] [bksp]"))
    }
}
