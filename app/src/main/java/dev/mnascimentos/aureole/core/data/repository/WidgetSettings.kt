package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * The widget settings: whether the widget row shows, plus the one-time widget migrations. It has its own
 * preferences file; the keys came from the old settings file ([SettingsAreaMigration]). The widget ids, heights
 * and dots stay in [WidgetRepository].
 */
class WidgetSettings(private val context: Context) : WidgetMigrationFlags {

    internal val prefs: SharedPreferences
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isWidgetRowEnabled: Boolean
        get() = prefs.getBoolean(KEY_WIDGET_ROW_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_WIDGET_ROW_ENABLED, value) }

    /**
     * Whether the one-widget items of the home were already turned into "Widgets" groups: the
     * migration runs once, on the first start after the update.
     */
    override var areSingleWidgetsMigrated: Boolean
        get() = prefs.getBoolean(KEY_SINGLE_WIDGETS_MIGRATED, false)
        set(value) = prefs.edit { putBoolean(KEY_SINGLE_WIDGETS_MIGRATED, value) }

    /**
     * One-time migration of the removed global widget indicator switch: returns true when it was saved as off,
     * and always erases the key so this answers only once.
     */
    override fun consumeLegacyWidgetDotsOff(): Boolean {
        if (!prefs.contains(KEY_LEGACY_SHOW_WIDGET_DOTS)) return false
        val wasOff = !prefs.getBoolean(KEY_LEGACY_SHOW_WIDGET_DOTS, true)
        prefs.edit { remove(KEY_LEGACY_SHOW_WIDGET_DOTS) }
        return wasOff
    }

    companion object {
        const val PREFS_NAME = "aureole_widget_settings_prefs"
        private const val KEY_WIDGET_ROW_ENABLED = "widget_row_enabled"
        private const val KEY_LEGACY_SHOW_WIDGET_DOTS = "show_widget_dots"
        private const val KEY_SINGLE_WIDGETS_MIGRATED = "single_widgets_migrated"

        /** Every key this file took over from the old settings file. */
        internal val MIGRATED_KEYS: Set<String> = setOf(
            KEY_WIDGET_ROW_ENABLED,
            KEY_LEGACY_SHOW_WIDGET_DOTS,
            KEY_SINGLE_WIDGETS_MIGRATED
        )
    }
}
