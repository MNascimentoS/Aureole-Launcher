package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.content.ComponentName
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.core.graphics.drawable.toDrawable
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.common.CreateFolderOverlay
import dev.mnascimentos.aureole.feature.home.components.common.EditFolderOverlay
import dev.mnascimentos.aureole.feature.home.components.common.HomeScreenFolderOverlays
import dev.mnascimentos.aureole.feature.home.components.common.OpenedFolderOverlay
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.ContainerAppBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.ContainerFolderBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.FolderAppBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.homeAreaStatesOf
import dev.mnascimentos.aureole.testing.closeOverlayWithBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SHEET_ENTER_MS = 1000L

/** The sheet hugs a 60% share of the window: the default Robolectric window leaves the grid no height. */
private const val TALL_WINDOW = "w400dp-h900dp"

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class HomeScreenFolderOverlaysTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleApp = AppInfo(
        label = "Camera",
        packageName = "com.example.camera",
        componentName = ComponentName("com.example.camera", "MainActivity"),
        icon = 0xFF1B65C0.toInt().toDrawable()
    )

    private val sampleFolder = AppFolder(
        id = "f1",
        name = "Media",
        appPackageNames = listOf(sampleApp.packageName)
    )

    @Test
    fun `when CreateFolderOverlay is visible, closing it empty only closes the folder flow`() {
        val intents = mutableListOf<FolderViewIntent>()
        val actions = createDefaultHomeScreenActions().copy(onFolderIntent = { intents += it })

        val groups = GroupsUiState(isCreateFolderDialogVisible = true)

        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(HomeAreas(groups = groups)) {
                    CreateFolderOverlay(uiState = MainUiState(), actions = actions)
                }
            }
        }

        composeTestRule.onNodeWithText("New folder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Create").assertDoesNotExist()
        composeTestRule.closeOverlayWithBack()
        assertEquals(listOf<FolderViewIntent>(FolderViewIntent.CloseFolder), intents)
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `closing a new folder with an app sends it with its apps and the widgets picked for it`() {
        val intents = mutableListOf<FolderViewIntent>()
        val actions = createDefaultHomeScreenActions().copy(onFolderIntent = { intents += it })
        val uiState = MainUiState(apps = listOf(sampleApp))
        val widgets = WidgetsUiState(newFolderWidgetIds = listOf(7))
        val groups = GroupsUiState(isCreateFolderDialogVisible = true)

        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(HomeAreas(uiState, widgets = widgets, groups = groups)) {
                    CreateFolderOverlay(uiState = uiState, actions = actions)
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)
        composeTestRule.onNodeWithText("Camera").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.closeOverlayWithBack()

        // The folder is made first, then the sheet reports it closed.
        assertTrue(intents.last() is FolderViewIntent.CloseFolder)
        val submit = intents.filterIsInstance<FolderViewIntent.SubmitFolderName>().single()
        assertEquals(listOf(sampleApp.packageName), submit.apps)
        assertEquals(listOf(7), submit.widgetIds)
    }

    @Test
    fun `a new folder outside a group has no widget row`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(HomeAreas(groups = GroupsUiState(isCreateFolderDialogVisible = true))) {
                    CreateFolderOverlay(uiState = MainUiState(), actions = createDefaultHomeScreenActions())
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        composeTestRule.onNodeWithText("Add widget").assertDoesNotExist()
    }

    @Test
    fun `when CreateFolderOverlay is not visible, should not render dialog`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                CreateFolderOverlay(uiState = MainUiState(), actions = createDefaultHomeScreenActions())
            }
        }

        composeTestRule.onNodeWithText("New folder").assertDoesNotExist()
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `Edit folder items opens the folder sheet on Apps and closing hides both ways in`() {
        var addAppClosed = false
        var renameClosed = false
        val actions = createDefaultHomeScreenActions().copy(
            onSetAddAppToFolderDialogVisible = { addAppClosed = !it },
            onSetRenameFolderDialogVisible = { renameClosed = !it }
        )
        val uiState = MainUiState(apps = listOf(sampleApp))
        val groups = GroupsUiState(isAddAppToFolderDialogVisible = true, activeFolder = sampleFolder)

        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(HomeAreas(uiState, groups = groups)) {
                    EditFolderOverlay(uiState = uiState, actions = actions)
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        composeTestRule.onNodeWithText("Edit folder").assertIsDisplayed()
        // The app shows in the grid and in the tray, which "Edit folder items" opens.
        composeTestRule.onAllNodesWithText("Camera").assertCountEquals(2)
        composeTestRule.onNodeWithText("In the folder").assertExists()
        composeTestRule.onNodeWithText("Folder color").assertDoesNotExist()
        composeTestRule.closeOverlayWithBack()
        assertTrue(addAppClosed && renameClosed)
    }

    @Test
    fun `Edit folder opens the folder sheet on Look and saves name and apps in one intent`() {
        val intents = mutableListOf<FolderViewIntent>()
        val actions = createDefaultHomeScreenActions().copy(onFolderIntent = { intents += it })
        val uiState = MainUiState()
        val groups = GroupsUiState(isRenameFolderDialogVisible = true, activeFolder = sampleFolder)

        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(HomeAreas(uiState, groups = groups)) {
                    EditFolderOverlay(uiState = uiState, actions = actions)
                }
            }
        }

        composeTestRule.onNodeWithText("Edit folder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Folder color").assertExists()
        composeTestRule.onNode(hasSetTextAction()).performTextReplacement("Photos")
        composeTestRule.closeOverlayWithBack()

        val save = intents.filterIsInstance<FolderViewIntent.SaveFolder>().single()
        assertEquals("Photos", save.details.name)
        assertEquals(sampleFolder.appPackageNames, save.apps)
    }

    @Test
    fun `when OpenedFolderOverlay is visible in standard mode, should render OpenedFolderPopup`() {
        val hazeState = HazeState()
        val actions = createDefaultHomeScreenActions()

        val uiState = MainUiState(apps = listOf(sampleApp))
        val groups = GroupsUiState(activeFolder = sampleFolder)

        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(HomeAreas(uiState, groups = groups)) {
                    OpenedFolderOverlay(
                        uiState = uiState,
                        hazeState = hazeState,
                        actions = actions
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Media").assertIsDisplayed()
        composeTestRule.onNodeWithText("Camera").assertIsDisplayed()
    }

    @Test
    fun `when OpenedFolderOverlay is visible in grid mode, should render GridFolderPopup`() {
        val hazeState = HazeState()
        val actions = createDefaultHomeScreenActions()

        val gridFolder = sampleFolder.copy(displayAsGrid = true)
        val uiState = MainUiState(apps = listOf(sampleApp))
        val groups = GroupsUiState(activeFolder = gridFolder)

        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(HomeAreas(uiState, groups = groups)) {
                    OpenedFolderOverlay(
                        uiState = uiState,
                        hazeState = hazeState,
                        actions = actions
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Media").assertIsDisplayed()
        composeTestRule.onNodeWithText("Camera").assertIsDisplayed()
    }

    @Test
    fun `when ContainerAppAndFolderOverlays is bottom sheets, should render sheets and callbacks`() {
        var closedContainerFolderSheet = false
        var closedFolderAppSheet = false
        var closedContainerAppSheet = false

        val actions = createDefaultHomeScreenActions().copy(
            onCloseContainerFolderBottomSheet = { closedContainerFolderSheet = true },
            onCloseFolderAppBottomSheet = { closedFolderAppSheet = true },
            onCloseContainerAppBottomSheet = { closedContainerAppSheet = true }
        )

        val uiStateFolderSheet = MainUiState()
        val uiStateFolderSheetGroups = GroupsUiState(

            activeContainerFolderBottomSheet = ContainerFolderBottomSheetState(
                folder = sampleFolder,
                panelId = "p1"
            )

        )

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalHomeUiState provides uiStateFolderSheet,
                LocalHomeAreaStates provides homeAreaStatesOf(groups = uiStateFolderSheetGroups),
                LocalLeftHanded provides SystemUiState().isLeftHandedMode,
                LocalHomeActions provides actions
            ) {
                AureoleLauncherTheme {
                    HomeScreenFolderOverlays(
                        hazeState = HazeState()
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Media").assertIsDisplayed()
    }

    @Test
    fun `when activeFolderAppBottomSheet is present, should render AppItemBottomSheet for folder app`() {
        var closedFolderAppSheet = false
        val actions = createDefaultHomeScreenActions().copy(
            onCloseFolderAppBottomSheet = { closedFolderAppSheet = true }
        )

        val uiStateFolderAppSheet = MainUiState()
        val uiStateFolderAppSheetGroups = GroupsUiState(

            activeFolderAppBottomSheet = FolderAppBottomSheetState(
                folder = sampleFolder,
                app = sampleApp
            )

        )

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalHomeUiState provides uiStateFolderAppSheet,
                LocalHomeAreaStates provides homeAreaStatesOf(groups = uiStateFolderAppSheetGroups),
                LocalLeftHanded provides SystemUiState().isLeftHandedMode,
                LocalHomeActions provides actions
            ) {
                AureoleLauncherTheme {
                    HomeScreenFolderOverlays(
                        hazeState = HazeState()
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Remove from folder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Folder settings").assertExists()
    }

    @Test
    fun `when activeContainerAppBottomSheet is present, should render AppItemBottomSheet for container app`() {
        var closedContainerAppSheet = false
        val actions = createDefaultHomeScreenActions().copy(
            onCloseContainerAppBottomSheet = { closedContainerAppSheet = true }
        )

        val uiStateContainerAppSheet = MainUiState()
        val uiStateContainerAppSheetGroups = GroupsUiState(

            activeContainerAppBottomSheet = ContainerAppBottomSheetState(
                app = sampleApp,
                panelId = "p1"
            )

        )

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalHomeUiState provides uiStateContainerAppSheet,
                LocalHomeAreaStates provides homeAreaStatesOf(groups = uiStateContainerAppSheetGroups),
                LocalLeftHanded provides SystemUiState().isLeftHandedMode,
                LocalHomeActions provides actions
            ) {
                AureoleLauncherTheme {
                    HomeScreenFolderOverlays(
                        hazeState = HazeState()
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("App info").assertIsDisplayed()
        composeTestRule.onNodeWithText("Customize group").assertIsDisplayed()
    }
}
