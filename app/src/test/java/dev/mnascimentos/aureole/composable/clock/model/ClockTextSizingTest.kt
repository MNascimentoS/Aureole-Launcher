package dev.mnascimentos.aureole.composable.clock.model

import dev.mnascimentos.aureole.core.data.model.ClockLayout
import dev.mnascimentos.aureole.core.data.model.ClockTextSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Text size of the clock over the size the card gives it (clock-round-10-2 RF-07, RF-10, D-09 A, D-10 B). */
class ClockTextSizingTest {

    private val full = ClockLayout.MSG_TIME_DATE.lines
    private val wide = 300f
    private val heights = listOf(48f, 64f, 90f, 120f, 160f, 240f, Float.POSITIVE_INFINITY)
    private val widths = listOf(110f, 200f, wide)
    private val scales = listOf(1f, 1.3f)

    private fun forEachRoom(check: (layout: ClockLayout, w: Float, h: Float, scale: Float, twelve: Boolean) -> Unit) {
        ClockLayout.entries.forEach { layout ->
            widths.forEach { w ->
                heights.forEach { h ->
                    scales.forEach { scale -> listOf(false, true).forEach { check(layout, w, h, scale, it) } }
                }
            }
        }
    }

    @Test
    fun `Medium is the size of today in every room`() {
        forEachRoom { layout, w, h, scale, twelve ->
            val today = resolveClockSizing(layout.lines, w, h, scale, twelve)
            val medium = resolveClockSizing(layout.lines, w, h, scale, twelve, ClockTextSize.MEDIUM)
            assertEquals("${layout.name} $w $h $scale $twelve", today, medium)
        }
    }

    @Test
    fun `Small is 80 percent of Medium, never under the floor, with the same lines`() {
        forEachRoom { layout, w, h, scale, twelve ->
            val medium = resolveClockSizing(layout.lines, w, h, scale, twelve)
            val small = resolveClockSizing(layout.lines, w, h, scale, twelve, ClockTextSize.SMALL)
            val tag = "${layout.name} $w $h $scale $twelve"
            assertEquals(tag, (medium.textSizePx * 0.8f).coerceAtLeast(CLOCK_MIN_TIME_SP), small.textSizePx, 0.01f)
            assertEquals(tag, medium.showGreeting, small.showGreeting)
        }
    }

    @Test
    fun `Large is never smaller than Medium and never leaves the room`() {
        forEachRoom { layout, w, h, scale, twelve ->
            val medium = resolveClockSizing(layout.lines, w, h, scale, twelve)
            val large = resolveClockSizing(layout.lines, w, h, scale, twelve, ClockTextSize.LARGE)
            val tag = "${layout.name} $w $h $scale $twelve"
            assertTrue(tag, large.textSizePx >= medium.textSizePx)
            assertTrue(tag, large.textSizePx <= CLOCK_LARGE_TARGET_TIME_SP)
            assertEquals(tag, medium.showGreeting, large.showGreeting)
            val isAtFloor = medium.textSizePx <= CLOCK_MIN_TIME_SP + 0.01f
            assertTrue(tag, isAtFloor || large.blockHeightDp <= h + 1f)
        }
    }

    @Test
    fun `in a roomy card, Large grows to 120 percent of the ceiling and the date and message follow`() {
        val medium = resolveClockSizing(full, wide, 400f)
        val large = resolveClockSizing(full, wide, 400f, textSize = ClockTextSize.LARGE)

        assertEquals(CLOCK_LARGE_TARGET_TIME_SP, large.textSizePx, 0.01f)
        assertEquals(medium.metrics.dateSp * 1.2f, large.metrics.dateSp, 0.01f)
        assertEquals(medium.metrics.greetingSp * 1.2f, large.metrics.greetingSp, 0.01f)
        assertFalse(clockLargeLacksRoom(full, wide, 400f))
    }

    @Test
    fun `in a tight card, Large stays at Medium and asks for room`() {
        val tight = clockCardHeightDp(full, CLOCK_MAX_TIME_SP)
        val medium = resolveClockSizing(full, wide, tight)
        val large = resolveClockSizing(full, wide, tight, textSize = ClockTextSize.LARGE)

        assertEquals(medium.textSizePx, large.textSizePx, 0.5f)
        assertTrue(clockLargeLacksRoom(full, wide, tight))
    }

    @Test
    fun `with a free height, only the width counts for the room of Large`() {
        assertFalse(clockLargeLacksRoom(full, wide, Float.POSITIVE_INFINITY))
        assertTrue(clockLargeLacksRoom(full, 150f, Float.POSITIVE_INFINITY))
        assertTrue(clockLargeLacksRoom(full, 260f, Float.POSITIVE_INFINITY, isTwelveHour = true))
    }
}
