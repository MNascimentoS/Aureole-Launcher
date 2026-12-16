package dev.mnascimentos.aureole.core.data.repository

import androidx.core.content.edit

private const val KEY_ALL_APPS_WHILE_SCRUBBING = "all_apps_while_scrubbing"

/**
 * Settings › Behavior: with a finger on the alphabet the apps list keeps every app. Off by default: the list
 * shows only the apps of the letter under the finger.
 */
var SettingsRepository.isAllAppsShownWhileScrubbing: Boolean
    get() = prefs.getBoolean(KEY_ALL_APPS_WHILE_SCRUBBING, false)
    set(value) = prefs.edit { putBoolean(KEY_ALL_APPS_WHILE_SCRUBBING, value) }
