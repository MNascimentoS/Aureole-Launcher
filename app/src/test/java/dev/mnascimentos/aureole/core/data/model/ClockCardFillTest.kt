package dev.mnascimentos.aureole.core.data.model

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockCardFillTest {

    @Test
    fun `a picked fill wins over the glass of the launcher, and an unpicked one follows it`() {
        listOf(true, false).forEach { launcher ->
            assertTrue(ClockCardFill.GLASS.isGlass(launcher))
            assertFalse(ClockCardFill.SOLID.isGlass(launcher))
            assertEquals(launcher, ClockCardFill.LAUNCHER.isGlass(launcher))
        }
    }

    @Test
    fun `a clock saved before the field, or with an unknown key, follows the launcher`() {
        assertEquals(ClockCardFill.LAUNCHER.key, Gson().fromJson("{}", ClockConfig::class.java).cardFill)
        assertEquals(ClockCardFill.LAUNCHER, ClockCardFill.fromKey(null))
        assertEquals(ClockCardFill.LAUNCHER, ClockCardFill.fromKey("OTHER"))
        assertEquals(ClockCardFill.GLASS, ClockCardFill.fromKey("GLASS"))
    }
}
