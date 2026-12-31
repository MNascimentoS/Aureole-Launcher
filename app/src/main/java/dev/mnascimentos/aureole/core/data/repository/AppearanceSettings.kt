package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.designsystem.palette.resolveThemeSeedColor
import dev.mnascimentos.aureole.core.designsystem.palette.vividBackgroundReplacement
import dev.mnascimentos.aureole.core.designsystem.utils.HazeUtils

/**
 * The look of the app: theme, font, colors, glass, themed icons, sheet handle, corners, header position and
 * animations. It has its own preferences file; the keys came from the old settings file ([SettingsAreaMigration]).
 */
class AppearanceSettings(private val context: Context) : AppearanceThemeStorage {

    internal val prefs: SharedPreferences
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var headerOffsetPercent: Int
        get() = prefs.getInt(KEY_HEADER_OFFSET_PERCENT, DEFAULT_HEADER_OFFSET)
            .coerceIn(MIN_HEADER_OFFSET, MAX_HEADER_OFFSET)
        set(value) = prefs.edit {
            putInt(KEY_HEADER_OFFSET_PERCENT, value.coerceIn(MIN_HEADER_OFFSET, MAX_HEADER_OFFSET))
        }

    var cornerRadiusDp: Int
        get() = prefs.getInt(KEY_CORNER_RADIUS_DP, DEFAULT_CORNER_RADIUS_DP)
        set(value) = prefs.edit { putInt(KEY_CORNER_RADIUS_DP, value) }

    /** Settings › Appearance: hides the bar of the sheet handle; its gestures and the dragging stay. */
    var isSheetHandleHidden: Boolean
        get() = prefs.getBoolean(KEY_HIDE_SHEET_HANDLE, false)
        set(value) = prefs.edit { putBoolean(KEY_HIDE_SHEET_HANDLE, value) }

    var isThemedAppIconsEnabled: Boolean
        get() = prefs.getBoolean(KEY_USE_THEMED_APP_ICONS, false)
        set(value) = prefs.edit { putBoolean(KEY_USE_THEMED_APP_ICONS, value) }

    val isHazeSupported: Boolean
        get() = HazeUtils.isDeviceHazeSupported(context)

    var isHazeEnabled: Boolean
        get() {
            if (!isHazeSupported) return false
            return prefs.getBoolean(KEY_HAZE_ENABLED, true)
        }
        set(value) = prefs.edit { putBoolean(KEY_HAZE_ENABLED, value) }

    var hazeOpacity: Float
        get() = prefs.getFloat(KEY_HAZE_OPACITY, DEFAULT_HAZE_OPACITY)
        set(value) = prefs.edit { putFloat(KEY_HAZE_OPACITY, value) }

    /** Name of the last glass level the user chose (kept while the blur is switched off). */
    var hazeBlurLevel: String
        get() = prefs.getString(KEY_HAZE_BLUR_LEVEL, DEFAULT_HAZE_BLUR_LEVEL) ?: DEFAULT_HAZE_BLUR_LEVEL
        set(value) = prefs.edit { putString(KEY_HAZE_BLUR_LEVEL, value) }

    var isDynamicWallpaperEnabled: Boolean
        get() = prefs.getBoolean(KEY_USE_WALLPAPER_COLORS, false)
        set(value) = prefs.edit { putBoolean(KEY_USE_WALLPAPER_COLORS, value) }

    override var manualSeedColor: Int
        get() = prefs.getInt(KEY_MANUAL_SEED_COLOR, DEFAULT_SEED_COLOR)
        set(value) = prefs.edit { putInt(KEY_MANUAL_SEED_COLOR, value) }

    override var selectedThemeName: String
        get() = prefs.getString(KEY_SELECTED_THEME, DEFAULT_THEME) ?: DEFAULT_THEME
        set(value) = prefs.edit { putString(KEY_SELECTED_THEME, value) }

    override var selectedFontName: String
        get() = prefs.getString(KEY_SELECTED_FONT, DEFAULT_FONT) ?: DEFAULT_FONT
        set(value) = prefs.edit { putString(KEY_SELECTED_FONT, value) }

    /** Settings › Behavior: the app shows every screen at its end, without animating; off by default. */
    var isAnimationsDisabled: Boolean
        get() = prefs.getBoolean(KEY_ANIMATIONS_DISABLED, false)
        set(value) = prefs.edit { putBoolean(KEY_ANIMATIONS_DISABLED, value) }

    /**
     * One-time migration of the removed "Vivid" background swatches: a background saved from one of [vividColors]
     * becomes the default palette (see [vividBackgroundReplacement]). Runs once; later calls do nothing.
     */
    fun migrateVividBackground(vividColors: Collection<Int>) {
        if (prefs.getBoolean(KEY_VIVID_BACKGROUND_MIGRATED, false)) return
        vividBackgroundReplacement(selectedThemeName, manualSeedColor, vividColors)?.let { themeName ->
            selectedThemeName = themeName
            manualSeedColor = resolveThemeSeedColor(themeName)
        }
        prefs.edit { putBoolean(KEY_VIVID_BACKGROUND_MIGRATED, true) }
    }

    companion object {
        const val PREFS_NAME = "aureole_appearance_settings_prefs"
        const val DEFAULT_CORNER_RADIUS_DP = 20
        const val DEFAULT_SEED_COLOR = 0xFF4A5D6B.toInt()
        private const val DEFAULT_THEME = "Frostbite"
        private const val DEFAULT_FONT = "Istok Web"
        private const val DEFAULT_HAZE_OPACITY = 0.5f
        private const val DEFAULT_HAZE_BLUR_LEVEL = "MEDIUM"
        private const val DEFAULT_HEADER_OFFSET = 10
        private const val MIN_HEADER_OFFSET = 0
        private const val MAX_HEADER_OFFSET = 60
        private const val KEY_HEADER_OFFSET_PERCENT = "header_offset_percent"
        private const val KEY_CORNER_RADIUS_DP = "corner_radius_dp"
        private const val KEY_HIDE_SHEET_HANDLE = "hide_sheet_handle"
        private const val KEY_USE_THEMED_APP_ICONS = "use_themed_app_icons"
        private const val KEY_HAZE_ENABLED = "haze_enabled"
        private const val KEY_HAZE_OPACITY = "haze_opacity"
        private const val KEY_HAZE_BLUR_LEVEL = "haze_blur_level"
        private const val KEY_USE_WALLPAPER_COLORS = "use_wallpaper_colors"
        private const val KEY_MANUAL_SEED_COLOR = "manual_seed_color"
        private const val KEY_SELECTED_THEME = "selected_theme"
        private const val KEY_SELECTED_FONT = "selected_font"
        private const val KEY_ANIMATIONS_DISABLED = "animations_disabled"
        private const val KEY_VIVID_BACKGROUND_MIGRATED = "vivid_background_migrated"

        /** Every key this file took over from the old settings file. */
        internal val MIGRATED_KEYS: Set<String> = setOf(
            KEY_HEADER_OFFSET_PERCENT,
            KEY_CORNER_RADIUS_DP,
            KEY_HIDE_SHEET_HANDLE,
            KEY_USE_THEMED_APP_ICONS,
            KEY_HAZE_ENABLED,
            KEY_HAZE_OPACITY,
            KEY_HAZE_BLUR_LEVEL,
            KEY_USE_WALLPAPER_COLORS,
            KEY_MANUAL_SEED_COLOR,
            KEY_SELECTED_THEME,
            KEY_SELECTED_FONT,
            KEY_ANIMATIONS_DISABLED,
            KEY_VIVID_BACKGROUND_MIGRATED
        )
    }
}
