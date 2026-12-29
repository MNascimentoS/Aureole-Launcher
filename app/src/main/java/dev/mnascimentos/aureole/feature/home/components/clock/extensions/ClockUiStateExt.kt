package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import dev.mnascimentos.aureole.composable.clock.model.ClockHeaderConfig
import dev.mnascimentos.aureole.composable.sheets.model.fontPickerKeys
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState

/** The look of a clock with no config of its own: the clock fields of the state, read from the settings. */
fun ClockUiState.defaultClockConfig(): ClockConfig = ClockConfig(
    style = clockStyle,
    customGreeting = clockCustomGreeting,
    message = clockMessage,
    alignment = clockAlignment,
    fontFamily = clockFontFamily,
    timeFormat = clockTimeFormat,
    dateFormat = clockDateFormat,
    textColor = clockTextColor,
    backgroundColor = clockBackgroundColor,
    textColorRef = clockTextColorRef,
    backgroundColorRef = clockBackgroundColorRef,
    isFontBold = clockFontBold,
    textSize = clockTextSize,
    cardFill = clockCardFill
)

/** Whether the clock look of the state has a card: it has a card color (null is "None"). */
val ClockUiState.isClockBackgroundEnabled: Boolean
    get() = clockBackgroundColorRef != null || clockBackgroundColor != 0

/** The look of the clock [itemId]: its own config, or the [defaultClockConfig] when it has none (or no id). */
fun ClockUiState.clockConfigOf(itemId: String?): ClockConfig =
    itemId?.let { clockConfigs[it] } ?: defaultClockConfig()

/** The look of the clock the clock editor is changing. */
val ClockUiState.editingClockConfig: ClockConfig
    get() = clockConfigOf(editingClockId)

/** [this] state with its clock fields set to [config]. */
fun ClockUiState.withClockFields(config: ClockConfig): ClockUiState = copy(
    clockStyle = config.style,
    clockCustomGreeting = config.customGreeting,
    clockMessage = config.message,
    clockAlignment = config.alignment,
    clockFontFamily = config.fontFamily,
    clockTimeFormat = config.timeFormat,
    clockDateFormat = config.dateFormat,
    clockTextColor = config.textColor,
    clockBackgroundColor = config.backgroundColor,
    clockTextColorRef = config.textColorRef,
    clockBackgroundColorRef = config.backgroundColorRef,
    clockFontBold = config.isFontBold,
    clockTextSize = config.textSize,
    clockCardFill = config.cardFill
)

/**
 * The state the clock editor shows: its clock fields hold the look of the clock being edited, so every control
 * of the editor reads that clock without knowing its id.
 */
fun ClockUiState.forClockEditor(): ClockUiState = withClockFields(editingClockConfig)

/** Every field of [this] config as an override of the clock header. */
fun ClockConfig.toHeaderConfig(): ClockHeaderConfig = ClockHeaderConfig(
    style = style,
    customGreeting = customGreeting,
    message = message,
    alignment = alignment,
    fontFamily = fontFamily,
    timeFormat = timeFormat,
    dateFormat = dateFormat,
    textColor = textColor,
    backgroundColor = backgroundColor,
    textColorRef = textColorRef,
    backgroundColorRef = backgroundColorRef,
    isBackgroundEnabled = isBackgroundEnabled,
    isFontBold = isFontBold,
    textSize = textSize,
    cardFill = cardFill
)

/**
 * [this] state once per font the "Clock font" page lists ("Launcher font" first, then the catalog), with everything
 * else that sets its height as it is: size, weight and layout. The clock editor measures the preview in each of them
 * to keep the room of the tallest above the expanded sheet. They have no card (and are measured with no glass):
 * neither changes the height, and these clocks are only measured, never drawn.
 */
fun ClockUiState.inEveryClockFont(): List<ClockUiState> {
    val bare = copy(clockBackgroundColor = 0, clockBackgroundColorRef = null)
    return fontPickerKeys(withLauncherFont = true).map { bare.copy(clockFontFamily = it) }
}
