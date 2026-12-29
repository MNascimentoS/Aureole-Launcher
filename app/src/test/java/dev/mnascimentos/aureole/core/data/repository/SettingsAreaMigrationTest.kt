package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** The one-time move of the settings of every area out of the old settings file. */
@RunWith(RobolectricTestRunner::class)
class SettingsAreaMigrationTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val legacy: SharedPreferences
        get() = prefs(SettingsAreaMigration.LEGACY_PREFS_NAME)

    @Before
    fun setUp() = clearAll()

    @After
    fun tearDown() = clearAll()

    @Test
    fun `moves each key to its area file and leaves only the onboarding in the old one`() {
        saveOldVersion()

        SettingsAreaMigration.migrate(context)

        assertEquals("TIME_ONLY", prefs(ClockSettings.PREFS_NAME).getString("clock_style", null))
        assertEquals(RED, prefs(ClockSettings.PREFS_NAME).getInt("clock_text_color", 0))
        assertEquals("a.b", prefs(GroupSettings.PREFS_NAME).getString("favorite_apps", null))
        assertFalse(prefs(WidgetSettings.PREFS_NAME).getBoolean("widget_row_enabled", true))
        assertEquals("Ember", prefs(AppearanceSettings.PREFS_NAME).getString("selected_theme", null))
        assertEquals("Fit", prefs(WallpaperSettings.PREFS_NAME).getString("wallpaper_scale_type", null))
        assertFalse(prefs(DrawerSettings.PREFS_NAME).getBoolean("home_opens_all_apps", true))
        assertTrue(prefs(SystemSettings.PREFS_NAME).getBoolean("left_handed_mode", false))
        assertEquals(120, prefs(SecretGameSettings.PREFS_NAME).getInt("secret_game_best_score", 0))
        assertEquals(setOf("onboarding_stage"), legacy.all.keys)
    }

    @Test
    fun `a key never saved stays absent, so it keeps reading its default`() {
        legacy.edit(commit = true) { putString("clock_style", "TIME_ONLY") }

        SettingsAreaMigration.migrate(context)

        assertFalse(prefs(ClockSettings.PREFS_NAME).contains("clock_alignment"))
        assertFalse(prefs(GroupSettings.PREFS_NAME).contains("container_enabled"))
        assertTrue(SettingsRepository(context).groups.isContainerEnabled)
    }

    @Test
    fun `running again changes nothing`() {
        saveOldVersion()
        SettingsAreaMigration.migrate(context)
        val clock = SettingsRepository(context).clock
        clock.clockStyle = "TIME_ON_TOP"

        SettingsAreaMigration.migrate(context)

        assertEquals("TIME_ON_TOP", clock.clockStyle)
        assertEquals(setOf("onboarding_stage"), legacy.all.keys)
    }

    @Test
    fun `a run stopped after the copy and before the mark copies again with nothing lost`() {
        saveOldVersion()
        // The copy of the stopped run is there, but the area was never marked and the old file still has every key.
        prefs(ClockSettings.PREFS_NAME).edit(commit = true) { putString("clock_style", "TIME_ONLY") }

        SettingsAreaMigration.migrate(context)

        assertEquals("TIME_ONLY", SettingsRepository(context).clock.clockStyle)
        assertEquals(RED, SettingsRepository(context).clock.clockTextColor)
        assertFalse(legacy.contains("clock_style"))
    }

    @Test
    fun `a run stopped after the mark only finishes the cleanup and keeps the newer value`() {
        saveOldVersion()
        SettingsAreaMigration.migrate(context)
        SettingsRepository(context).clock.clockStyle = "TIME_ON_TOP"
        // The old file still holds the key, as if the cleanup had not run.
        legacy.edit(commit = true) { putString("clock_style", "TIME_ONLY") }

        SettingsAreaMigration.migrate(context)

        assertEquals("TIME_ON_TOP", SettingsRepository(context).clock.clockStyle)
        assertFalse(legacy.contains("clock_style"))
    }

    @Test
    fun `when the copy does not read back the same, keeps the old values for the next start`() {
        val area = SettingsArea(ClockSettings.PREFS_NAME, setOf("clock_style"))
        legacy.edit(commit = true) { putString("clock_style", "TIME_ONLY") }
        val target = prefs(ClockSettings.PREFS_NAME)
        target.edit(commit = true) { putString("clock_style", "OTHER") }

        SettingsAreaMigration.migrateArea(legacy, DroppingPrefs(target), area)

        assertEquals("TIME_ONLY", legacy.getString("clock_style", null))
    }

    @Test
    fun `copies every kind of value the old file can hold`() {
        val area = SettingsArea(ClockSettings.PREFS_NAME, setOf("b", "i", "l", "f", "s", "set"))
        legacy.edit(commit = true) {
            putBoolean("b", true)
            putInt("i", 2)
            putLong("l", 3L)
            putFloat("f", 0.5f)
            putString("s", "x")
            putStringSet("set", setOf("y"))
        }

        SettingsAreaMigration.migrateArea(legacy, prefs(ClockSettings.PREFS_NAME), area)

        val copied = prefs(ClockSettings.PREFS_NAME)
        assertTrue(copied.getBoolean("b", false))
        assertEquals(2, copied.getInt("i", 0))
        assertEquals(3L, copied.getLong("l", 0L))
        assertEquals(0.5f, copied.getFloat("f", 0f))
        assertEquals("x", copied.getString("s", null))
        assertEquals(setOf("y"), copied.getStringSet("set", null))
        assertTrue(legacy.all.isEmpty())
    }

    @Test
    fun `a factory reset clears the area files`() {
        saveOldVersion()
        SettingsAreaMigration.migrate(context)
        val repository = SettingsRepository(context).apply { terminateProcess = {} }

        repository.performFactoryReset()

        SettingsAreaMigration.areaPrefsNames.forEach { name -> assertTrue(name, prefs(name).all.isEmpty()) }
    }

    private fun saveOldVersion() {
        legacy.edit(commit = true) {
            putString("clock_style", "TIME_ONLY")
            putInt("clock_text_color", RED)
            putString("favorite_apps", "a.b")
            putBoolean("widget_row_enabled", false)
            putBoolean("left_handed_mode", true)
            putString("selected_theme", "Ember")
            putString("wallpaper_scale_type", "Fit")
            putBoolean("home_opens_all_apps", false)
            putInt("secret_game_best_score", 120)
            putString("onboarding_stage", "COMPLETED")
        }
    }

    private fun prefs(name: String): SharedPreferences = context.getSharedPreferences(name, Context.MODE_PRIVATE)

    private fun clearAll() {
        (listOf(SettingsAreaMigration.LEGACY_PREFS_NAME) + SettingsAreaMigration.areaPrefsNames).forEach { name ->
            prefs(name).edit(commit = true) { clear() }
        }
    }

    /** A file whose writes are lost: what it reads back never matches what was copied. */
    private class DroppingPrefs(private val real: SharedPreferences) : SharedPreferences by real {
        override fun edit(): SharedPreferences.Editor = DroppingEditor(real.edit())
    }

    private class DroppingEditor(private val real: SharedPreferences.Editor) : SharedPreferences.Editor by real {
        override fun putString(key: String?, value: String?): SharedPreferences.Editor = this
    }

    private companion object {
        const val RED = 0xFFFF0000.toInt()
    }
}
