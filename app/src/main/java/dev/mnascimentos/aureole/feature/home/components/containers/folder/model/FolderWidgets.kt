package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState

/** Widgets of this folder with [widgetId] last; unchanged when it is already there. */
fun AppFolder.withWidget(widgetId: Int): AppFolder =
    if (widgetId in widgetIds) this else copy(widgetIds = widgetIds + widgetId)

/** Widgets of this folder without [widgetId]. */
fun AppFolder.withoutWidget(widgetId: Int): AppFolder = copy(widgetIds = widgetIds - widgetId)

/**
 * Only folders of an app & folder group take widgets: a folder without a group (made in the settings) opens
 * nowhere that could show them.
 */
val AppFolder.canHoldWidgets: Boolean
    get() = panelId != null

/** The widget picker opened for the folder [folderId]: the next widget bound goes into that folder. */
fun WidgetsUiState.pickingWidgetFor(folderId: String): WidgetsUiState = copy(
    targetWidgetFolderId = folderId,
    isAddingWidgetGroup = false,
    targetWidgetStackId = null,
    showWidgetPicker = true
)

/**
 * The widget picker closed. A widget still being bound or configured ([WidgetsUiState.pendingWidgetId]) keeps its
 * folder; otherwise nothing was picked and the folder stops waiting.
 */
fun WidgetsUiState.afterWidgetPickerClosed(): WidgetsUiState = copy(
    showWidgetPicker = false,
    targetWidgetFolderId = if (pendingWidgetId != NO_PENDING_WIDGET) targetWidgetFolderId else null
)

/** [ids] queued for the widget host to delete, once each. */
fun WidgetsUiState.releasingWidgets(ids: List<Int>): WidgetsUiState =
    if (ids.isEmpty()) this else copy(widgetIdsToRelease = (widgetIdsToRelease + ids).distinct())

/** The host deleted [ids]: they leave the queue. */
fun WidgetsUiState.widgetsReleased(ids: List<Int>): WidgetsUiState =
    copy(widgetIdsToRelease = widgetIdsToRelease - ids.toSet())

/** The widget [widgetId] was picked for the folder still being created: it waits in its draft. */
fun WidgetsUiState.withNewFolderWidget(widgetId: Int): WidgetsUiState =
    if (widgetId in newFolderWidgetIds) this else copy(newFolderWidgetIds = newFolderWidgetIds + widgetId)

/** The ✕ of a widget of the folder still being created: it leaves the draft and its host id goes at once. */
fun WidgetsUiState.withoutNewFolderWidget(widgetId: Int): WidgetsUiState =
    if (widgetId !in newFolderWidgetIds) {
        this
    } else {
        copy(newFolderWidgetIds = newFolderWidgetIds - widgetId).releasingWidgets(listOf(widgetId))
    }

/** The folder being created now holds [widgetIds]: they leave the draft without being let go. */
fun WidgetsUiState.newFolderWidgetsTaken(widgetIds: List<Int>): WidgetsUiState =
    copy(newFolderWidgetIds = newFolderWidgetIds - widgetIds.toSet())

/** The sheet that creates a folder closed without creating it: every widget of its draft is let go. */
fun WidgetsUiState.discardingNewFolderWidgets(): WidgetsUiState =
    releasingWidgets(newFolderWidgetIds).copy(newFolderWidgetIds = emptyList())

private const val NO_PENDING_WIDGET = -1
