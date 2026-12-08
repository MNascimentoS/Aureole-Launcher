package dev.mnascimentos.aureole.feature.home.components.widgets

import android.app.Application
import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.data.repository.areSingleWidgetsMigrated
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.toggleWidgetStackDots
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.addWidgetId
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.cancelAddingWidgetGroup
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.removeWidgetId
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.removeWidgetWithUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.setWidgetFit
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.startAddingWidgetGroup
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetFit
import dev.mnascimentos.aureole.feature.home.components.widgets.model.isWidgetDotsEnabled
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.extensions.onUndo
import dev.mnascimentos.aureole.feature.home.grid.GridEngineUtils
import dev.mnascimentos.aureole.feature.home.grid.extensions.resizeOnHome
import dev.mnascimentos.aureole.feature.home.grid.extensions.saveGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.model.GridLimits
import dev.mnascimentos.aureole.feature.home.model.HomeRepositories
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * "Widgets" starts from the widget picker (widgets-refactor RF-02, D-03 A): the widget picked becomes a new group
 * with its dots off and its editor open; closing the picker adds nothing. The one-widget items of an older layout
 * become groups once, on the first start (RF-03, D-01 A).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class WidgetGroupFlowTest {

    private val context: Application = RuntimeEnvironment.getApplication()
    private val settingsRepository = SettingsRepository(context)
    private val widgetRepository = WidgetRepository(context)
    private val gridRepository = GridRepository(context)
    private val viewModels = mutableListOf<HomeViewModel>()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        settingsRepository.isLeftHandedMode = false
    }

    @After
    fun tearDown() {
        viewModels.forEach { runBlocking { it.viewModelScope.coroutineContext.job.cancelAndJoin() } }
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HomeViewModel = HomeViewModel(
        HomeRepositories(
            appRepository = AppRepository(context),
            widgetRepository = widgetRepository,
            settingsRepository = settingsRepository,
            folderRepository = FolderRepository(context),
            favoriteContainerRepository = FavoriteContainerRepository(context, settingsRepository),
            containerRepository = ContainerRepository(context),
            gridRepository = gridRepository,
            clockConfigRepository = ClockConfigRepository(context, gridRepository, settingsRepository)
        ),
        gridLoadDispatcher = UnconfinedTestDispatcher()
    ).also { viewModels += it }

    private fun emptyHome(): HomeViewModel = createViewModel().apply {
        updateUiState {
            it.copy(
                gridItems = emptyList(),
                portraitGridItems = emptyList(),
                gridLimits = GridLimits(GridEngineUtils.PORTRAIT_MAX_COLS, GridEngineUtils.PORTRAIT_MAX_ROWS)
            )
        }
    }

    @Test
    fun `picking a widget for Widgets makes a group with it, dots off and its editor open`() {
        val vm = emptyHome()

        vm.startAddingWidgetGroup()
        assertTrue(vm.uiState.value.showWidgetPicker)
        vm.addWidgetId(WIDGET)

        val state = vm.uiState.value
        val group = state.gridItems.single()
        assertEquals(LauncherItemType.WIDGET_LIST, group.type)
        assertEquals(listOf(WIDGET), state.widgetStacks[group.id])
        assertEquals(listOf(WIDGET), widgetRepository.getWidgetIdsForStack(group.id))
        assertEquals(false, state.widgetStackDots[widgetDotsKey(group.id, isLandscape = false)])
        assertEquals(false, state.widgetStackDots[widgetDotsKey(group.id, isLandscape = true)])
        assertFalse(widgetRepository.getWidgetDotsState(widgetDotsKey(group.id, isLandscape = false)))
        assertEquals(group.id, state.editingGridItem?.id)
        assertFalse(state.isAddingWidgetGroup)
    }

    @Test
    fun `closing the picker leaves no group on the home`() {
        val vm = emptyHome()

        vm.startAddingWidgetGroup()
        vm.cancelAddingWidgetGroup()

        assertTrue(vm.uiState.value.gridItems.isEmpty())
        assertFalse(vm.uiState.value.isAddingWidgetGroup)
    }

    @Test
    fun `a widget added from a group's editor goes to that group, not to a new one`() {
        val vm = emptyHome()
        val group = LauncherItemState(id = "g", type = LauncherItemType.WIDGET_LIST)
        vm.updateUiState { it.copy(gridItems = listOf(group), widgetStacks = mapOf("g" to listOf(1))) }

        vm.addWidgetId(WIDGET, targetStackId = "g")

        assertEquals(listOf(group), vm.uiState.value.gridItems)
        assertEquals(listOf(1, WIDGET), vm.uiState.value.widgetStacks["g"])
    }

    @Test
    fun `on the first start a saved single widget becomes a group in place, dots off, and only once`() {
        val single = LauncherItemState(
            id = "old",
            type = LauncherItemType.SINGLE_APP_WIDGET,
            col = 2,
            row = 4,
            colSpan = 10,
            rowSpan = 5,
            widgetId = WIDGET
        )
        gridRepository.saveGridItems(listOf(single), isLandscape = false)
        gridRepository.saveGridItems(listOf(single.copy(col = 6)), isLandscape = true)

        val vm = createViewModel()

        val portrait = gridRepository.getGridItems(isLandscape = false).single()
        assertEquals(single.copy(type = LauncherItemType.WIDGET_LIST, widgetId = null), portrait)
        assertEquals(LauncherItemType.WIDGET_LIST, gridRepository.getGridItems(isLandscape = true).single().type)
        assertEquals(LauncherItemType.WIDGET_LIST, vm.uiState.value.portraitGridItems.single().type)
        assertEquals(listOf(WIDGET), widgetRepository.getWidgetIdsForStack("old"))
        assertEquals(listOf(WIDGET), vm.uiState.value.widgetStacks["old"])
        assertEquals(false, vm.uiState.value.widgetStackDots[widgetDotsKey("old", isLandscape = false)])
        assertTrue(settingsRepository.areSingleWidgetsMigrated)

        // A layout saved later with the old type (a restore) is not migrated again.
        gridRepository.saveGridItems(listOf(single.copy(id = "late")), isLandscape = false)
        createViewModel()
        assertEquals(LauncherItemType.SINGLE_APP_WIDGET, gridRepository.getGridItems(isLandscape = false).single().type)
    }

    private fun HomeViewModel.dotsOn(groupId: String, isLandscape: Boolean = false): Boolean =
        uiState.value.widgetStackDots[widgetDotsKey(groupId, isLandscape)] ?: true

    @Test
    fun `the second widget turns the dots on and going back to one turns them off, in both orientations`() {
        val vm = emptyHome()
        vm.startAddingWidgetGroup()
        vm.addWidgetId(WIDGET)
        val groupId = vm.uiState.value.gridItems.single().id

        vm.addWidgetId(SECOND, targetStackId = groupId)
        assertTrue(vm.dotsOn(groupId))
        assertTrue(vm.dotsOn(groupId, isLandscape = true))
        assertTrue(widgetRepository.getWidgetDotsState(widgetDotsKey(groupId, isLandscape = false)))

        vm.removeWidgetId(SECOND, targetStackId = groupId)
        assertFalse(vm.dotsOn(groupId))
        assertFalse(vm.dotsOn(groupId, isLandscape = true))
    }

    @Test
    fun `the user's choice holds from two to three widgets and back, until the next turn`() {
        val vm = emptyHome()
        val group = LauncherItemState(id = "g", type = LauncherItemType.WIDGET_LIST)
        vm.updateUiState { it.copy(gridItems = listOf(group), widgetStacks = mapOf("g" to listOf(1, 2))) }
        vm.addWidgetId(SECOND, targetStackId = "g")
        assertTrue(vm.uiState.value.isWidgetDotsEnabled("g"))

        vm.toggleWidgetStackDots("g")
        vm.addWidgetId(THIRD, targetStackId = "g")
        vm.removeWidgetId(THIRD, targetStackId = "g")
        assertFalse(vm.uiState.value.isWidgetDotsEnabled("g"))
    }

    @Test
    fun `undoing the removal of the second widget puts the dots back as they were`() {
        val vm = emptyHome()
        val group = LauncherItemState(id = "g", type = LauncherItemType.WIDGET_LIST)
        vm.updateUiState {
            it.copy(
                gridItems = listOf(group),
                widgetStacks = mapOf("g" to listOf(1, 2)),
                onboarding = OnboardingUiState(stage = OnboardingStage.COMPLETED)
            )
        }

        vm.removeWidgetWithUndo(2, targetStackId = "g")
        assertFalse(vm.dotsOn("g"))
        vm.onUndo()

        assertEquals(listOf(1, 2), vm.uiState.value.widgetStacks["g"])
        assertTrue(vm.dotsOn("g"))
    }

    @Test
    fun `Resize on home closes the editor and opens the Layout mode on the group, and saving clears the focus`() {
        val vm = emptyHome()
        vm.startAddingWidgetGroup()
        vm.addWidgetId(WIDGET)
        val groupId = vm.uiState.value.gridItems.single().id
        vm.saveGridEditMode()

        vm.resizeOnHome(groupId)

        assertEquals(null, vm.uiState.value.editingGridItem)
        assertTrue(vm.uiState.value.isGridEditMode)
        assertEquals(groupId, vm.uiState.value.gridEditFocusId)
        vm.saveGridEditMode()
        assertEquals(null, vm.uiState.value.gridEditFocusId)
        assertFalse(vm.uiState.value.isGridEditMode)
    }

    @Test
    fun `each widget keeps its own fit, and removing one erases its fit, back with undo`() {
        val vm = emptyHome()
        val group = LauncherItemState(id = "g", type = LauncherItemType.WIDGET_LIST)
        vm.updateUiState {
            it.copy(
                gridItems = listOf(group),
                widgetStacks = mapOf("g" to listOf(1, 2)),
                onboarding = OnboardingUiState(stage = OnboardingStage.COMPLETED)
            )
        }

        vm.setWidgetFit(1, WidgetFit.FIT)
        assertEquals(WidgetFit.FIT, vm.uiState.value.widgetFits[1])
        assertEquals(null, vm.uiState.value.widgetFits[2])
        assertEquals("fit", widgetRepository.getWidgetFitKey(1))

        vm.removeWidgetWithUndo(1, targetStackId = "g")
        assertEquals(null, widgetRepository.getWidgetFitKey(1))
        vm.onUndo()
        assertEquals(WidgetFit.FIT, vm.uiState.value.widgetFits[1])
        assertEquals("fit", widgetRepository.getWidgetFitKey(1))
    }

    private companion object {
        const val SECOND = 78
        const val THIRD = 79
        const val WIDGET = 77
    }
}
