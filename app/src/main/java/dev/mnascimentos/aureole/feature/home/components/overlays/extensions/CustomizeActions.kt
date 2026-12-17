package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAdjustItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizePage
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions

/**
 * Runs what adding [item] from the Widget hub does; the caller closes the screen and the sheet afterwards. Each item
 * enters the home with its editor open (hub-widgets RF-19 to RF-25): the clock its "Customize clock" sheet, the apps
 * list its favorites picker, "App widgets" the widget picker, each group its editor and the quick button its settings.
 */
fun HomeScreenActions.addCustomizeItem(item: CustomizeAddItem) {
    when (item) {
        CustomizeAddItem.CLOCK -> onAddClock()
        CustomizeAddItem.APPS_LIST -> onAddAppsList()
        // The widget picker first: the group is born with the widget picked (widgets-refactor RF-02, D-03 A).
        CustomizeAddItem.WIDGETS -> onAddWidgetGroup()
        CustomizeAddItem.SCROLL_GROUP -> onAddGridItemAndEdit(item.type, ScrollOrientation.VERTICAL)
        CustomizeAddItem.QUICK_BUTTON -> onAddGridItemAndEdit(item.type, null)
        // A group of apps and folders opens its own editor as it is placed (grupo-apps-pastas RF-A4).
        CustomizeAddItem.CONTAINER -> onAddGridItem(item.type, null, null)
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
