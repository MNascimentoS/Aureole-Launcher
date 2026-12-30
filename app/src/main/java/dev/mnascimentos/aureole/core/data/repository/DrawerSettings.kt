package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * The all apps drawer: what opens it, the alphabet scrubber, the home swipes and the settings button and search
 * bar inside it. It has its own preferences file; the keys came from the old settings file ([SettingsAreaMigration]).
 */
class DrawerSettings(private val context: Context) {

    internal val prefs: SharedPreferences
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var homeButtonOpensAllApps: Boolean
        get() = prefs.getBoolean(KEY_HOME_OPENS_ALL_APPS, true)
        set(value) = prefs.edit { putBoolean(KEY_HOME_OPENS_ALL_APPS, value) }

    var isAlphabetScrubberDisabled: Boolean
        get() = prefs.getBoolean(KEY_DISABLE_ALPHABET_SCRUBBER, false)
        set(value) = prefs.edit { putBoolean(KEY_DISABLE_ALPHABET_SCRUBBER, value) }

    /**
     * Settings › Behavior: with a finger on the alphabet the apps list keeps every app. Off by default: the list
     * shows only the apps of the letter under the finger.
     */
    var isAllAppsShownWhileScrubbing: Boolean
        get() = prefs.getBoolean(KEY_ALL_APPS_WHILE_SCRUBBING, false)
        set(value) = prefs.edit { putBoolean(KEY_ALL_APPS_WHILE_SCRUBBING, value) }

    /** Swiping down on the home opens the notification shade; off by default, also for updates. */
    var isSwipeDownNotificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_SWIPE_DOWN_NOTIFICATIONS, DEFAULT_SWIPE_DOWN_NOTIFICATIONS)
        set(value) = prefs.edit { putBoolean(KEY_SWIPE_DOWN_NOTIFICATIONS, value) }

    /** Swiping up on the home opens the all apps drawer; off by default, also for updates. */
    var isSwipeUpAllAppsEnabled: Boolean
        get() = prefs.getBoolean(KEY_SWIPE_UP_ALL_APPS, DEFAULT_SWIPE_UP_ALL_APPS)
        set(value) = prefs.edit { putBoolean(KEY_SWIPE_UP_ALL_APPS, value) }

    var showSettingsButtonInAllApps: Boolean
        get() = prefs.getBoolean(KEY_SHOW_SETTINGS_BUTTON_IN_ALL_APPS, true)
        set(value) = prefs.edit { putBoolean(KEY_SHOW_SETTINGS_BUTTON_IN_ALL_APPS, value) }

    var settingsButtonPosition: String
        get() = prefs.getString(KEY_SETTINGS_BUTTON_POSITION, DEFAULT_SETTINGS_BUTTON_POSITION)
            ?: DEFAULT_SETTINGS_BUTTON_POSITION
        set(value) = prefs.edit { putString(KEY_SETTINGS_BUTTON_POSITION, value) }

    var showSearchBarInAllApps: Boolean
        get() = prefs.getBoolean(KEY_SHOW_SEARCH_BAR_IN_ALL_APPS, true)
        set(value) = prefs.edit { putBoolean(KEY_SHOW_SEARCH_BAR_IN_ALL_APPS, value) }

    var searchIconPosition: String
        get() = prefs.getString(KEY_SEARCH_ICON_POSITION, DEFAULT_SEARCH_ICON_POSITION) ?: DEFAULT_SEARCH_ICON_POSITION
        set(value) = prefs.edit { putString(KEY_SEARCH_ICON_POSITION, value) }

    companion object {
        const val PREFS_NAME = "aureole_drawer_settings_prefs"
        const val DEFAULT_SWIPE_DOWN_NOTIFICATIONS = false
        const val DEFAULT_SWIPE_UP_ALL_APPS = false
        private const val DEFAULT_SETTINGS_BUTTON_POSITION = "Right"
        private const val DEFAULT_SEARCH_ICON_POSITION = "Left"
        private const val KEY_HOME_OPENS_ALL_APPS = "home_opens_all_apps"
        private const val KEY_DISABLE_ALPHABET_SCRUBBER = "disable_alphabet_scrubber"
        private const val KEY_ALL_APPS_WHILE_SCRUBBING = "all_apps_while_scrubbing"
        private const val KEY_SWIPE_DOWN_NOTIFICATIONS = "swipe_down_notifications"
        private const val KEY_SWIPE_UP_ALL_APPS = "swipe_up_all_apps"
        private const val KEY_SHOW_SETTINGS_BUTTON_IN_ALL_APPS = "show_settings_button_in_all_apps"
        private const val KEY_SETTINGS_BUTTON_POSITION = "settings_button_position"
        private const val KEY_SHOW_SEARCH_BAR_IN_ALL_APPS = "show_search_bar_in_all_apps"
        private const val KEY_SEARCH_ICON_POSITION = "search_icon_position"

        /** Every key this file took over from the old settings file. */
        internal val MIGRATED_KEYS: Set<String> = setOf(
            KEY_HOME_OPENS_ALL_APPS,
            KEY_DISABLE_ALPHABET_SCRUBBER,
            KEY_ALL_APPS_WHILE_SCRUBBING,
            KEY_SWIPE_DOWN_NOTIFICATIONS,
            KEY_SWIPE_UP_ALL_APPS,
            KEY_SHOW_SETTINGS_BUTTON_IN_ALL_APPS,
            KEY_SETTINGS_BUTTON_POSITION,
            KEY_SHOW_SEARCH_BAR_IN_ALL_APPS,
            KEY_SEARCH_ICON_POSITION
        )
    }
}
