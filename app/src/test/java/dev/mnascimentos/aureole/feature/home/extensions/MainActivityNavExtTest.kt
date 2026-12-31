package dev.mnascimentos.aureole.feature.home.extensions

import android.content.Context
import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.fakes.homeStateRepository
import dev.mnascimentos.aureole.fakes.loadedGridRepository
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.HomeRepositories
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.WidgetStackBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.drawerChange
import dev.mnascimentos.aureole.feature.home.model.groupsChange
import dev.mnascimentos.aureole.feature.home.model.isOverlayActive
import dev.mnascimentos.aureole.feature.home.model.mainChange
import dev.mnascimentos.aureole.feature.home.model.systemChange
import dev.mnascimentos.aureole.feature.home.model.widgetsChange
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

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class MainActivityNavExtTest {

    private lateinit var viewModel: HomeViewModel

    /** One step of the back stack: what is open, and how to tell it was closed. */
    private data class BackCase(
        val name: String,
        val open: (HomeAreas) -> HomeAreas,
        val isClosed: (HomeAreas) -> Boolean
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val context: Context = RuntimeEnvironment.getApplication()
        val settingsRepository = SettingsRepository(context)
        val gridRepository = loadedGridRepository(context)
        viewModel = HomeViewModel(
            HomeRepositories(
                appRepository = AppRepository(context),
                widgetRepository = WidgetRepository(context),
                settingsRepository = settingsRepository,
                folderRepository = FolderRepository(context),
                favoriteContainerRepository = FavoriteContainerRepository(context, settingsRepository),
                containerRepository = ContainerRepository(context),
                gridRepository = gridRepository,
                homeStateRepository = homeStateRepository(context, gridRepository, settingsRepository),
                clockConfigRepository = ClockConfigRepository(
                    context,
                    gridRepository,
                    settingsRepository
                )
            )
        )
    }

    @After
    fun tearDown() {
        // Let the init's background loads finish before Dispatchers.Main is swapped back.
        runBlocking { viewModel.viewModelScope.coroutineContext.job.cancelAndJoin() }
        Dispatchers.resetMain()
    }

    @Test
    fun `when back is pressed, should close only the topmost overlay`() {
        val cases = listOf(
            BackCase("release notes", systemChange { it.copy(showReleaseNotesBottomSheet = true) }) {
                !it.system.showReleaseNotesBottomSheet
            },
            BackCase("widget picker", widgetsChange { it.copy(showWidgetPicker = true) }) {
                !it.widgets.showWidgetPicker
            },
            BackCase("widget popup", widgetsChange { it.copy(showWidgetPopup = true) }) {
                !it.widgets.showWidgetPopup
            },
            BackCase("widget resize", widgetsChange { it.copy(showWidgetResizeDialog = true) }) {
                !it.widgets.showWidgetResizeDialog
            },
            BackCase("opened folder", groupsChange { it.copy(activeFolder = AppFolder(id = "f", name = "F")) }) {
                it.groups.activeFolder == null
            },
            BackCase("create folder", groupsChange { it.copy(isCreateFolderDialogVisible = true) }) {
                !it.groups.isCreateFolderDialogVisible
            },
            BackCase("add app to folder", groupsChange { it.copy(isAddAppToFolderDialogVisible = true) }) {
                !it.groups.isAddAppToFolderDialogVisible
            },
            BackCase("rename folder", groupsChange { it.copy(isRenameFolderDialogVisible = true) }) {
                !it.groups.isRenameFolderDialogVisible
            },
            BackCase("all apps drawer", drawerChange { it.copy(isAllAppsDrawerOpen = true) }) {
                !it.drawer.isAllAppsDrawerOpen
            },
            BackCase("search", drawerChange { it.copy(searchQuery = "mail") }) { it.drawer.searchQuery.isEmpty() },
            BackCase(
                "widget stack sheet",
                widgetsChange {
                    it.copy(activeWidgetStackBottomSheet = WidgetStackBottomSheetState(widgetId = 1, stackId = "s"))
                }
            ) { it.widgets.activeWidgetStackBottomSheet == null },
            BackCase("favorite picker", groupsChange { it.copy(showFavoritePickerDialog = true) }) {
                !it.groups.showFavoritePickerDialog
            },
            BackCase("add container", mainChange { it.copy(showAddContainerDialog = true) }) {
                !it.main.showAddContainerDialog
            },
            BackCase("editing grid item", mainChange { it.copy(editingGridItem = LauncherItemState(id = "item")) }) {
                it.main.editingGridItem == null
            },
            BackCase("edit container", groupsChange { it.copy(isEditContainerDialogVisible = true) }) {
                !it.groups.isEditContainerDialogVisible
            },
            BackCase("grid edit mode", mainChange { it.copy(isGridEditMode = true) }) { !it.main.isGridEditMode },
        )

        cases.forEach { case ->
            viewModel.updateAreas { case.open(HomeAreas()) }

            handleBackNavigation(viewModel.areas, viewModel)

            assertTrue("back should close the ${case.name}", case.isClosed(viewModel.areas))
        }
    }

    @Test
    fun `when release notes and the drawer are both open, should close release notes first`() {
        viewModel.areasHolder.updateSystemState { it.copy(showReleaseNotesBottomSheet = true) }
        viewModel.areasHolder.updateDrawerState { it.copy(isAllAppsDrawerOpen = true) }

        handleBackNavigation(viewModel.areas, viewModel)

        assertEquals(false, viewModel.systemState.value.showReleaseNotesBottomSheet)
        assertEquals(true, viewModel.drawerState.value.isAllAppsDrawerOpen)
    }

    @Test
    fun `when nothing is open, should not open anything`() {
        viewModel.updateUiState { MainUiState() }

        handleBackNavigation(viewModel.areas, viewModel)

        assertFalse(viewModel.areas.isOverlayActive)
    }

    @Test
    fun `when the onboarding handles back, should step back without touching the home`() {
        viewModel.updateUiState { MainUiState(onboarding = OnboardingUiState(stage = OnboardingStage.DEFAULT_HOME)) }

        handleBackNavigation(viewModel.areas, viewModel)

        assertEquals(OnboardingStage.WELCOME, viewModel.uiState.value.onboarding.stage)
    }

    @Test
    fun `when an editor is open over the checklist, should close the editor first`() {
        viewModel.updateUiState {
            MainUiState(onboarding = OnboardingUiState(stage = OnboardingStage.CHECKLIST, isChecklistExpanded = true))
        }
        viewModel.areasHolder.updateGroupsState { it.copy(showFavoritePickerDialog = true) }

        handleBackNavigation(viewModel.areas, viewModel)

        assertFalse(viewModel.groupsState.value.showFavoritePickerDialog)
        assertTrue(viewModel.uiState.value.onboarding.isChecklistExpanded)
    }

    @Test
    fun `when the onboarding does not handle back, should fall through to the home`() {
        viewModel.updateAreas {
            HomeAreas(
                MainUiState(onboarding = OnboardingUiState(stage = OnboardingStage.GESTURES)),
                drawer = DrawerUiState(isAllAppsDrawerOpen = true)
            )
        }

        handleBackNavigation(viewModel.areas, viewModel)

        assertFalse(viewModel.drawerState.value.isAllAppsDrawerOpen)
    }
}
