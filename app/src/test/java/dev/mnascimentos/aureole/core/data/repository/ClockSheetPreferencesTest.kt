package dev.mnascimentos.aureole.core.data.repository

import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.model.CLOCK_CARD_THEME_REF
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private const val KEY_ENABLED = "clock_background_enabled"
private const val KEY_REF = "clock_background_color_ref"

/**
 * The clock editor's settings: the "Got it" of its onboarding notice and the card switch of the settings clock
 * look folded into the card color.
 */
@RunWith(RobolectricTestRunner::class)
class ClockSheetPreferencesTest {

    private val repository = SettingsRepository(RuntimeEnvironment.getApplication())
    private val savedRef = ThemeColorRef.Fixed(0xFF1A237E.toInt()).toJson()

    @After
    fun tearDown() {
        repository.clock.resetClockSettings()
        repository.clock.prefs.edit { remove("clock_save_hint_dismissed") }
    }

    @Test
    fun `when never dismissed, should show the notice`() {
        assertFalse(repository.clock.isClockSaveHintDismissed)
    }

    @Test
    fun `when dismissed, should remember it in a new repository`() {
        repository.clock.isClockSaveHintDismissed = true

        assertTrue(SettingsRepository(RuntimeEnvironment.getApplication()).clock.isClockSaveHintDismissed)
    }

    @Test
    fun `when the old switch was off, should read no card and delete the switch`() {
        repository.clock.prefs.edit { putBoolean(KEY_ENABLED, false).putString(KEY_REF, savedRef) }

        assertNull(repository.clock.clockBackgroundColorRef)
        assertFalse(repository.clock.isClockBackgroundEnabled)
        assertFalse(repository.clock.prefs.contains(KEY_ENABLED))
    }

    @Test
    fun `when the old switch was on, should keep the color or take the theme card`() {
        repository.clock.prefs.edit { putBoolean(KEY_ENABLED, true).putString(KEY_REF, savedRef) }
        assertEquals(savedRef, repository.clock.clockBackgroundColorRef)

        repository.clock.prefs.edit { putBoolean(KEY_ENABLED, true).remove(KEY_REF) }
        assertEquals(CLOCK_CARD_THEME_REF.toJson(), repository.clock.clockBackgroundColorRef)
        assertTrue(repository.clock.isClockBackgroundEnabled)
    }

    @Test
    fun `when the settings switch the card, should save the theme card or none, never the old switch`() {
        repository.clock.isClockBackgroundEnabled = true
        assertEquals(CLOCK_CARD_THEME_REF.toJson(), repository.clock.clockBackgroundColorRef)

        repository.clock.isClockBackgroundEnabled = false
        assertNull(repository.clock.clockBackgroundColorRef)
        assertFalse(repository.clock.prefs.contains(KEY_ENABLED))
    }
}
