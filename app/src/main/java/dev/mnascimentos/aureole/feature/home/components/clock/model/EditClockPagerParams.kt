package dev.mnascimentos.aureole.feature.home.components.clock.model

import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** The states the clock editor shows: the main one ([uiState]) and the clock being edited ([clockState]). */
class EditClockStates(val uiState: MainUiState, val clockState: ClockUiState)

/**
 * Data and callbacks shown by the pages of the clock editor: [states] what they show, [greeting] is the custom
 * message being typed, [isExpanded] whether the sheet is expanded, [nowMillis] the instant the format tiles preview
 * and [pickers] open the font and color pages inside the sheet.
 */
class EditClockPagerParams(
    val states: EditClockStates,
    val actions: HomeScreenActions,
    val isExpanded: Boolean,
    val greeting: EditClockGreeting,
    val nowMillis: Long = System.currentTimeMillis(),
    val pickers: EditClockPickerOpeners = EditClockPickerOpeners()
) {
    val uiState: MainUiState get() = states.uiState
    val clockState: ClockUiState get() = states.clockState
}

/** Opens the pages of the editor: [onFont] the "Clock font" page, [onColor] the color page of a role. */
class EditClockPickerOpeners(
    val onFont: () -> Unit = {},
    val onColor: (ComponentColorRole) -> Unit = {}
)

/** The custom message being typed in the editor ([text]) and what to do when it changes. */
class EditClockGreeting(val text: String, val onChange: (String) -> Unit)
