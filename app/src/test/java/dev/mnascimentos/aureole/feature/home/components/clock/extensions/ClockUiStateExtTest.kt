package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import dev.mnascimentos.aureole.composable.clock.model.ClockHazeConfig
import dev.mnascimentos.aureole.composable.clock.model.ClockHeaderConfig
import dev.mnascimentos.aureole.composable.sheets.model.fontPickerKeys
import dev.mnascimentos.aureole.core.data.model.CLOCK_CARD_THEME_REF
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.resolveClockConfig
import dev.mnascimentos.aureole.feature.home.components.clock.resolveClockHazeConfig
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val CLOCK_A = "clock_a"

class ClockUiStateExtTest {

    private val configA = ClockConfig(
        style = "MINIMAL",
        customGreeting = "Oi",
        alignment = "END",
        fontFamily = "SERIF",
        timeFormat = "24H",
        dateFormat = "SHORT",
        textColor = 1,
        backgroundColor = 2
    )
    private val state = ClockUiState(clockFontFamily = "MONOSPACE", clockConfigs = mapOf(CLOCK_A to configA))

    @Test
    fun `when the clock has a config, should use it`() {
        assertEquals(configA, state.clockConfigOf(CLOCK_A))
    }

    @Test
    fun `when the clock has no config or no id, should use the clock fields of the state`() {
        val default = ClockConfig(fontFamily = "MONOSPACE")

        assertEquals(default, state.defaultClockConfig())
        assertEquals(default, state.clockConfigOf("clock_b"))
        assertEquals(default, state.clockConfigOf(null))
    }

    @Test
    fun `when editing a clock, should give the editor the clock fields of that clock`() {
        val editor = state.copy(editingClockId = CLOCK_A).forClockEditor()

        assertEquals(configA, editor.editingClockConfig)
        assertEquals(configA, editor.defaultClockConfig())
        assertEquals(state.clockConfigs, editor.clockConfigs)
    }

    @Test
    fun `when a config becomes header overrides, should win over every clock field of the state`() {
        val header = configA.toHeaderConfig()

        val resolved = resolveClockConfig(header, ClockUiState())

        assertEquals(configA.style, resolved.style)
        assertEquals(configA.customGreeting, resolved.customGreeting)
        assertEquals(configA.alignment, resolved.alignment)
        assertEquals(configA.fontFamily, resolved.fontFamily)
        assertEquals(configA.timeFormat, resolved.timeFormat)
        assertEquals(configA.dateFormat, resolved.dateFormat)
        assertEquals(configA.textColor, resolved.textColor)
        assertEquals(configA.backgroundColor, resolved.backgroundColor)
    }

    @Test
    fun `when the header has its own background switch, should not use the one of the state`() {
        val haze = ClockHazeConfig(isBackgroundEnabled = true)
        val home = AppearanceUiState()
        val noBackground = ClockUiState()
        val background = ClockUiState(clockBackgroundColorRef = CLOCK_CARD_THEME_REF.toJson())

        assertTrue(resolveClockHazeConfig(haze, home, noBackground, configA.toHeaderConfig()).isBackgroundEnabled)
        assertFalse(
            resolveClockHazeConfig(haze, home, background, ClockConfig().toHeaderConfig()).isBackgroundEnabled
        )
        assertTrue(resolveClockHazeConfig(haze, home, background, ClockHeaderConfig()).isBackgroundEnabled)
    }

    @Test
    fun `the fill picked for a clock wins over the glass of the launcher, where the device can blur`() {
        val glass = ClockConfig(cardFill = "GLASS").toHeaderConfig()
        val solid = ClockConfig(cardFill = "SOLID").toHeaderConfig()
        val glassOff = AppearanceUiState(isHazeEnabled = false)
        val glassOn = AppearanceUiState(isHazeEnabled = true)
        val clock = ClockUiState()

        assertTrue(resolveClockHazeConfig(ClockHazeConfig(), glassOff, clock, glass).isHazeEnabled)
        assertFalse(
            resolveClockHazeConfig(ClockHazeConfig(isHazeEnabled = true), glassOn, clock, solid).isHazeEnabled
        )
        assertTrue(
            resolveClockHazeConfig(ClockHazeConfig(), glassOn, clock, ClockConfig().toHeaderConfig()).isHazeEnabled
        )
        assertFalse(
            resolveClockHazeConfig(ClockHazeConfig(), glassOff.copy(isHazeSupported = false), clock, glass)
                .isHazeEnabled
        )
    }

    @Test
    fun `the clock in every font keeps size, weight and layout, with no card, one state per listed font`() {
        val state = ClockUiState(
            clockFontFamily = "Orbitron",
            clockFontBold = true,
            clockTextSize = "LARGE",
            clockStyle = "MINIMAL",
            clockBackgroundColorRef = CLOCK_CARD_THEME_REF.toJson()
        )

        val looks = state.inEveryClockFont()

        assertEquals(fontPickerKeys(withLauncherFont = true), looks.map { it.clockFontFamily })
        val bare = state.copy(clockBackgroundColor = 0, clockBackgroundColorRef = null)
        assertTrue(looks.all { it == bare.copy(clockFontFamily = it.clockFontFamily) })
        assertFalse(looks.any { it.isClockBackgroundEnabled })
    }
}
