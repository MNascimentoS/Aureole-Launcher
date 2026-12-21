package dev.mnascimentos.aureole.util

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class PercentUtilsTest {

    private val minimum = 16.dp

    @Test
    fun `percent becomes a fraction`() {
        assertEquals(0f, 0.percentToFraction(), 0f)
        assertEquals(0.1f, 10.percentToFraction(), 0.0001f)
        assertEquals(1f, 100.percentToFraction(), 0f)
    }

    @Test
    fun `header offset is the share of the available height`() {
        assertEquals(89f, headerOffsetHeight(890.dp, 10, minimum).value, 0.001f)
        assertEquals(534f, headerOffsetHeight(890.dp, 60, minimum).value, 0.001f)
    }

    @Test
    fun `header offset never goes under the minimum`() {
        assertEquals(minimum, headerOffsetHeight(890.dp, 0, minimum))
        assertEquals(minimum, headerOffsetHeight(100.dp, 10, minimum))
    }

    @Test
    fun `header offset follows a shorter landscape area`() {
        assertEquals(38.7f, headerOffsetHeight(387.dp, 10, minimum).value, 0.001f)
    }
}
