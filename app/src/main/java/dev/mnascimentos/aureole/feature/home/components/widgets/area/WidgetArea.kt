package dev.mnascimentos.aureole.feature.home.components.widgets.area

import dev.mnascimentos.aureole.core.data.repository.WidgetMigrationFlags
import dev.mnascimentos.aureole.core.data.repository.WidgetStackStorage
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeUndoOffers
import kotlinx.coroutines.CoroutineScope

/**
 * The widget area of the home: the widget groups and the widget row, their dots, the widget picker and popup, and
 * the widget ids let go once nothing shows them. It changes the areas of [holder], saves through [storage] and
 * [flags], asks the other areas through [links], offers its undos through [undo] and runs its reads in [scope].
 */
class WidgetArea(
    holder: HomeAreasHolder,
    storage: WidgetStackStorage,
    flags: WidgetMigrationFlags,
    links: WidgetAreaLinks,
    undo: HomeUndoOffers,
    scope: CoroutineScope,
) {
    /** The dots of each group, portrait and landscape. */
    val dots = WidgetDotsLogic(holder, storage)

    /** The widget ids kept while an "Undo" lasts and let go once nothing shows them. */
    val release = WidgetReleaseLogic(holder, storage, dots, links, undo, scope)

    /** The widgets of each group: add, remove and reorder, with their undos. */
    val stacks = WidgetStackLogic(holder, storage, dots, release, undo)

    /** New "Widgets" groups, born from the widget picked. */
    val groups = WidgetGroupLogic(holder, storage, stacks, release, links)

    /** The saved groups read on start, with the one-time migrations. */
    val load = WidgetLoadLogic(holder, storage, flags, dots, release, links)

    /** The widget popup, resize dialog, picker and the sheet of a group. */
    val dialogs = WidgetDialogLogic(holder)
}
