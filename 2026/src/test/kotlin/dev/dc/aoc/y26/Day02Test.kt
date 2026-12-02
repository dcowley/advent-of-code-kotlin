package dev.dc.aoc.y26

import kotlin.test.Test
import kotlin.test.assertEquals

class Day02Test {
    @Test
    fun part1() {
        assertEquals(16, Day02.part1("obbvb"))
        assertEquals(11, Day02.part1("roygbv"))
        assertEquals(30, Day02.part1("vbgyor"))
        assertEquals(35, Day02.part1("vvvvvv"))
    }

    @Test
    fun part2() {
        assertEquals(32, Day02.part2("rybryb"))
        assertEquals(33, Day02.part2("vrvbvg"))
        assertEquals(55, Day02.part2("groovyyoyo"))
        assertEquals(103, Day02.part2("roygbvroygbvroygbv"))
    }
}
