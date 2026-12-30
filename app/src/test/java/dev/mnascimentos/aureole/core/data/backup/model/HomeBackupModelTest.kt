package dev.mnascimentos.aureole.core.data.backup.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset

class HomeBackupModelTest {

    @Test
    fun `when naming an export, should use the date of the copy`() {
        assertEquals("aureole-backup-2026-12-29.aureole", exportFileName(DEC_29_2026_NOON, ZoneOffset.UTC))
    }

    @Test
    fun `when a widget is gone from the phone, should leave it out of its stack`() {
        val values = mapOf<String, Any>(
            "widget_ids_stack_a" to "1,2,3",
            "widget_row_height" to 160f,
            "label" to "1,2"
        )

        val kept = withBoundWidgetsOnly(values, { it.startsWith("widget_ids_stack_") }, { it != 2 })

        assertEquals(mapOf("widget_ids_stack_a" to "1,3", "widget_row_height" to 160f, "label" to "1,2"), kept)
    }

    @Test
    fun `when no widget of a stack is left, should keep the stack empty`() {
        assertEquals("", boundWidgetIds("4,5", isBound = { false }))
    }

    private companion object {
        const val DEC_29_2026_NOON = 1_798_545_600_000L
    }
}
