package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.feature.home.model.MainUiState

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
fun MainUiState.pickingWidgetFor(folderId: String): MainUiState = copy(
    targetWidgetFolderId = folderId,
    isAddingWidgetGroup = false,
    targetWidgetStackId = null,
    showWidgetPicker = true
)

/**
 * The widget picker closed. A widget still being bound or configured ([MainUiState.pendingWidgetId]) keeps its
 * folder; otherwise nothing was picked and the folder stops waiting.
 */
fun MainUiState.afterWidgetPickerClosed(): MainUiState = copy(
    showWidgetPicker = false,
    targetWidgetFolderId = if (pendingWidgetId != NO_PENDING_WIDGET) targetWidgetFolderId else null
)

/** [ids] queued for the widget host to delete, once each. */
fun MainUiState.releasingWidgets(ids: List<Int>): MainUiState =
    if (ids.isEmpty()) this else copy(widgetIdsToRelease = (widgetIdsToRelease + ids).distinct())

/** The host deleted [ids]: they leave the queue. */
fun MainUiState.widgetsReleased(ids: List<Int>): MainUiState =
    copy(widgetIdsToRelease = widgetIdsToRelease - ids.toSet())

private const val NO_PENDING_WIDGET = -1
