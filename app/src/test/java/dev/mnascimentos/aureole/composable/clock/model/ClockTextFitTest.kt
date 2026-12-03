package dev.mnascimentos.aureole.composable.clock.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/** A clock line never wraps: it shrinks until its widest text fits the card on one line. */
class ClockTextFitTest {

    @Test
    fun `a line that fits keeps its size`() {
        assertEquals(80f, fittedLineSizeSp(sizeSp = 80f, widestPx = 500f, maxWidthPx = 900f), 0.001f)
    }

    @Test
    fun `a wider line shrinks in proportion, with a little room on the side`() {
        val fitted = fittedLineSizeSp(sizeSp = 80f, widestPx = 1200f, maxWidthPx = 900f)

        assertTrue(fitted < 80f * 900f / 1200f)
        assertEquals(80f * 900f * 0.98f / 1200f, fitted, 0.001f)
    }

    @Test
    fun `nothing measured keeps the size`() {
        assertEquals(68f, fittedLineSizeSp(sizeSp = 68f, widestPx = 0f, maxWidthPx = 900f), 0.001f)
        assertEquals(68f, fittedLineSizeSp(sizeSp = 68f, widestPx = 400f, maxWidthPx = 0f), 0.001f)
    }

    @Test
    fun `the time is sampled at every hour, AM and PM included`() {
        val samples = clockTimeSamples("h:mm a", Locale.US)

        assertEquals(24, samples.size)
        assertTrue(samples.contains("12:58 PM"))
        assertTrue(samples.contains("10:58 AM"))
    }

    @Test
    fun `the date is sampled over every month and weekday`() {
        val samples = clockDateSamples("EEEE, d 'de' MMMM", Locale.forLanguageTag("pt-BR"))

        assertEquals(84, samples.size)
        assertTrue(samples.any { it.startsWith("quinta-feira") })
        assertTrue(samples.any { it.endsWith("setembro") })
    }

    @Test
    fun `a pattern that cannot be read gives no sample, so the size stays`() {
        assertTrue(clockTimeSamples("'unclosed", Locale.US).isEmpty())
    }
}
