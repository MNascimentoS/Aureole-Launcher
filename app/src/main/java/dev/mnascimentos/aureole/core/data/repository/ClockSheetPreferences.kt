package dev.mnascimentos.aureole.core.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.model.CLOCK_CARD_THEME_REF
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.model.migratedClockCardRef

private const val KEY_CLOCK_SAVE_HINT_DISMISSED = "clock_save_hint_dismissed"

/** Text size of the settings clock look (a `ClockTextSize` key); cleared by `resetClockSettings`. */
private const val KEY_CLOCK_TEXT_SIZE = "clock_text_size"

/** Card fill of the settings clock look (a `ClockCardFill` key); cleared by `resetClockSettings`. */
private const val KEY_CLOCK_CARD_FILL = "clock_card_fill"

/** The removed card switch of the settings clock look: read once by [migrateClockCard], then deleted. */
private const val KEY_LEGACY_CLOCK_BACKGROUND_ENABLED = "clock_background_enabled"
private const val KEY_CLOCK_BACKGROUND_COLOR = "clock_background_color"
private const val KEY_CLOCK_BACKGROUND_COLOR_REF = "clock_background_color_ref"

/** The clock editor keys of the settings clock look, moved with the rest of [ClockSettings]. */
internal val CLOCK_SHEET_KEYS: Set<String> = setOf(
    KEY_CLOCK_SAVE_HINT_DISMISSED,
    KEY_CLOCK_TEXT_SIZE,
    KEY_CLOCK_CARD_FILL,
    KEY_LEGACY_CLOCK_BACKGROUND_ENABLED
)

/**
 * Whether the user tapped "Got it" on the onboarding notice of the clock editor ("Drag down to close · everything
 * you change here is already saved"). Once true the notice never shows again.
 */
var ClockSettings.isClockSaveHintDismissed: Boolean
    get() = prefs.getBoolean(KEY_CLOCK_SAVE_HINT_DISMISSED, false)
    set(value) = prefs.edit { putBoolean(KEY_CLOCK_SAVE_HINT_DISMISSED, value) }

/**
 * Text size of the settings clock look, the size a new clock starts with: a `ClockTextSize`
 * key, Medium until one is picked.
 */
var ClockSettings.clockTextSize: String
    get() = prefs.getString(KEY_CLOCK_TEXT_SIZE, ClockConfig.DEFAULT_TEXT_SIZE) ?: ClockConfig.DEFAULT_TEXT_SIZE
    set(value) = prefs.edit { putString(KEY_CLOCK_TEXT_SIZE, value) }

/** Card fill of the settings clock look, the one a new clock starts with: a `ClockCardFill` key. */
var ClockSettings.clockCardFill: String
    get() = prefs.getString(KEY_CLOCK_CARD_FILL, ClockConfig.DEFAULT_CARD_FILL) ?: ClockConfig.DEFAULT_CARD_FILL
    set(value) = prefs.edit { putString(KEY_CLOCK_CARD_FILL, value) }

/** Drops the card (color and fill) and the text size of the settings clock look; part of `resetClockSettings`. */
internal fun SharedPreferences.Editor.removeClockCardAndSize() {
    remove(KEY_LEGACY_CLOCK_BACKGROUND_ENABLED)
    remove(KEY_CLOCK_BACKGROUND_COLOR)
    remove(KEY_CLOCK_BACKGROUND_COLOR_REF)
    remove(KEY_CLOCK_CARD_FILL)
    remove(KEY_CLOCK_TEXT_SIZE)
}

/** The settings preferences, with the old card switch already folded into the card color ([migrateClockCard]). */
internal fun ClockSettings.clockCardPrefs(): SharedPreferences {
    migrateClockCard()
    return prefs
}

/**
 * One-time migration of the removed "Show background card" switch of the settings clock look: off becomes
 * no card color ("None"), on keeps its color or takes the theme card ([migratedClockCardRef]). The switch key is
 * deleted, so this runs once and the key is never written again.
 */
internal fun ClockSettings.migrateClockCard() {
    val settings = prefs
    if (!settings.contains(KEY_LEGACY_CLOCK_BACKGROUND_ENABLED)) return
    val ref = migratedClockCardRef(
        isEnabled = settings.getBoolean(KEY_LEGACY_CLOCK_BACKGROUND_ENABLED, false),
        legacyArgb = settings.getInt(KEY_CLOCK_BACKGROUND_COLOR, 0),
        refJson = settings.getString(KEY_CLOCK_BACKGROUND_COLOR_REF, null)
    )
    settings.edit {
        remove(KEY_LEGACY_CLOCK_BACKGROUND_ENABLED)
        putInt(KEY_CLOCK_BACKGROUND_COLOR, 0)
        if (ref == null) remove(KEY_CLOCK_BACKGROUND_COLOR_REF) else putString(KEY_CLOCK_BACKGROUND_COLOR_REF, ref)
    }
}

/** Gives the settings clock look the theme card ([CLOCK_CARD_THEME_REF]) or none; a card it has keeps its color. */
internal fun ClockSettings.setClockCard(hasCard: Boolean) {
    if (hasCard == isClockBackgroundEnabled) return
    clockBackgroundColor = 0
    clockBackgroundColorRef = if (hasCard) CLOCK_CARD_THEME_REF.toJson() else null
}
