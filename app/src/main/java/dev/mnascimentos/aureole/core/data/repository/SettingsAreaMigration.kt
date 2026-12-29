package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import timber.log.Timber

/** The preferences file of one settings area and the keys it took over from the old settings file. */
internal class SettingsArea(val prefsName: String, val keys: Set<String>)

/**
 * Moves the settings of each area out of the old shared settings file into the area's own file, once, before
 * anything reads them (`AureoleApplication`). Same keys, types and values: a key never saved stays absent, so it
 * keeps reading its default.
 *
 * Safe to stop at any point: the copy is written in one commit and read back; only when every value matches is the
 * area marked as migrated, and only then are its keys removed from the old file. A run cut short before the mark
 * copies again on the next start; one cut short after it only finishes the cleanup.
 */
object SettingsAreaMigration {

    const val LEGACY_PREFS_NAME = "aureole_settings_prefs"

    /** Set in an area file once its copy was checked; a factory reset clears it with the file. */
    private const val KEY_MIGRATED = "migrated_from_settings_prefs"
    private const val TAG = "SettingsAreaMigration"

    internal val areas: List<SettingsArea> = listOf(
        SettingsArea(ClockSettings.PREFS_NAME, ClockSettings.MIGRATED_KEYS),
        SettingsArea(GroupSettings.PREFS_NAME, GroupSettings.MIGRATED_KEYS),
        SettingsArea(WidgetSettings.PREFS_NAME, WidgetSettings.MIGRATED_KEYS),
        SettingsArea(AppearanceSettings.PREFS_NAME, AppearanceSettings.MIGRATED_KEYS),
        SettingsArea(WallpaperSettings.PREFS_NAME, WallpaperSettings.MIGRATED_KEYS),
        SettingsArea(DrawerSettings.PREFS_NAME, DrawerSettings.MIGRATED_KEYS),
        SettingsArea(SystemSettings.PREFS_NAME, SystemSettings.MIGRATED_KEYS),
        SettingsArea(SecretGameSettings.PREFS_NAME, SecretGameSettings.MIGRATED_KEYS)
    )

    /** The file names of every area, for the factory reset and the backup rules. */
    val areaPrefsNames: List<String>
        get() = areas.map { it.prefsName }

    fun migrate(context: Context) {
        val legacy = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
        areas.forEach { area ->
            migrateArea(legacy, context.getSharedPreferences(area.prefsName, Context.MODE_PRIVATE), area)
        }
    }

    internal fun migrateArea(legacy: SharedPreferences, target: SharedPreferences, area: SettingsArea) {
        val pending = legacy.all.filterKeys { it in area.keys }
        if (pending.isEmpty()) return
        if (!target.getBoolean(KEY_MIGRATED, false)) {
            target.edit(commit = true) { pending.forEach { (key, value) -> putValue(key, value) } }
            val copied = target.all
            val mismatched = pending.keys.filter { copied[it] != pending[it] }
            if (mismatched.isNotEmpty()) {
                Timber.tag(TAG).w("Copy of %s not confirmed for %s; kept the old values", area.prefsName, mismatched)
                return
            }
            target.edit(commit = true) { putBoolean(KEY_MIGRATED, true) }
        }
        legacy.edit(commit = true) { pending.keys.forEach { remove(it) } }
    }

    private fun SharedPreferences.Editor.putValue(key: String, value: Any?) {
        when (value) {
            is Boolean -> putBoolean(key, value)
            is Int -> putInt(key, value)
            is Long -> putLong(key, value)
            is Float -> putFloat(key, value)
            is String -> putString(key, value)
            is Set<*> -> putStringSet(key, value.filterIsInstance<String>().toSet())
            else -> Unit
        }
    }
}
