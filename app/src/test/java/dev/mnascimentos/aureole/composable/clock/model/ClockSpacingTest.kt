package dev.mnascimentos.aureole.composable.clock.model

import dev.mnascimentos.aureole.core.data.model.ClockLayout
import dev.mnascimentos.aureole.core.data.model.ClockLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockSpacingTest {

    /** The gap the eye sees between two lines of the launcher font: the space plus the room each keeps. */
    private fun visibleGap(upper: ClockLine, lower: ClockLine, metrics: ClockMetrics): Float {
        val bottomRoom = metrics.textSp(upper) * (if (upper == ClockLine.TIME) TIME_BOTTOM_ROOM else BOTTOM_ROOM)
        val topRoom = metrics.textSp(lower) * TOP_ROOM
        return clockLineGapDp(upper, lower, metrics) + bottomRoom + topRoom
    }

    @Test
    fun `the message, the time and the date sit at the same visible distance in every layout (D-16)`() {
        listOf(20f, 40f, 68f).forEach { time ->
            val metrics = clockMetrics(time)
            ClockLayout.entries.forEach { layout ->
                layout.lines.zipWithNext { upper, lower ->
                    assertEquals(
                        "t=$time ${layout.name}",
                        metrics.visibleGapDp,
                        visibleGap(upper, lower, metrics),
                        0.01f
                    )
                }
            }
        }
    }

    @Test
    fun `a clock with the three lines keeps the height it had with the uneven gaps`() {
        // The space used to be some 2 dp smaller above the time and 2 dp larger below it: together, nothing.
        val metrics = clockMetrics(68f)
        val gaps = clockLineGapDp(ClockLine.MESSAGE, ClockLine.TIME, metrics) +
            clockLineGapDp(ClockLine.TIME, ClockLine.DATE, metrics)

        assertEquals(0f, gaps, 0.5f)
    }

    @Test
    fun `the space between two lines shrinks with a larger font scale, the visible gap staying`() {
        val metrics = clockMetrics(40f)

        assertTrue(
            clockLineGapDp(ClockLine.MESSAGE, ClockLine.TIME, metrics, fontScale = 1.3f) <
                clockLineGapDp(ClockLine.MESSAGE, ClockLine.TIME, metrics)
        )
    }

    @Test
    fun `a line gap is what is missing for the visible gap, negative when the font already leaves more`() {
        val tight = ClockLineRoom(top = 1f, bottom = 2f)
        val loose = ClockLineRoom(top = 8f, bottom = 9f)

        assertEquals(10f - 2f - 8f, clockLineGap(visibleGap = 10f, upper = tight, lower = loose), 0f)
        assertEquals(10f - 9f - 8f, clockLineGap(visibleGap = 10f, upper = loose, lower = loose), 0f)
    }

    @Test
    fun `the room of a line is what the trim leaves above its capitals and below their foot`() {
        // A line 100 px tall, capitals from 30 px to 80 px, trimmed 15% on top and 10% at the bottom.
        val room = clockLineRoom(height = 100f, inkTop = 30f, inkBottom = 80f, trimTop = 0.15f, trimBottom = 0.10f)

        assertEquals(15f, room.top, 0.001f)
        assertEquals(10f, room.bottom, 0.001f)
        assertEquals(room, ClockLineRooms(room, room, room).of(ClockLine.DATE))
    }

    @Test
    fun `at the large size, the sizes are the tokens of seletores-relogio D-10`() {
        val metrics = clockMetrics(68f)

        assertEquals(16f, metrics.edgeDp, 0.01f)
        assertEquals(24f, metrics.radiusDp, 0.01f)
        assertEquals(15f, metrics.greetingSp, 0.01f)
        assertEquals(14f, metrics.dateSp, 0.01f)
        assertEquals(68f * 0.22f, metrics.visibleGapDp, 0.01f)
    }

    @Test
    fun `above the floors, every size keeps the same share of the time`() {
        val large = clockMetrics(68f)
        val medium = clockMetrics(56f)
        val share = 56f / 68f

        assertEquals(large.greetingSp * share, medium.greetingSp, 0.01f)
        assertEquals(large.dateSp * share, medium.dateSp, 0.01f)
        assertEquals(large.edgeDp * share, medium.edgeDp, 0.01f)
        assertEquals(large.radiusDp * share, medium.radiusDp, 0.01f)
        assertEquals(large.visibleGapDp * share, medium.visibleGapDp, 0.01f)
    }

    @Test
    fun `in small cells, the text and the edge never go under the legibility floors`() {
        listOf(12f, 20f, 30f, 42f).forEach { time ->
            val metrics = clockMetrics(time)

            assertTrue("t=$time", metrics.greetingSp >= CLOCK_MIN_TEXT_SP)
            assertTrue("t=$time", metrics.dateSp >= CLOCK_MIN_TEXT_SP)
            assertTrue("t=$time", metrics.edgeDp >= CLOCK_MIN_EDGE_DP)
            assertTrue("t=$time", metrics.radiusDp >= CLOCK_MIN_RADIUS_DP)
        }
    }

    @Test
    fun `the visible gap never goes under its floor, so a small clock keeps its lines apart`() {
        (12..68 step 4).forEach { time ->
            assertTrue("t=$time", clockMetrics(time.toFloat()).visibleGapDp >= CLOCK_MIN_VISIBLE_GAP_DP)
        }
        assertEquals(CLOCK_MIN_VISIBLE_GAP_DP, clockMetrics(8f).visibleGapDp, 0.01f)
    }

    @Test
    fun `the visible top margin matches the visible bottom one in every layout (RF-07)`() {
        listOf(12f, 30f, 68f).forEach { time ->
            val metrics = clockMetrics(time)
            ClockLayout.entries.forEach { layout ->
                val lines = layout.lines
                val top = metrics.edgeDp + clockTopBalanceDp(lines, metrics) + metrics.textSp(lines.first()) * TOP_ROOM
                val bottom = metrics.edgeDp + metrics.textSp(lines.last()) * BOTTOM_ROOM

                assertEquals("t=$time ${layout.name}", bottom, top, 1f)
            }
        }
    }

    @Test
    fun `time only gets more room on top, the bottom being the measure`() {
        val metrics = clockMetrics(68f)

        assertEquals(68f * (BOTTOM_ROOM - TOP_ROOM), clockTopBalanceDp(ClockLayout.TIME_ONLY.lines, metrics), 0.01f)
        assertEquals(0f, clockTopBalanceDp(emptyList(), metrics), 0f)
    }

    @Test
    fun `a larger font scale grows the top room with the text`() {
        val metrics = clockMetrics(40f)
        val lines = ClockLayout.MSG_TIME_DATE.lines

        assertEquals(
            clockTopBalanceDp(lines, metrics) * 1.3f,
            clockTopBalanceDp(lines, metrics, fontScale = 1.3f),
            0.01f
        )
    }

    private companion object {
        /** Room a trimmed line of Istok Web keeps above its capitals and below its baseline (D-23). */
        const val TOP_ROOM = 0.09f
        const val BOTTOM_ROOM = 0.29f

        /** The digits stand a little under the baseline, so the time keeps less room below what is drawn. */
        const val TIME_BOTTOM_ROOM = 0.273f
    }

    @Test
    fun `the lines move by half of what their visible margins differ (D-46)`() {
        val loose = ClockLineRoom(top = 20f, bottom = 2f)
        // 10 + 20 above the ink, 10 + 2 below it: up by 9, so both margins are 21.
        assertEquals(-9f, clockCenterShift(topPadding = 10f, bottomPadding = 10f, first = loose, last = loose), 0f)
        // A padding that already makes up for the rooms of the font moves nothing.
        assertEquals(0f, clockCenterShift(topPadding = 4f, bottomPadding = 22f, first = loose, last = loose), 0f)
    }
}
