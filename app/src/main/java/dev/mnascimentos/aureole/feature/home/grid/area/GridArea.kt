package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.feature.home.components.quickbutton.QuickButtonLogic

/**
 * The grid area of the home: the layouts and their loads, the edit mode, the items added and taken off, the
 * scrolling groups and the quick buttons, all working with [deps].
 */
class GridArea(deps: GridAreaDeps) {
    /** The layouts read from disk and fitted to the measured grid. */
    val load = GridLoadLogic(deps)

    private val content = GridContentLogic(deps)

    /** The grid edit mode: enter, move, resize, cancel and save. */
    val edit = GridEditLogic(deps, content)

    /** The children of the scrolling groups. */
    val scrollViews = ScrollViewLogic(deps, content)

    /** Items added to and taken off the grid. */
    val items = GridItemLogic(deps, scrollViews, content)

    /** The quick buttons: their sheets, look and shortcuts. */
    val quickButton = QuickButtonLogic(deps)

    /** Items added from the widget hub, with their editor opened at once. */
    val newItems = NewGridItemLogic(deps, items, quickButton)
}
