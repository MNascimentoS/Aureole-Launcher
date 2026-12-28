package dev.mnascimentos.aureole.core.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class FolderWidgetIdsTest {

    @Test
    fun `widget ids round trip in order`() {
        assertEquals(listOf(12, 3, 40), parseWidgetIds(encodeWidgetIds(listOf(12, 3, 40))))
    }

    @Test
    fun `a folder without widgets saves an empty text and reads an empty list`() {
        assertEquals("", encodeWidgetIds(emptyList()))
        assertEquals(emptyList<Int>(), parseWidgetIds(""))
        assertEquals(emptyList<Int>(), parseWidgetIds(null))
    }

    @Test
    fun `blanks, junk and repeats are skipped`() {
        assertEquals(listOf(5, 9), parseWidgetIds(" 5,,x, 9 ,5"))
    }
}
