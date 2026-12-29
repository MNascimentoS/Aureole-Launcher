package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Every clock, group and widget preference saved by the previous version in the old settings file reads back from
 * its area file, after the migration, with the same value; an install that never saved it reads the same default.
 */
@RunWith(RobolectricTestRunner::class)
class SettingsAreaKeysParityTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val legacy: SharedPreferences
        get() = context.getSharedPreferences(SettingsAreaMigration.LEGACY_PREFS_NAME, Context.MODE_PRIVATE)

    private lateinit var repository: SettingsRepository

    private class KeyCase(
        val key: String,
        val write: SharedPreferences.Editor.() -> Unit,
        val saved: Any?,
        val default: Any?,
        val read: (SettingsRepository) -> Any?
    )

    private val cases = listOf(
        KeyCase(
            "clock_style",
            { putString("clock_style", "TIME_ONLY") },
            "TIME_ONLY",
            "DATE_ON_TOP"
        ) { it.clock.clockStyle },
        KeyCase(
            "clock_message",
            { putString("clock_message", "CUSTOM") },
            "CUSTOM",
            "GREETING"
        ) { it.clock.clockMessage },
        KeyCase(
            "clock_custom_greeting",
            { putString("clock_custom_greeting", "Hi") },
            "Hi",
            ""
        ) { it.clock.clockCustomGreeting },
        KeyCase(
            "clock_alignment",
            { putString("clock_alignment", "START") },
            "START",
            "CENTER"
        ) { it.clock.clockAlignment },
        KeyCase(
            "clock_font_family",
            { putString("clock_font_family", "Inter") },
            "Inter",
            "Launcher"
        ) { it.clock.clockFontFamily },
        KeyCase("clock_font_bold", { putBoolean("clock_font_bold", false) }, false, true) { it.clock.clockFontBold },
        KeyCase(
            "clock_time_format",
            { putString("clock_time_format", "H24") },
            "H24",
            "SYSTEM"
        ) { it.clock.clockTimeFormat },
        KeyCase("clock_date_format", { putString("clock_date_format", "SHORT") }, "SHORT", "DEFAULT") {
            it.clock.clockDateFormat
        },
        KeyCase("clock_text_color", { putInt("clock_text_color", RED) }, RED, 0) { it.clock.clockTextColor },
        KeyCase(
            "clock_text_color_ref",
            { putString("clock_text_color_ref", REF) },
            REF,
            null
        ) { it.clock.clockTextColorRef },
        KeyCase(
            "clock_background_color",
            { putInt("clock_background_color", RED) },
            RED,
            0
        ) { it.clock.clockBackgroundColor },
        KeyCase(
            "clock_background_color_ref",
            { putString("clock_background_color_ref", REF) },
            REF,
            null
        ) { it.clock.clockBackgroundColorRef },
        KeyCase(
            "clock_text_size",
            { putString("clock_text_size", "LARGE") },
            "LARGE",
            "MEDIUM"
        ) { it.clock.clockTextSize },
        KeyCase(
            "clock_card_fill",
            { putString("clock_card_fill", "THEME") },
            "THEME",
            "LAUNCHER"
        ) { it.clock.clockCardFill },
        KeyCase(
            "clock_save_hint_dismissed",
            { putBoolean("clock_save_hint_dismissed", true) },
            true,
            false
        ) { it.clock.isClockSaveHintDismissed },
        KeyCase(
            "clock_background_enabled",
            { putBoolean("clock_background_enabled", false).putString("clock_background_color_ref", REF) },
            false,
            false
        ) { it.clock.isClockBackgroundEnabled },
        KeyCase("container_enabled", { putBoolean("container_enabled", false) }, false, true) {
            it.groups.isContainerEnabled
        },
        KeyCase(
            "container_background_enabled",
            { putBoolean("container_background_enabled", false) },
            false,
            true
        ) { it.groups.isContainerBackgroundEnabled },
        KeyCase("container_expand_cell", { putBoolean("container_expand_cell", true) }, true, false) {
            it.groups.isContainerExpandCell
        },
        KeyCase(
            "show_container_add_folder_button",
            { putBoolean("show_container_add_folder_button", false) },
            false,
            true
        ) { it.groups.showContainerAddFolderButton },
        KeyCase("container_position", { putString("container_position", "Top") }, "Top", "Center") {
            it.groups.containerPosition
        },
        KeyCase(
            "show_folder_labels",
            { putBoolean("show_folder_labels", true) },
            true,
            false
        ) { it.groups.showFolderLabels },
        KeyCase("favorite_apps", { putString("favorite_apps", "a.b,c.d") }, listOf("a.b", "c.d"), emptyList<String>()) {
            it.groups.favoriteAppPackages
        },
        KeyCase("container_tips_seen", { putBoolean("container_tips_seen", true) }, true, false) {
            it.groups.isContainerTipsSeen
        },
        KeyCase("show_all_apps_on_home", { putBoolean("show_all_apps_on_home", true) }, true, false) {
            it.groups.consumeLegacyShowAllApps()
        },
        KeyCase("widget_row_enabled", { putBoolean("widget_row_enabled", false) }, false, true) {
            it.widgets.isWidgetRowEnabled
        },
        KeyCase("show_widget_dots", { putBoolean("show_widget_dots", false) }, true, false) {
            it.widgets.consumeLegacyWidgetDotsOff()
        },
        KeyCase("single_widgets_migrated", { putBoolean("single_widgets_migrated", true) }, true, false) {
            it.widgets.areSingleWidgetsMigrated
        },
    )

    @Before
    fun setUp() {
        clearAll()
        repository = SettingsRepository(context)
    }

    @After
    fun tearDown() = clearAll()

    @Test
    fun `every saved value reads back the same`() {
        cases.forEach { case ->
            clearAll()
            legacy.edit(commit = true) { case.write(this) }
            SettingsAreaMigration.migrate(context)
            assertEquals(case.key, case.saved, case.read(repository))
        }
    }

    @Test
    fun `every key never saved reads the same default`() {
        cases.forEach { case ->
            clearAll()
            SettingsAreaMigration.migrate(context)
            assertEquals(case.key, case.default, case.read(repository))
        }
    }

    private fun clearAll() {
        (listOf(SettingsAreaMigration.LEGACY_PREFS_NAME) + SettingsAreaMigration.areaPrefsNames).forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit(commit = true) { clear() }
        }
    }

    private companion object {
        const val RED = 0xFFFF0000.toInt()
        const val REF = "{\"type\":\"fixed\",\"argb\":-65536}"
    }
}
