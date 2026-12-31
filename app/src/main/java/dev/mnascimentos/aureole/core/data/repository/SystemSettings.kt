package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * The system side of the settings: left-handed mode, the in-app update and the last version whose notes were
 * seen. It has its own preferences file; the keys came from the old settings file ([SettingsAreaMigration]).
 */
class SystemSettings(private val context: Context) : ReleaseNotesStorage {

    internal val prefs: SharedPreferences
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isLeftHandedMode: Boolean
        get() = prefs.getBoolean(KEY_LEFT_HANDED_MODE, false)
        set(value) = prefs.edit { putBoolean(KEY_LEFT_HANDED_MODE, value) }

    var isInAppUpdateEnabled: Boolean
        get() = prefs.getBoolean(KEY_IN_APP_UPDATE_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_IN_APP_UPDATE_ENABLED, value) }

    override var lastSeenVersionCode: Int
        get() = prefs.getInt(KEY_LAST_SEEN_VERSION_CODE, 0)
        set(value) = prefs.edit { putInt(KEY_LAST_SEEN_VERSION_CODE, value) }

    /** "x.y.z" of the last release note seen (opened on its own or skipped); null before any. */
    override var lastSeenReleaseNotesVersion: String?
        get() = prefs.getString(KEY_LAST_SEEN_RELEASE_NOTES_VERSION, null)
        set(value) = prefs.edit { putString(KEY_LAST_SEEN_RELEASE_NOTES_VERSION, value) }

    companion object {
        const val PREFS_NAME = "aureole_system_settings_prefs"
        private const val KEY_LEFT_HANDED_MODE = "left_handed_mode"
        private const val KEY_IN_APP_UPDATE_ENABLED = "in_app_update_enabled"
        internal const val KEY_LAST_SEEN_VERSION_CODE = "last_seen_version_code"
        internal const val KEY_LAST_SEEN_RELEASE_NOTES_VERSION = "last_seen_release_notes_version"

        /** Every key this file took over from the old settings file. */
        internal val MIGRATED_KEYS: Set<String> = setOf(
            KEY_LEFT_HANDED_MODE,
            KEY_IN_APP_UPDATE_ENABLED,
            KEY_LAST_SEEN_VERSION_CODE
        )
    }
}
