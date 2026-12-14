package dev.mnascimentos.aureole.feature.home.components.overlays.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomizePreviewModelsTest {

    @Test
    fun `the sample month starts on its weekday and fills whole weeks`() {
        val weeks = calendarWeeks(firstWeekday = 4, days = 31, columns = 7)

        assertEquals(listOf(null, null, null, null, 1, 2, 3), weeks.first())
        assertTrue(weeks.all { it.size == 7 })
        assertEquals((1..31).toList(), weeks.flatten().filterNotNull())
    }

    @Test
    fun `a month that ends on the last column has no empty week after it`() {
        val weeks = calendarWeeks(firstWeekday = 0, days = 28, columns = 7)

        assertEquals(4, weeks.size)
    }

    @Test
    fun `every item has its own action sheet sentence`() {
        val sentences = CustomizeAddItem.entries.map { it.sheetTextRes }
        assertEquals(sentences.size, sentences.toSet().size)
    }
}
