package dev.mnascimentos.aureole.feature.home.components.clock.model

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import dev.mnascimentos.aureole.composable.clock.model.CLOCK_MAX_TIME_SP
import dev.mnascimentos.aureole.composable.clock.model.clockCardHeightDp
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.model.ClockLayout
import dev.mnascimentos.aureole.core.data.model.ClockTextSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reading of the text size and the "No room to grow" notice (clock-round-10-2 RF-06, RF-08, RF-10). */
class ClockTextSizeOptionTest {

    private val lines = ClockLayout.MSG_TIME_DATE.lines
    private val side = 24f

    private fun room(width: Float, height: Float, freeHeight: Boolean = false) =
        ClockRoom(DpSize(width.dp, height.dp), freeHeight, side)

    @Test
    fun `a saved key reads as its size, an unknown or missing one as Medium`() {
        assertEquals(ClockTextSize.SMALL, ClockTextSize.fromKey("SMALL"))
        assertEquals(ClockTextSize.LARGE, ClockTextSize.fromKey("LARGE"))
        assertEquals(ClockTextSize.MEDIUM, ClockTextSize.fromKey("HUGE"))
        assertEquals(ClockTextSize.MEDIUM, ClockTextSize.fromKey(null))
    }

    @Test
    fun `the segments follow Small, Medium and Large, an unknown key on Medium`() {
        assertEquals(0, ClockTextSizeOption.indexOfKey("SMALL"))
        assertEquals(1, ClockTextSizeOption.indexOfKey("MEDIUM"))
        assertEquals(2, ClockTextSizeOption.indexOfKey("LARGE"))
        assertEquals(1, ClockTextSizeOption.indexOfKey("OLD"))
    }

    @Test
    fun `a clock saved before the field reads Medium (RF-08)`() {
        val config = Gson().fromJson("""{"style":"TIME_ONLY","isFontBold":false}""", ClockConfig::class.java)

        assertEquals(ClockConfig.DEFAULT_TEXT_SIZE, config.textSize)
        assertEquals(ClockTextSize.MEDIUM, ClockTextSize.fromKey(config.textSize))
    }

    @Test
    fun `no notice without a measure or with a size other than Large`() {
        assertFalse(showsNoRoomToGrow("LARGE", ClockRoom(null, false, side), lines, 1f, false))
        assertFalse(showsNoRoomToGrow("MEDIUM", room(200f, 60f), lines, 1f, false))
        assertFalse(showsNoRoomToGrow("SMALL", room(200f, 60f), lines, 1f, false))
    }

    @Test
    fun `Large in a tight card shows the notice, in a roomy one it does not`() {
        val tight = clockCardHeightDp(lines, CLOCK_MAX_TIME_SP)

        assertTrue(showsNoRoomToGrow("LARGE", room(400f, tight), lines, 1f, false))
        assertFalse(showsNoRoomToGrow("LARGE", room(400f, 400f), lines, 1f, false))
    }

    @Test
    fun `the list header counts only its width, not the height measured at today's size`() {
        val today = clockCardHeightDp(lines, CLOCK_MAX_TIME_SP)

        assertFalse(showsNoRoomToGrow("LARGE", room(400f, today, freeHeight = true), lines, 1f, false))
        assertTrue(showsNoRoomToGrow("LARGE", room(180f, today, freeHeight = true), lines, 1f, false))
    }
}
