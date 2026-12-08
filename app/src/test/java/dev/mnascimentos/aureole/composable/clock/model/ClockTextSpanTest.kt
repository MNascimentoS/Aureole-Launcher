package dev.mnascimentos.aureole.composable.clock.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Where the text of a card-less clock sits, so its preview grows that part (clock-round-13 RF-12). */
class ClockTextSpanTest {

    @Test
    fun `centered text sits in the middle of the card`() {
        assertEquals(
            ClockTextSpan(startDp = 24f + 176f, widthDp = 100f),
            clockTextSpan(500f, 24f, 100f, "CENTER", false)
        )
    }

    @Test
    fun `start and end follow the layout direction`() {
        assertEquals(24f, clockTextSpan(500f, 24f, 100f, "START", isRtl = false).startDp, 0f)
        assertEquals(376f, clockTextSpan(500f, 24f, 100f, "END", isRtl = false).startDp, 0f)
        assertEquals(376f, clockTextSpan(500f, 24f, 100f, "START", isRtl = true).startDp, 0f)
        assertEquals(24f, clockTextSpan(500f, 24f, 100f, "RIGHT", isRtl = true).startDp, 0f)
    }

    @Test
    fun `text wider than the room takes the whole room`() {
        assertEquals(ClockTextSpan(startDp = 24f, widthDp = 452f), clockTextSpan(500f, 24f, 900f, "CENTER", false))
    }
}
