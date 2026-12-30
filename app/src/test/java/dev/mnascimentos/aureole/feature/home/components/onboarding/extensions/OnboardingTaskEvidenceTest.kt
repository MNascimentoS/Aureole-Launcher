package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingTaskEvidenceTest {

    private val appsList = LauncherItemState(id = "list", type = LauncherItemType.APPS_LIST, showAllApps = false)
    private val container = LauncherItemState(id = "c", type = LauncherItemType.SHORTCUTS_CONTAINER)
    private val widgetList = LauncherItemState(id = "stack", type = LauncherItemType.WIDGET_LIST)

    @Test
    fun `when mapping tasks to grid items, should cover only the grid tasks`() {
        assertEquals(LauncherItemType.CLOCK, OnboardingTask.ADD_CLOCK.gridItemType)
        assertEquals(LauncherItemType.APPS_LIST, OnboardingTask.ADD_FAVORITE_APPS.gridItemType)
        assertEquals(LauncherItemType.SHORTCUTS_CONTAINER, OnboardingTask.FILL_CONTAINER.gridItemType)
        assertEquals(LauncherItemType.WIDGET_LIST, OnboardingTask.ADD_WIDGET.gridItemType)
        assertNull(OnboardingTask.CHOOSE_VISUAL.gridItemType)
    }

    @Test
    fun `when an editor or the edit mode is open, should count the task as in progress`() {
        val states = listOf(
            HomeAreas(MainUiState(isGridEditMode = true)),
            HomeAreas(clock = ClockUiState(showEditClockBottomSheet = true)),
            HomeAreas(groups = GroupsUiState(showFavoritePickerDialog = true)),
            HomeAreas(groups = GroupsUiState(isEditContainerDialogVisible = true)),
            HomeAreas(widgets = WidgetsUiState(showWidgetPicker = true)),
            HomeAreas(widgets = WidgetsUiState(pendingWidgetId = 3))
        )

        states.forEach { assertTrue(it.isTaskInProgress) }
        assertFalse(MainUiState().areas().isTaskInProgress)
        assertFalse(MainUiState(isGridEditMode = true).areas().isTaskEditorOpen)
    }

    @Test
    fun `when the widget task has the group editor open, should count the task as in progress`() {
        val widgetTask = OnboardingUiState(pendingTask = OnboardingTask.ADD_WIDGET)

        assertTrue(MainUiState(onboarding = widgetTask, editingGridItem = widgetList).areas().isTaskInProgress)
        assertFalse(MainUiState(onboarding = widgetTask).areas().isTaskInProgress)
        assertFalse(MainUiState(editingGridItem = widgetList).areas().isTaskInProgress)
    }

    @Test
    fun `when a clock is on the grid, should meet the clock task`() {
        val clock = LauncherItemState(id = "clock", type = LauncherItemType.CLOCK)

        assertTrue(MainUiState(gridItems = listOf(clock)).areas().meetsRequirement(OnboardingTask.ADD_CLOCK))
        assertFalse(MainUiState().areas().meetsRequirement(OnboardingTask.ADD_CLOCK))
    }

    @Test
    fun `when the home has new clocks and not the default one, should still meet the clock task`() {
        val first = LauncherItemState(id = "0b6f6c1e-uuid-a", type = LauncherItemType.CLOCK)
        val second = LauncherItemState(id = "0b6f6c1e-uuid-b", type = LauncherItemType.CLOCK)

        assertTrue(MainUiState(gridItems = listOf(first, second)).areas().meetsRequirement(OnboardingTask.ADD_CLOCK))
        assertTrue(
            MainUiState(gridItems = listOf(second, appsList)).areas().meetsRequirement(OnboardingTask.ADD_CLOCK)
        )
        assertFalse(MainUiState(gridItems = listOf(appsList)).areas().meetsRequirement(OnboardingTask.ADD_CLOCK))
    }

    @Test
    fun `when the apps list has its own or global favorites, should meet the favorites task`() {
        val withList = MainUiState(gridItems = listOf(appsList))
        val own = withList.areas(groups = GroupsUiState(containerFavorites = mapOf("list" to listOf("a"))))
        val legacyList = LauncherItemState(id = GridDefaults.APPS_LIST_ITEM_ID, type = LauncherItemType.APPS_LIST)
        val global = MainUiState(gridItems = listOf(legacyList))
            .areas(groups = GroupsUiState(favoriteAppPackages = listOf("a")))
        val newListNoInherit = withList.areas(groups = GroupsUiState(favoriteAppPackages = listOf("a")))
        val emptyOwn = withList.areas(
            groups = GroupsUiState(
                favoriteAppPackages = listOf("a"),
                containerFavorites = mapOf("list" to emptyList())
            )
        )
        val noList = MainUiState().areas(groups = GroupsUiState(favoriteAppPackages = listOf("a")))

        assertTrue(own.meetsRequirement(OnboardingTask.ADD_FAVORITE_APPS))
        assertTrue(global.meetsRequirement(OnboardingTask.ADD_FAVORITE_APPS))
        assertFalse(newListNoInherit.meetsRequirement(OnboardingTask.ADD_FAVORITE_APPS))
        assertFalse(emptyOwn.meetsRequirement(OnboardingTask.ADD_FAVORITE_APPS))
        assertFalse(noList.meetsRequirement(OnboardingTask.ADD_FAVORITE_APPS))
    }

    @Test
    fun `when the apps list shows every app without favorites, should not meet the favorites task`() {
        val showingAll = appsList.copy(showAllApps = true)
        val legacy = appsList.copy(showAllApps = null)
        val favorites = OnboardingTask.ADD_FAVORITE_APPS

        assertFalse(MainUiState(gridItems = listOf(showingAll)).areas().meetsRequirement(favorites))
        assertFalse(MainUiState(gridItems = listOf(legacy)).areas().meetsRequirement(favorites))
        assertFalse(MainUiState(gridItems = listOf(appsList)).areas().meetsRequirement(favorites))
    }

    @Test
    fun `when an apps list inside a scroll group has favorites, should meet the favorites task`() {
        val group = LauncherItemState(id = "group", type = LauncherItemType.SCROLL_VIEW, children = listOf(appsList))
        val withoutFavorites = MainUiState(gridItems = listOf(group))
        val withFavorites = withoutFavorites
            .areas(groups = GroupsUiState(containerFavorites = mapOf("list" to listOf("a"))))

        assertTrue(withFavorites.meetsRequirement(OnboardingTask.ADD_FAVORITE_APPS))
        assertFalse(withoutFavorites.areas().meetsRequirement(OnboardingTask.ADD_FAVORITE_APPS))
    }

    @Test
    fun `when the container editor saved the group with items, should meet the container task, else not`() {
        val saved = MainUiState(
            gridItems = listOf(container),
            onboarding = OnboardingUiState(pendingTask = OnboardingTask.FILL_CONTAINER, isPendingTaskSaved = true)
        )
        val unsaved = saved.copy(onboarding = saved.onboarding.copy(isPendingTaskSaved = false))

        assertTrue(saved.areas().meetsRequirement(OnboardingTask.FILL_CONTAINER))
        assertFalse(unsaved.areas().meetsRequirement(OnboardingTask.FILL_CONTAINER))
    }

    @Test
    fun `when a widget group holds a widget, on the grid or in a scroll group, should meet the widget task`() {
        val nestedList = LauncherItemState(id = "n", type = LauncherItemType.WIDGET_LIST)
        val nested = LauncherItemState(id = "s", type = LauncherItemType.SCROLL_VIEW, children = listOf(nestedList))
        val states = listOf(
            MainUiState(gridItems = listOf(widgetList))
                .areas(WidgetsUiState(widgetStacks = mapOf("stack" to listOf(2)))),
            MainUiState(gridItems = listOf(nested)).areas(WidgetsUiState(widgetStacks = mapOf("n" to listOf(7))))
        )

        states.forEach { assertTrue(it.meetsRequirement(OnboardingTask.ADD_WIDGET)) }
    }

    @Test
    fun `when the widget group is empty, should not meet the widget task`() {
        val state = MainUiState(gridItems = listOf(widgetList))
            .areas(WidgetsUiState(widgetStacks = mapOf("stack" to emptyList())))

        assertFalse(state.meetsRequirement(OnboardingTask.ADD_WIDGET))
        assertFalse(state.meetsRequirement(OnboardingTask.CHOOSE_VISUAL))
    }

    private fun MainUiState.areas(
        widgets: WidgetsUiState = WidgetsUiState(),
        groups: GroupsUiState = GroupsUiState()
    ) = HomeAreas(this, widgets = widgets, groups = groups)
}
