package dev.dc.aoc.y26

import kotlin.test.Test
import kotlin.test.assertEquals

class Day09Test {
    @Test
    fun part1() {
        assertEquals(
            290521,
            Day09.part1(
                """
                ...#..
                ......
                F...F.
                L..7..
                ......
                ...#..
                """.trimIndent()
            )
        )
        assertEquals(
            50104,
            Day09.part1(
                """
                F-7
                |#|
                L-J
                """.trimIndent()
            )
        )
        assertEquals(
            1853455,
            Day09.part1(
                """
                ..........
                .|.F..|...
                ..|....-..
                ...L.F-..J
                L...#...-.
                .....-...|
                ..7#L..|..
                |.........
                ..||..-.-.
                ..........
                """.trimIndent()
            )
        )
    }
}