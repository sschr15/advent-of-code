package sschr15.aocsolutions.util.test

import org.junit.jupiter.api.assertThrows
import sschr15.aocsolutions.util.clockwise
import sschr15.aocsolutions.util.toGrid
import sschr15.aocsolutions.util.transpose
import kotlin.test.Test
import kotlin.test.assertEquals

class GridTests {
    @Test
    fun `Grid throws on uneven arrays`() {
        assertThrows<IllegalArgumentException> {
            val _ = listOf(
                listOf(1, 2, 3),
                listOf(4, 5),
                listOf(6, 7, 8)
            ).toGrid()
        }
    }

    @Test
    fun `Grid clockwise rotation works`() {
        val start = """
            123
            456
            789
        """.trimIndent().split("\n").toList().toGrid()
        val expected = """
            741
            852
            963
        """.trimIndent().split("\n").toList().toGrid()
        val actual = start.clockwise()
        assertEquals(expected, actual)
    }

    @Test
    fun `Grid transposition works`() {
        val start = """
            123
            456
            789
        """.trimIndent().split("\n").toList().toGrid()
        val expected = """
            147
            258
            369
        """.trimIndent().split("\n").toList().toGrid()
        val actual = start.transpose().toGrid()
        assertEquals(expected, actual)
    }

    @Test
    fun `Grid flipping works`() {
        val start = """
            123
            456
            789
        """.trimIndent().split("\n").toList().toGrid()
        val expected = """
            789
            456
            123
        """.trimIndent().split("\n").toList().toGrid()
        val actual = start.clockwise()
        assertEquals(expected, actual)
    }
}
