package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.model.WallpaperAdjustments
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

/**
 * Every appearance, wallpaper, drawer, system and secret game preference saved by the previous version in the old
 * settings file reads back, after the migration, with the same value; an install that never saved it reads the
 * same default.
 */
@RunWith(RobolectricTestRunner::class)
class SettingsAreaKeysParityLookTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val legacy: SharedPreferences
        get() = context.getSharedPreferences(SettingsAreaMigration.LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
    private val photo: File
        get() = File(context.filesDir, "parity_photo.jpg")

    private lateinit var repository: SettingsRepository

    private class KeyCase(
        val key: String,
        val write: SharedPreferences.Editor.() -> Unit,
        val saved: Any?,
        val default: Any?,
        val read: (SettingsRepository) -> Any?
    )

    private fun bool(key: String, saved: Boolean, read: (SettingsRepository) -> Boolean) =
        KeyCase(key, { putBoolean(key, saved) }, saved, !saved, read)

    private fun text(key: String, saved: String, default: String?, read: (SettingsRepository) -> String?) =
        KeyCase(key, { putString(key, saved) }, saved, default, read)

    private fun number(key: String, saved: Int, default: Int, read: (SettingsRepository) -> Int) =
        KeyCase(key, { putInt(key, saved) }, saved, default, read)

    private val appearanceCases = listOf(
        number("header_offset_percent", 30, 10) { it.appearance.headerOffsetPercent },
        number("corner_radius_dp", 8, 20) { it.appearance.cornerRadiusDp },
        bool("hide_sheet_handle", true) { it.appearance.isSheetHandleHidden },
        bool("use_themed_app_icons", true) { it.appearance.isThemedAppIconsEnabled },
        bool("haze_enabled", false) { it.appearance.isHazeEnabled },
        KeyCase("haze_opacity", { putFloat("haze_opacity", 0.8f) }, 0.8f, 0.5f) { it.appearance.hazeOpacity },
        text("haze_blur_level", "HIGH", "MEDIUM") { it.appearance.hazeBlurLevel },
        bool("use_wallpaper_colors", true) { it.appearance.isDynamicWallpaperEnabled },
        number("manual_seed_color", RED, DEFAULT_SEED) { it.appearance.manualSeedColor },
        text("selected_theme", "Midnight", "Frostbite") { it.appearance.selectedThemeName },
        text("selected_font", "Inter", "Istok Web") { it.appearance.selectedFontName },
        bool("animations_disabled", true) { it.appearance.isAnimationsDisabled },
        KeyCase(
            "vivid_background_migrated",
            { putBoolean("vivid_background_migrated", true).putInt("manual_seed_color", RED) },
            RED,
            DEFAULT_SEED
        ) {
            it.appearance.migrateVividBackground(listOf(RED))
            it.appearance.manualSeedColor
        },
    )

    private val wallpaperCases = listOf(
        KeyCase(
            "is_custom_wallpaper_set",
            {
                putBoolean("is_custom_wallpaper_set", true)
                putString("custom_wallpaper_path", photo.absolutePath)
            },
            true,
            false
        ) { it.wallpaper.isCustomWallpaperSet },
        text("custom_wallpaper_path", "/data/photo.jpg", null) { it.wallpaper.customWallpaperPath },
        text("wallpaper_scale_type", "Fit", "Crop") { it.wallpaper.wallpaperScaleType },
        KeyCase(
            "wallpaper_adjustments",
            { putString("wallpaper_adjustments", ADJUSTED.toJson()) },
            ADJUSTED,
            WallpaperAdjustments.DEFAULT
        ) { it.wallpaper.wallpaperAdjustments },
        bool("apply_to_lock_screen", true) { it.wallpaper.applyToLockScreen },
        bool("lock_screen_notice_seen", true) { it.wallpaper.isLockScreenNoticeSeen },
    )

    private val drawerCases = listOf(
        bool("home_opens_all_apps", false) { it.drawer.homeButtonOpensAllApps },
        bool("disable_alphabet_scrubber", true) { it.drawer.isAlphabetScrubberDisabled },
        bool("all_apps_while_scrubbing", true) { it.drawer.isAllAppsShownWhileScrubbing },
        bool("swipe_down_notifications", true) { it.drawer.isSwipeDownNotificationsEnabled },
        bool("swipe_up_all_apps", true) { it.drawer.isSwipeUpAllAppsEnabled },
        bool("show_settings_button_in_all_apps", false) { it.drawer.showSettingsButtonInAllApps },
        text("settings_button_position", "Left", "Right") { it.drawer.settingsButtonPosition },
        bool("show_search_bar_in_all_apps", false) { it.drawer.showSearchBarInAllApps },
        text("search_icon_position", "Right", "Left") { it.drawer.searchIconPosition },
    )

    private val systemCases = listOf(
        bool("left_handed_mode", true) { it.system.isLeftHandedMode },
        bool("in_app_update_enabled", false) { it.system.isInAppUpdateEnabled },
        number("last_seen_version_code", 700, 0) { it.system.lastSeenVersionCode },
    )

    private val secretGameCases = listOf(
        number("secret_game_best_score", 120, 0) { it.secretGame.secretBestScore },
        KeyCase(
            "secret_game_played",
            { putBoolean("secret_game_played", true) },
            true,
            false
        ) { it.secretGame.secretGamePlayed },
        bool("secret_game_sound_on", false) { it.secretGame.secretSoundOn },
    )

    private val cases = appearanceCases + wallpaperCases + drawerCases + systemCases + secretGameCases

    @Before
    fun setUp() {
        clearAll()
        photo.writeText("photo")
        repository = SettingsRepository(context)
    }

    @After
    fun tearDown() {
        clearAll()
        photo.delete()
    }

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
        const val DEFAULT_SEED = 0xFF4A5D6B.toInt()
        val ADJUSTED = WallpaperAdjustments(zoom = 1.5f, focusX = 0.2f, dim = 0.3f, blurDp = 4f)
    }
}
