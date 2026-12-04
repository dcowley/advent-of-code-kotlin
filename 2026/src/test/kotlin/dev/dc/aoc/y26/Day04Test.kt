package dev.dc.aoc.y26

import kotlin.test.Test
import kotlin.test.assertEquals

class Day04Test {
    @Test
    fun part1() {
        assertEquals(
            16,
            Day04.part1(
                """
                rgbrgbrgbr
                ?rv
                o??v???y
                ??bg?v??
                ??b?????
                ???
                """.trimIndent()
            )
        )
    }

    @Test
    fun part2() {
        assertEquals(
            16,
            Day04.part2(
                """
                rro??
                ?g
                ?g???
                ??r?????
                ??g?
                ??
                yy?v?o
                ???v
                b?g??
                ?y??v?or
                ????r?o
                ??
                ?????
                ?r??v?r
                """.trimIndent()
            )
        )
    }
}
