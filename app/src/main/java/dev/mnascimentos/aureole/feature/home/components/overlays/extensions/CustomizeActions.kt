package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions

/** Runs what tapping [item] in the "Add to home" grid does; the caller closes the sheet afterwards. */
fun HomeScreenActions.addCustomizeItem(item: CustomizeAddItem) {
    when (item) {
        CustomizeAddItem.CLOCK -> onAddClock()
        CustomizeAddItem.APPS_LIST -> onAddAppsList()
        CustomizeAddItem.SETTINGS -> onSettingsClick()
        // The widget picker first: the group is born with the widget picked (widgets-refactor RF-02, D-03 A).
        CustomizeAddItem.WIDGETS -> onAddWidgetGroup()
        CustomizeAddItem.SCROLL_GROUP -> onAddGridItem(item.type ?: return, null, ScrollOrientation.VERTICAL)
        else -> onAddGridItem(item.type ?: return, null, null)
    }
}
