package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.clock.model.withCardColorPicked
import dev.mnascimentos.aureole.feature.home.components.clock.model.withCardFillPicked
import dev.mnascimentos.aureole.feature.home.components.clock.model.withTextColorPicked
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.placeNewGridItem

// The clock actions of the home, passed on to the clock area (`ClockAreaLogic`).

/** Opens the clock editor for the clock [clockId] of the grid; null edits the clock look of the settings. */
fun HomeViewModel.openEditClockBottomSheet(clockId: String? = null) = clock.openEditor(clockId)

/** Closes the clock editor; when the look changed, offers an "Undo" that puts back the look it opened with. */
fun HomeViewModel.closeEditClockBottomSheet() = clock.closeEditor()

/** Hides the editor's onboarding notice for good: the user tapped "Got it". */
fun HomeViewModel.dismissClockSaveHint() = clock.dismissSaveHint()

/** Puts the factory look back on the clock being edited only; with no clock id, on the settings clock look. */
fun HomeViewModel.resetClockSettings() = clock.resetClockSettings()

/** Keeps in memory the size the clock [clockId] has on the home (null: the list header), for the editor preview. */
fun HomeViewModel.recordClockSize(clockId: String?, size: DpSize) = clock.recordClockSize(clockId, size)

/**
 * Customize › Add clock: places a new clock (a fresh UUID, even if the home has clocks) at the layout's clock spot
 * when it is free, else in the largest free slot, and leaves the grid in edit mode, as before. Placing it gives it
 * its own copy of the default look, so it does not follow later changes of that default. Returns the id of the new
 * clock, or null when the grid had no room for it.
 */
fun HomeViewModel.addClock(): String? = placeNewGridItem(LauncherItemType.CLOCK, alwaysNewId = true)

/** Picks the text color; null is "Theme default". */
fun HomeViewModel.updateClockTextColor(color: ThemeColorRef?) = clock.editClock { it.withTextColorPicked(color) }

/** Picks the card color; null is "None", no card. */
fun HomeViewModel.updateClockBackgroundColor(color: ThemeColorRef?) =
    clock.editClock { it.withCardColorPicked(color) }

/** Picks what fills the card (a `ClockCardFill` key). */
fun HomeViewModel.updateClockCardFill(fill: String) = clock.editClock { it.withCardFillPicked(fill) }
