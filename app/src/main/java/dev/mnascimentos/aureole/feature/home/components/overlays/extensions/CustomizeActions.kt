package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAdjustItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizePage
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions

/**
 * Runs what adding [item] from the "Add widgets" screen does; the caller closes the screen and the sheet afterwards.
 */
fun HomeScreenActions.addCustomizeItem(item: CustomizeAddItem) {
    when (item) {
        CustomizeAddItem.CLOCK -> onAddClock()
        CustomizeAddItem.APPS_LIST -> onAddAppsList()
        // The widget picker first: the group is born with the widget picked (widgets-refactor RF-02, D-03 A).
        CustomizeAddItem.WIDGETS -> onAddWidgetGroup()
        CustomizeAddItem.SCROLL_GROUP -> onAddGridItem(item.type, null, ScrollOrientation.VERTICAL)
        CustomizeAddItem.CONTAINER, CustomizeAddItem.QUICK_BUTTON -> onAddGridItem(item.type, null, null)
    }
}

/**
 * Runs what tapping [row] of the Customize sheet does (RF-01): Layout enters the grid edit mode and closes the sheet
 * through [onHide]; Appearance, Behavior and "Add widgets to home" open their page; Settings opens the Aureole settings
 * over the sheet ([onOpenSettings], D-54).
 */
fun HomeScreenActions.openCustomizeRow(
    row: CustomizeAdjustItem,
    onOpenPage: (CustomizePage) -> Unit,
    onHide: () -> Unit,
    onOpenSettings: () -> Unit
) {
    when (row) {
        CustomizeAdjustItem.LAYOUT -> {
            onEnterGridEditMode()
            onHide()
        }
        CustomizeAdjustItem.APPEARANCE -> onOpenPage(CustomizePage.APPEARANCE)
        CustomizeAdjustItem.BEHAVIOR -> onOpenPage(CustomizePage.BEHAVIOR)
        CustomizeAdjustItem.ADD_WIDGETS -> onOpenPage(CustomizePage.ADD_WIDGETS)
        CustomizeAdjustItem.SETTINGS -> onOpenSettings()
    }
}
