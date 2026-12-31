package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * The app groups, folders and favorites of the settings: whether groups show, how they look and where they sit,
 * the folder labels and the legacy favorites list. It has its own preferences file; the keys came from the old
 * settings file ([SettingsAreaMigration]).
 */
class GroupSettings(private val context: Context) {

    internal val prefs: SharedPreferences
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isContainerEnabled: Boolean
        get() = prefs.getBoolean(KEY_CONTAINER_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_CONTAINER_ENABLED, value) }

    var isContainerBackgroundEnabled: Boolean
        get() = prefs.getBoolean(KEY_CONTAINER_BACKGROUND_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_CONTAINER_BACKGROUND_ENABLED, value) }

    /** Whether the groups on no layout were already erased; restoring an older copy, which may have some, clears it. */
    var areLeftoverGroupsErased: Boolean
        get() = prefs.getBoolean(KEY_LEFTOVER_GROUPS_ERASED, false)
        set(value) = prefs.edit { putBoolean(KEY_LEFTOVER_GROUPS_ERASED, value) }

    var isContainerExpandCell: Boolean
        get() = prefs.getBoolean(KEY_CONTAINER_EXPAND_CELL, false)
        set(value) = prefs.edit { putBoolean(KEY_CONTAINER_EXPAND_CELL, value) }

    var showContainerAddFolderButton: Boolean
        get() = prefs.getBoolean(KEY_SHOW_CONTAINER_ADD_FOLDER_BUTTON, true)
        set(value) = prefs.edit { putBoolean(KEY_SHOW_CONTAINER_ADD_FOLDER_BUTTON, value) }

    var containerPosition: String
        get() = prefs.getString(KEY_CONTAINER_POSITION, DEFAULT_CONTAINER_POSITION) ?: DEFAULT_CONTAINER_POSITION
        set(value) = prefs.edit { putString(KEY_CONTAINER_POSITION, value) }

    var showFolderLabels: Boolean
        get() = prefs.getBoolean(KEY_SHOW_FOLDER_LABELS, false)
        set(value) = prefs.edit { putBoolean(KEY_SHOW_FOLDER_LABELS, value) }

    var favoriteAppPackages: List<String>
        get() {
            val saved = prefs.getString(KEY_FAVORITE_APPS, "") ?: ""
            return saved.split(",").filter { it.isNotBlank() }
        }
        set(value) = prefs.edit { putString(KEY_FAVORITE_APPS, value.joinToString(",")) }

    /**
     * Migration of the removed "show all apps on Home" switch: true once, when the user had turned it on, so the
     * caller clears the saved favorites (an empty favorites list now means "show all"). The old key is deleted, so
     * later calls return false. A switch that was never saved keeps the favorites: the Home never listed all apps.
     */
    fun consumeLegacyShowAllApps(): Boolean {
        val wasOn = prefs.getBoolean(KEY_LEGACY_SHOW_ALL_APPS_ON_HOME, false)
        if (prefs.contains(KEY_LEGACY_SHOW_ALL_APPS_ON_HOME)) prefs.edit { remove(KEY_LEGACY_SHOW_ALL_APPS_ON_HOME) }
        return wasOn
    }

    companion object {
        const val PREFS_NAME = "aureole_group_settings_prefs"
        private const val DEFAULT_CONTAINER_POSITION = "Center"
        private const val KEY_CONTAINER_ENABLED = "container_enabled"
        private const val KEY_CONTAINER_BACKGROUND_ENABLED = "container_background_enabled"
        private const val KEY_LEFTOVER_GROUPS_ERASED = "leftover_groups_erased"
        private const val KEY_CONTAINER_EXPAND_CELL = "container_expand_cell"
        private const val KEY_SHOW_CONTAINER_ADD_FOLDER_BUTTON = "show_container_add_folder_button"
        private const val KEY_CONTAINER_POSITION = "container_position"
        private const val KEY_SHOW_FOLDER_LABELS = "show_folder_labels"
        internal const val KEY_FAVORITE_APPS = "favorite_apps"
        private const val KEY_LEGACY_SHOW_ALL_APPS_ON_HOME = "show_all_apps_on_home"

        /** Every key this file took over from the old settings file. */
        internal val MIGRATED_KEYS: Set<String> = setOf(
            KEY_CONTAINER_ENABLED,
            KEY_CONTAINER_BACKGROUND_ENABLED,
            KEY_CONTAINER_EXPAND_CELL,
            KEY_SHOW_CONTAINER_ADD_FOLDER_BUTTON,
            KEY_CONTAINER_POSITION,
            KEY_SHOW_FOLDER_LABELS,
            KEY_FAVORITE_APPS,
            KEY_LEGACY_SHOW_ALL_APPS_ON_HOME,
            KEY_CONTAINER_TIPS_SEEN
        )
    }
}
