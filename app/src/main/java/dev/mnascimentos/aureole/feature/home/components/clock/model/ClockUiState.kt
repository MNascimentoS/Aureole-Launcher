package dev.mnascimentos.aureole.feature.home.components.clock.model

import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository

/**
 * The clock area of the home: the look of the settings clock (the clock fields, also the look of a clock with no
 * config of its own), the look of each clock on the grid and the clock editor.
 */
data class ClockUiState(
    val clockStyle: String = SettingsRepository.DEFAULT_CLOCK_STYLE,
    val clockCustomGreeting: String = "",
    val clockMessage: String = ClockConfig.DEFAULT_MESSAGE,
    val clockAlignment: String = SettingsRepository.DEFAULT_CLOCK_ALIGNMENT,
    val clockFontFamily: String = SettingsRepository.DEFAULT_CLOCK_FONT_FAMILY,
    val clockFontBold: Boolean = SettingsRepository.DEFAULT_CLOCK_FONT_BOLD,
    val clockTextSize: String = ClockConfig.DEFAULT_TEXT_SIZE,
    val clockTimeFormat: String = SettingsRepository.DEFAULT_CLOCK_TIME_FORMAT,
    val clockDateFormat: String = SettingsRepository.DEFAULT_CLOCK_DATE_FORMAT,
    val clockTextColor: Int = 0,
    val clockBackgroundColor: Int = 0,
    val clockTextColorRef: String? = null,
    val clockBackgroundColorRef: String? = null,
    /** A `ClockCardFill` key: glass, solid or as the launcher. */
    val clockCardFill: String = ClockConfig.DEFAULT_CARD_FILL,
    /** The look of each clock on the grid by item id; a clock missing here uses the clock fields above. */
    val clockConfigs: Map<String, ClockConfig> = emptyMap(),
    /**
     * Size each clock has on the home, by `clockSizeKey` (grid item id, or the list header), measured and kept in
     * memory only: the editor preview draws the clock at that size.
     */
    val clockSizes: Map<String, DpSize> = emptyMap(),
    val showEditClockBottomSheet: Boolean = false,
    /** The grid item id of the clock the clock editor changes; null edits the clock fields above (the default). */
    val editingClockId: String? = null,
    /** The look the edited clock had when the editor opened: closing with another look offers an undo. */
    val editingClockSnapshot: ClockConfig? = null,
    /** The user tapped "Got it" on the editor's onboarding notice; it never shows again. */
    val isClockSaveHintDismissed: Boolean = false
)
