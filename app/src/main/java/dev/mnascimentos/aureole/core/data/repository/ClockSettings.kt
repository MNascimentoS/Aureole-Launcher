package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.model.resolveClockLayout

/**
 * The clock look of the settings, the look every clock without its own config shows and a new clock starts with,
 * plus the clock editor notice. It has its own preferences file; the keys came from the old settings file
 * ([SettingsAreaMigration]).
 */
class ClockSettings(private val context: Context) : ClockLookStorage {

    internal val prefs: SharedPreferences
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Whether the settings clock look has a card: a card color is saved (null is "None"). */
    var isClockBackgroundEnabled: Boolean
        get() = clockBackgroundColorRef != null || clockBackgroundColor != 0
        set(value) = setClockCard(value)

    /** The clock layout key; an old style saved by 0.9.59 or older reads as its layout ([resolveClockLayout]). */
    var clockStyle: String
        get() = prefs.savedClockLayout().layout.key
        set(value) = prefs.edit { putString(KEY_CLOCK_STYLE, value) }

    /** What the message line shows; an old style with a greeting reads as its message ([resolveClockLayout]). */
    var clockMessage: String
        get() = prefs.savedClockLayout().message.key
        set(value) = prefs.edit { putString(KEY_CLOCK_MESSAGE, value) }

    var clockCustomGreeting: String
        get() = prefs.getString(KEY_CLOCK_CUSTOM_GREETING, "") ?: ""
        set(value) = prefs.edit { putString(KEY_CLOCK_CUSTOM_GREETING, value) }

    var clockAlignment: String
        get() = prefs.getString(KEY_CLOCK_ALIGNMENT, DEFAULT_CLOCK_ALIGNMENT) ?: DEFAULT_CLOCK_ALIGNMENT
        set(value) = prefs.edit { putString(KEY_CLOCK_ALIGNMENT, value) }

    var clockFontFamily: String
        get() = prefs.getString(KEY_CLOCK_FONT_FAMILY, DEFAULT_CLOCK_FONT_FAMILY) ?: DEFAULT_CLOCK_FONT_FAMILY
        set(value) = prefs.edit { putString(KEY_CLOCK_FONT_FAMILY, value) }

    var clockFontBold: Boolean
        get() = prefs.getBoolean(KEY_CLOCK_FONT_BOLD, DEFAULT_CLOCK_FONT_BOLD)
        set(value) = prefs.edit { putBoolean(KEY_CLOCK_FONT_BOLD, value) }

    var clockTimeFormat: String
        get() = prefs.getString(KEY_CLOCK_TIME_FORMAT, DEFAULT_CLOCK_TIME_FORMAT) ?: DEFAULT_CLOCK_TIME_FORMAT
        set(value) = prefs.edit { putString(KEY_CLOCK_TIME_FORMAT, value) }

    var clockDateFormat: String
        get() = prefs.getString(KEY_CLOCK_DATE_FORMAT, DEFAULT_CLOCK_DATE_FORMAT) ?: DEFAULT_CLOCK_DATE_FORMAT
        set(value) = prefs.edit { putString(KEY_CLOCK_DATE_FORMAT, value) }

    var clockTextColor: Int
        get() = prefs.getInt(KEY_CLOCK_TEXT_COLOR, 0)
        set(value) = prefs.edit { putInt(KEY_CLOCK_TEXT_COLOR, value) }

    var clockBackgroundColor: Int
        get() = clockCardPrefs().getInt(KEY_CLOCK_BACKGROUND_COLOR, 0)
        set(value) = prefs.edit { putInt(KEY_CLOCK_BACKGROUND_COLOR, value) }

    /** ThemeColorRef JSON of the clock text color; null until one is picked (then [clockTextColor] rules). */
    var clockTextColorRef: String?
        get() = prefs.getString(KEY_CLOCK_TEXT_COLOR_REF, null)
        set(value) = prefs.edit { putString(KEY_CLOCK_TEXT_COLOR_REF, value) }

    var clockBackgroundColorRef: String?
        get() = clockCardPrefs().getString(KEY_CLOCK_BACKGROUND_COLOR_REF, null)
        set(value) = prefs.edit { putString(KEY_CLOCK_BACKGROUND_COLOR_REF, value) }

    fun resetClockSettings() {
        prefs.edit {
            putString(KEY_CLOCK_STYLE, DEFAULT_CLOCK_STYLE)
            putString(KEY_CLOCK_CUSTOM_GREETING, "")
            remove(KEY_CLOCK_MESSAGE)
            putString(KEY_CLOCK_ALIGNMENT, DEFAULT_CLOCK_ALIGNMENT)
            putString(KEY_CLOCK_FONT_FAMILY, DEFAULT_CLOCK_FONT_FAMILY)
            putBoolean(KEY_CLOCK_FONT_BOLD, DEFAULT_CLOCK_FONT_BOLD)
            putString(KEY_CLOCK_TIME_FORMAT, DEFAULT_CLOCK_TIME_FORMAT)
            putString(KEY_CLOCK_DATE_FORMAT, DEFAULT_CLOCK_DATE_FORMAT)
            putInt(KEY_CLOCK_TEXT_COLOR, 0)
            remove(KEY_CLOCK_TEXT_COLOR_REF)
            removeClockCardAndSize()
        }
    }

    override fun saveClockLook(config: ClockConfig) {
        clockStyle = config.style
        clockCustomGreeting = config.customGreeting
        clockMessage = config.message
        clockAlignment = config.alignment
        clockFontFamily = config.fontFamily
        clockFontBold = config.isFontBold
        clockTextSize = config.textSize
        clockTimeFormat = config.timeFormat
        clockDateFormat = config.dateFormat
        clockTextColor = config.textColor
        clockBackgroundColor = config.backgroundColor
        clockTextColorRef = config.textColorRef
        clockBackgroundColorRef = config.backgroundColorRef
        clockCardFill = config.cardFill
    }

    /** Resets the look and reads it back field by field, as saved (no old-font migration, no card fill). */
    override fun resetClockLook(): ClockConfig {
        resetClockSettings()
        return ClockConfig(
            style = clockStyle,
            customGreeting = clockCustomGreeting,
            message = clockMessage,
            alignment = clockAlignment,
            fontFamily = clockFontFamily,
            isFontBold = clockFontBold,
            textSize = clockTextSize,
            timeFormat = clockTimeFormat,
            dateFormat = clockDateFormat,
            textColor = clockTextColor,
            backgroundColor = clockBackgroundColor,
            textColorRef = clockTextColorRef,
            backgroundColorRef = clockBackgroundColorRef
        )
    }

    override fun dismissClockSaveHint() {
        isClockSaveHintDismissed = true
    }

    companion object {
        const val PREFS_NAME = "aureole_clock_settings_prefs"
        private const val KEY_CLOCK_STYLE = "clock_style"
        private const val KEY_CLOCK_CUSTOM_GREETING = "clock_custom_greeting"
        private const val KEY_CLOCK_MESSAGE = "clock_message"
        private const val KEY_CLOCK_ALIGNMENT = "clock_alignment"
        private const val KEY_CLOCK_FONT_FAMILY = "clock_font_family"
        private const val KEY_CLOCK_FONT_BOLD = "clock_font_bold"
        private const val KEY_CLOCK_TIME_FORMAT = "clock_time_format"
        private const val KEY_CLOCK_DATE_FORMAT = "clock_date_format"
        private const val KEY_CLOCK_TEXT_COLOR = "clock_text_color"
        private const val KEY_CLOCK_TEXT_COLOR_REF = "clock_text_color_ref"
        private const val KEY_CLOCK_BACKGROUND_COLOR_REF = "clock_background_color_ref"
        private const val KEY_CLOCK_BACKGROUND_COLOR = "clock_background_color"

        /** Every key this file took over from the old settings file, the clock editor ones included. */
        internal val MIGRATED_KEYS: Set<String> = setOf(
            KEY_CLOCK_STYLE,
            KEY_CLOCK_CUSTOM_GREETING,
            KEY_CLOCK_MESSAGE,
            KEY_CLOCK_ALIGNMENT,
            KEY_CLOCK_FONT_FAMILY,
            KEY_CLOCK_FONT_BOLD,
            KEY_CLOCK_TIME_FORMAT,
            KEY_CLOCK_DATE_FORMAT,
            KEY_CLOCK_TEXT_COLOR,
            KEY_CLOCK_TEXT_COLOR_REF,
            KEY_CLOCK_BACKGROUND_COLOR_REF,
            KEY_CLOCK_BACKGROUND_COLOR
        ) + CLOCK_SHEET_KEYS

        const val DEFAULT_CLOCK_STYLE = ClockConfig.DEFAULT_STYLE
        const val DEFAULT_CLOCK_ALIGNMENT = ClockConfig.DEFAULT_ALIGNMENT
        const val DEFAULT_CLOCK_FONT_FAMILY = ClockConfig.DEFAULT_FONT_FAMILY
        const val DEFAULT_CLOCK_FONT_BOLD = ClockConfig.DEFAULT_FONT_BOLD
        const val DEFAULT_CLOCK_TIME_FORMAT = ClockConfig.DEFAULT_TIME_FORMAT
        const val DEFAULT_CLOCK_DATE_FORMAT = ClockConfig.DEFAULT_DATE_FORMAT

        private fun SharedPreferences.savedClockLayout() = resolveClockLayout(
            style = getString(KEY_CLOCK_STYLE, DEFAULT_CLOCK_STYLE),
            message = getString(KEY_CLOCK_MESSAGE, null)
        )
    }
}
