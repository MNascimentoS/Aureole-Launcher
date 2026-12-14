package dev.mnascimentos.aureole.core.data.repository

import androidx.core.content.edit

private const val KEY_ANIMATIONS_DISABLED = "animations_disabled"

/** Settings › Behavior: the app shows every screen at its end, without animating; off by default (D-51). */
var SettingsRepository.isAnimationsDisabled: Boolean
    get() = prefs.getBoolean(KEY_ANIMATIONS_DISABLED, false)
    set(value) = prefs.edit { putBoolean(KEY_ANIMATIONS_DISABLED, value) }
