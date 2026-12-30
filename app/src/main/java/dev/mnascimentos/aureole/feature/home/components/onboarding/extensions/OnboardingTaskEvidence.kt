package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.favoritesOf
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** The home item a checklist task places and edits; null for tasks that do not touch the grid. */
val OnboardingTask.gridItemType: LauncherItemType?
    get() = when (this) {
        OnboardingTask.ADD_CLOCK -> LauncherItemType.CLOCK
        OnboardingTask.ADD_FAVORITE_APPS -> LauncherItemType.APPS_LIST
        OnboardingTask.FILL_CONTAINER -> LauncherItemType.SHORTCUTS_CONTAINER
        OnboardingTask.ADD_WIDGET -> LauncherItemType.WIDGET_LIST
        else -> null
    }

/** The item [task] worked on, outlined in the peek: the one it created, else the first home item of its type. */
internal fun MainUiState.taskItemId(task: OnboardingTask): String? {
    val type = task.gridItemType
    return onboarding.createdItemId ?: type?.let { wanted -> gridItems.firstOrNull { it.safeType == wanted }?.id }
}

/** Tasks judged when their own screen or the grid edit mode closes: the item tasks and the layout step. */
internal val OnboardingTask.isJudgedOnSave: Boolean
    get() = gridItemType != null || this == OnboardingTask.ADJUST_LAYOUT

/** An editor a grid task opens is on screen, including the widget bind/configure screens. */
internal val HomeAreas.isTaskEditorOpen: Boolean
    get() = isAreaTaskEditorOpen || main.isGridTaskEditorOpen

/**
 * The task editors kept outside the main state: the clock editor, the widget picker, bind or configure screen, the
 * favorites picker and the group editor.
 */
internal val HomeAreas.isAreaTaskEditorOpen: Boolean
    get() = clock.showEditClockBottomSheet ||
        widgets.showWidgetPicker ||
        widgets.pendingWidgetId != -1 ||
        groups.showFavoritePickerDialog ||
        groups.isEditContainerDialogVisible

/** The task editor of the main state: the widget group editor ("Widget group" screen) opened by the widget task. */
internal val MainUiState.isGridTaskEditorOpen: Boolean
    get() = onboarding.pendingTask == OnboardingTask.ADD_WIDGET && editingGridItem != null

/** The task's editor or the grid edit mode is still open: the user has not saved yet. */
internal val HomeAreas.isTaskInProgress: Boolean
    get() = main.isGridEditMode || isTaskEditorOpen

/**
 * Whether the home shows what [task] asks for once its screen closed: a clock, an apps list with at least one
 * favorite ("show all apps" alone does not count), a widget in the stack. The container task has its own
 * confirmation: the editor saved it with at least one item, so an empty group leaves the task pending.
 */
internal fun HomeAreas.meetsRequirement(task: OnboardingTask): Boolean = when (task) {
    OnboardingTask.ADD_CLOCK -> main.gridItems.any { it.safeType == LauncherItemType.CLOCK }
    OnboardingTask.ADD_FAVORITE_APPS -> main.gridItems.any { groups.hasAppsListWithFavorites(it) }
    OnboardingTask.ADD_WIDGET -> main.gridItems.any { widgets.hasWidget(it) }
    OnboardingTask.FILL_CONTAINER -> main.onboarding.isPendingTaskSaved
    OnboardingTask.ADJUST_LAYOUT -> true
    else -> false
}

/** Same lookup as the home's favorites list: the list's own favorites, else the global ones for the legacy list. */
internal fun GroupsUiState.hasFavorites(item: LauncherItemState): Boolean =
    favoritesOf(item.id).isNotEmpty()

/** An apps list with at least one favorite, on the home or inside a scroll group. */
private fun GroupsUiState.hasAppsListWithFavorites(item: LauncherItemState): Boolean =
    (item.safeType == LauncherItemType.APPS_LIST && hasFavorites(item)) ||
        item.safeChildren.any { hasAppsListWithFavorites(it) }

private fun WidgetsUiState.hasWidget(item: LauncherItemState): Boolean {
    val hasStackedWidget = item.safeType == LauncherItemType.WIDGET_LIST && !widgetStacks[item.id].isNullOrEmpty()
    return hasStackedWidget || item.safeChildren.any { hasWidget(it) }
}
