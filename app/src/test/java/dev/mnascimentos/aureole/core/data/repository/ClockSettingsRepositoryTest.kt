package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ClockSettingsRepositoryTest {

    private lateinit var context: Context
    private lateinit var repository: SettingsRepository

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        repository = SettingsRepository(context)
        repository.clock.resetClockSettings()
    }

    @Test
    fun `when initialized, should load default clock settings`() {
        assertFalse(repository.clock.isClockBackgroundEnabled)
        assertEquals(ClockSettings.DEFAULT_CLOCK_STYLE, repository.clock.clockStyle)
        assertEquals("", repository.clock.clockCustomGreeting)
        assertEquals(ClockSettings.DEFAULT_CLOCK_ALIGNMENT, repository.clock.clockAlignment)
        assertEquals(ClockSettings.DEFAULT_CLOCK_FONT_FAMILY, repository.clock.clockFontFamily)
        assertTrue(repository.clock.clockFontBold)
        assertEquals(ClockSettings.DEFAULT_CLOCK_TIME_FORMAT, repository.clock.clockTimeFormat)
        assertEquals(ClockSettings.DEFAULT_CLOCK_DATE_FORMAT, repository.clock.clockDateFormat)
        assertEquals(0, repository.clock.clockTextColor)
        assertEquals(0, repository.clock.clockBackgroundColor)
    }

    @Test
    fun `when updating clock settings, should persist updated values`() {
        repository.clock.isClockBackgroundEnabled = true
        repository.clock.clockStyle = "MSG_ON_BOTTOM"
        repository.clock.clockCustomGreeting = "Boa tarde"
        repository.clock.clockAlignment = "START"
        repository.clock.clockFontFamily = "SERIF"
        repository.clock.clockFontBold = false
        repository.clock.clockTimeFormat = "24H"
        repository.clock.clockDateFormat = "SHORT"
        repository.clock.clockTextColor = 0xFF90CAF9.toInt()
        repository.clock.clockBackgroundColor = 0xFF1E2124.toInt()

        assertTrue(repository.clock.isClockBackgroundEnabled)
        assertEquals("MSG_ON_BOTTOM", repository.clock.clockStyle)
        assertEquals("Boa tarde", repository.clock.clockCustomGreeting)
        assertEquals("START", repository.clock.clockAlignment)
        assertEquals("SERIF", repository.clock.clockFontFamily)
        assertFalse(repository.clock.clockFontBold)
        assertEquals("24H", repository.clock.clockTimeFormat)
        assertEquals("SHORT", repository.clock.clockDateFormat)
        assertEquals(0xFF90CAF9.toInt(), repository.clock.clockTextColor)
        assertEquals(0xFF1E2124.toInt(), repository.clock.clockBackgroundColor)
    }

    @Test
    fun `when resetting clock settings, should restore default values`() {
        repository.clock.clockStyle = "MSG_TIME_DATE"
        repository.clock.clockTextColor = 0xFFE1BEE7.toInt()
        repository.clock.isClockBackgroundEnabled = true

        repository.clock.resetClockSettings()

        assertFalse(repository.clock.isClockBackgroundEnabled)
        assertEquals(ClockSettings.DEFAULT_CLOCK_STYLE, repository.clock.clockStyle)
        assertEquals(0, repository.clock.clockTextColor)
    }

    @Test
    fun `when the settings hold an old clock style, should read it as its layout and message`() {
        repository.clock.clockStyle = "CUSTOM_GREETING"

        assertEquals("MSG_TIME_DATE", repository.clock.clockStyle)
        assertEquals("CUSTOM", repository.clock.clockMessage)
        assertEquals("MSG_TIME_DATE", repository.clock.globalClockConfig().style)
        assertEquals("CUSTOM", repository.clock.globalClockConfig().message)
    }

    @Test
    fun `when the settings hold an unknown style, should read the default layout with the greeting`() {
        repository.clock.clockStyle = "STANDARD"

        assertEquals(ClockSettings.DEFAULT_CLOCK_STYLE, repository.clock.clockStyle)
        assertEquals("GREETING", repository.clock.clockMessage)
    }

    @Test
    fun `when picking a message and resetting, should save it and then drop it`() {
        repository.clock.clockStyle = "MSG_ON_BOTTOM"
        repository.clock.clockMessage = "CUSTOM"
        assertEquals("CUSTOM", repository.clock.clockMessage)

        repository.clock.resetClockSettings()

        assertEquals(ClockSettings.DEFAULT_CLOCK_STYLE, repository.clock.clockStyle)
        assertEquals("GREETING", repository.clock.clockMessage)
    }

    @Test
    fun `the text size is Medium until picked, persists and goes back to Medium on reset`() {
        assertEquals("MEDIUM", repository.clock.clockTextSize)

        repository.clock.clockTextSize = "LARGE"
        assertEquals("LARGE", SettingsRepository(context).clock.clockTextSize)
        assertEquals("LARGE", repository.clock.globalClockConfig().textSize)

        repository.clock.resetClockSettings()
        assertEquals("MEDIUM", repository.clock.clockTextSize)
    }

    @Test
    fun `the card fill follows the launcher until picked, persists and goes back on reset`() {
        assertEquals("LAUNCHER", repository.clock.clockCardFill)

        repository.clock.clockCardFill = "GLASS"
        assertEquals("GLASS", SettingsRepository(context).clock.clockCardFill)
        assertEquals("GLASS", repository.clock.globalClockConfig().cardFill)

        repository.clock.resetClockSettings()
        assertEquals("LAUNCHER", repository.clock.clockCardFill)
    }
}
