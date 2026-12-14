package dev.mnascimentos.aureole.composable.colorpage.model

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPageFillsTest {

    @Test
    fun `the glass strip shows more than one color and follows the color of the card`() {
        val strip = glassStripOf(Color.Green)

        assertEquals(strip.size, strip.distinct().size)
        assertTrue(strip.size > 1)
        assertNotEquals(strip, glassStripOf(Color.Blue))
    }
}
