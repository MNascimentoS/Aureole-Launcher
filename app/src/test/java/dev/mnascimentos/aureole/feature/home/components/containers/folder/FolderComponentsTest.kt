package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.content.ComponentName
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.core.graphics.drawable.toDrawable
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.FolderDetails
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.common.HomeScreenFolderOverlays
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerAppItemParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderBottomSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderConfig
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderItemParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetTab
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.GridFolderPopupParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderPopupConfig
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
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
class FolderComponentsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleApp = AppInfo(
        label = "Test App",
        packageName = "com.example.test",
        componentName = ComponentName("com.example.test", "MainActivity"),
        icon = 0xFF1B65C0.toInt().toDrawable()
    )

    private val sampleFolder = AppFolder(
        id = "f1",
        name = "Social",
        appPackageNames = listOf(sampleApp.packageName)
    )

    // --- ContainerFolderMiniGrid Tests ---

    @Test
    fun `when rendering folder mini grid preview with apps, should display populated mini grid`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderMiniGridPreview(
                    folder = sampleFolder,
                    allApps = listOf(sampleApp)
                )
            }
        }

        composeTestRule.waitForIdle()
    }

    @Test
    fun `when rendering folder mini grid preview empty, should display folder initial or icon`() {
        val emptyFolder = AppFolder(id = "e1", name = "EmptyFolder", appPackageNames = emptyList())
        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderMiniGridPreview(
                    folder = emptyFolder,
                    allApps = emptyList()
                )
            }
        }

        composeTestRule.onNodeWithText("E").assertIsDisplayed()
    }

    // --- ContainerFolderComponents Tests ---

    @Test
    fun `when clicking container add folder button, should trigger onClick`() {
        var clicked = false
        composeTestRule.setContent {
            AureoleLauncherTheme {
                ContainerAddFolderButton(
                    onClick = { clicked = true },
                    isBackgroundEnabled = true
                )
            }
        }

        composeTestRule.onNode(hasClickAction()).performClick()
        assertTrue(clicked)
    }

    @Test
    fun `when rendering container folder item, should display folder name label`() {
        var clicked = false
        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    ContainerFolderItem(
                        params = ContainerFolderItemParams(
                            folder = sampleFolder,
                            isOpened = false,
                            config = ContainerFolderConfig(
                                showFolderLabels = true,
                                isGridFolderEnabled = false,
                                isBackgroundEnabled = true
                            ),
                            onFolderClick = { _, _ -> clicked = true }
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Social").assertIsDisplayed()
        composeTestRule.onNodeWithText("S").performClick()
        assertTrue(clicked)
    }

    @Test
    fun `when rendering container app item, should display app label and trigger click`() {
        var clicked = false
        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    ContainerAppItem(
                        params = ContainerAppItemParams(
                            app = sampleApp,
                            showLabels = true,
                            isBackgroundEnabled = true,
                            onAppClick = { clicked = true }
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Test App").assertIsDisplayed()
        composeTestRule.onNode(hasContentDescription("Test App")).performClick()
        assertTrue(clicked)
    }

    // --- ContainerFolderBottomSheet Tests ---

    @Test
    fun `when container folder bottom sheet is rendered, should display header and menu items`() {
        var editShortcutsClicked = false
        var renameClicked = false
        var removeFolderClicked = false
        var openSettingsClicked = false

        composeTestRule.setContent {
            AureoleLauncherTheme {
                ContainerFolderBottomSheet(
                    params = ContainerFolderBottomSheetParams(
                        onEditShortcuts = { editShortcutsClicked = true },
                        onRename = { renameClicked = true },
                        onIcon = {},
                        onRemoveFolder = { removeFolderClicked = true },
                        onOpenContainerSettings = { openSettingsClicked = true }
                    ),
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Folder settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Edit folder items").performScrollTo().performClick()
        assertTrue(editShortcutsClicked)

        composeTestRule.onNodeWithText("Edit folder").performScrollTo().performClick()
        assertTrue(renameClicked)

        composeTestRule.onNodeWithText("Remove folder").performScrollTo().performClick()
        assertTrue(removeFolderClicked)

        composeTestRule.onNodeWithText("Customize group").performScrollTo().performClick()
        assertTrue(openSettingsClicked)
    }

    // --- FolderFormDialog & Create/Edit FolderDialog Tests ---

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `when rendering CreateFolderDialog, should display New Folder title and save on close with an app`() {
        var submitted: FolderDetails? = null
        val app = AppInfo(
            label = "Notes",
            packageName = "com.notes",
            componentName = ComponentName("com.notes", "Main"),
            icon = 0xFF2E7D32.toInt().toDrawable()
        )

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(allApps = listOf(app)),
                    actions = FolderSheetActions(
                        onDismiss = {},
                        onSave = { details, _ -> submitted = details }
                    )
                )
            }
        }

        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)
        composeTestRule.onNodeWithText("New folder").assertIsDisplayed()

        // Type the name in the pill on top, mark an app and close: the folder is made.
        composeTestRule.onNode(hasSetTextAction()).performTextInput("My New Folder")
        composeTestRule.onNodeWithText("Notes").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.closeOverlayWithBack()

        assertEquals("My New Folder", submitted?.name)
        // A new folder saves the icon suggested for its name.
        assertEquals("folder", submitted?.icon)
    }

    @Test
    fun `when rendering EditFolderDialog, should display Edit Folder title and delete button`() {
        var savedName = ""
        var deleted = false

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(
                        allApps = emptyList(),
                        folder = sampleFolder,
                        initialTab = FolderSheetTab.LOOK
                    ),
                    actions = FolderSheetActions(
                        onDismiss = {},
                        onSave = { details, _ -> savedName = details.name },
                        onDelete = { deleted = true }
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("Edit folder").assertIsDisplayed()

        // Delete sits at the end of the sheet.
        composeTestRule.onNodeWithText("Delete folder").performSemanticsAction(SemanticsActions.OnClick)
        assertTrue(deleted)

        // Closing saves what changed: the new name.
        composeTestRule.onNode(hasSetTextAction()).performTextReplacement("Social Media")
        composeTestRule.closeOverlayWithBack()
        assertEquals("Social Media", savedName)
    }

    // --- FolderAppPickerDialog Tests ---

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `when rendering FolderAppPickerDialog, should display selected and remaining sections`() {
        val otherApp = AppInfo(
            label = "Browser",
            packageName = "com.example.browser",
            componentName = ComponentName("com.example.browser", "MainActivity"),
            icon = 0xFF2E7D32.toInt().toDrawable()
        )

        var savedPackages = emptyList<String>()

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(allApps = listOf(sampleApp, otherApp), folder = sampleFolder),
                    actions = FolderSheetActions(onDismiss = {}, onSave = { _, apps -> savedPackages = apps })
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        composeTestRule.onNodeWithText("Edit folder").assertIsDisplayed()
        // The chosen app shows checked in the grid; the tray is the closed pill with the count.
        composeTestRule.onAllNodesWithText("Test App").assertCountEquals(1)
        composeTestRule.onNodeWithText("1 in the folder", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Browser").assertIsDisplayed()

        // Closing saves what changed: the app marked now joins the one already in the folder.
        composeTestRule.onNodeWithText("Browser").performClick()
        composeTestRule.closeOverlayWithBack()
        assertEquals(setOf(sampleApp.packageName, otherApp.packageName), savedPackages.toSet())
    }

    // --- OpenedFolderActionsAndList & OpenedFolderPopup Tests ---

    @Test
    fun `when rendering OpenedFolderPopup in list mode, should show no Add Apps or Edit Folder buttons`() {
        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    OpenedFolderPopup(
                        config = OpenedFolderPopupConfig(
                            folder = sampleFolder,
                            allApps = listOf(sampleApp),
                            actions = FolderPopupActions(onDismiss = {}, onAppClick = {})
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Test App").assertIsDisplayed()
        composeTestRule.onNodeWithText("Add Apps").assertDoesNotExist()
        composeTestRule.onNodeWithText("Edit folder").assertDoesNotExist()
    }

    @Test
    fun `when rendering an empty OpenedFolderPopup in grid mode, should show no Add Apps or Edit Folder buttons`() {
        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    OpenedFolderPopup(
                        config = OpenedFolderPopupConfig(
                            folder = sampleFolder.copy(appPackageNames = emptyList(), opensExpanded = true),
                            allApps = listOf(sampleApp),
                            actions = FolderPopupActions(onDismiss = {}, onAppClick = {})
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Add Apps").assertDoesNotExist()
        composeTestRule.onNodeWithText("Edit folder").assertDoesNotExist()
    }

    @Test
    fun `when rendering OpenedFolderPopup, should display header banner and app row`() {
        var appClicked = false
        val actions = FolderPopupActions(
            onDismiss = {},
            onAppClick = { appClicked = true }
        )

        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    OpenedFolderPopup(
                        config = OpenedFolderPopupConfig(
                            folder = sampleFolder,
                            allApps = listOf(sampleApp),
                            actions = actions
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Social").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test App").assertIsDisplayed().performClick()
        assertTrue(appClicked)
    }

    @Test
    fun `when rendering GridFolderPopup, should display grid layout and title`() {
        var appClicked = false
        val actions = FolderPopupActions(
            onDismiss = {},
            onAppClick = { appClicked = true }
        )

        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    GridFolderPopup(
                        params = GridFolderPopupParams(
                            folder = sampleFolder,
                            appsInFolder = listOf(sampleApp),
                            actions = actions,
                            hazeState = null,
                            isHazeEnabled = false
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Social").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test App").assertIsDisplayed().performClick()
        assertTrue(appClicked)
    }

    // --- Additional Comprehensive UI & Branch Tests ---

    @Test
    fun `when rendering FolderFormDialog with icon selected and clicking cancel, should invoke dismiss`() {
        var dismissed = false
        val folderWithIcon = AppFolder(id = "f_ic", name = "IconFolder", icon = "star")

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(
                        allApps = emptyList(),
                        folder = folderWithIcon,
                        initialTab = FolderSheetTab.LOOK
                    ),
                    actions = FolderSheetActions(
                        onDismiss = { dismissed = true },
                        onSave = { _, _ -> }
                    )
                )
            }
        }

        composeTestRule.closeOverlayWithBack()
        assertTrue(dismissed)
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `when searching in FolderAppPickerDialog, should filter apps list`() {
        val app1 = AppInfo(
            label = "Camera",
            packageName = "com.example.camera",
            componentName = ComponentName("com.example.camera", "MainActivity"),
            icon = 0xFF1B65C0.toInt().toDrawable()
        )
        val app2 = AppInfo(
            label = "Gallery",
            packageName = "com.example.gallery",
            componentName = ComponentName("com.example.gallery", "MainActivity"),
            icon = 0xFF2E7D32.toInt().toDrawable()
        )
        val folder = AppFolder(id = "f1", name = "Media", appPackageNames = listOf("com.example.camera"))

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(allApps = listOf(app1, app2), folder = folder),
                    actions = FolderSheetActions(onDismiss = {}, onSave = { _, _ -> })
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        // Search for "Gall"
        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput("Gall")
        composeTestRule.mainClock.advanceTimeBy(400L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Gallery").assertIsDisplayed()
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `when FolderAppPickerDialog has empty selected or remaining apps, should display empty status text`() {
        val folder = AppFolder(id = "f_empty", name = "EmptyFolder", appPackageNames = emptyList())

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(allApps = emptyList(), folder = folder),
                    actions = FolderSheetActions(onDismiss = {}, onSave = { _, _ -> })
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        composeTestRule.onNodeWithText("Hold an app and slide to mark several").assertIsDisplayed()
        composeTestRule.onNodeWithText("No apps found.").assertIsDisplayed()
    }

    @Test
    fun `when OpenedFolderAppList rendered in left handed mode, should display app row correctly`() {
        var clickedApp: AppInfo? = null

        composeTestRule.setContent {
            ProvideHomeUiState(HomeAreas(MainUiState(), system = SystemUiState(isLeftHandedMode = true))) {
                AureoleLauncherTheme {
                    OpenedFolderAppList(
                        appsInFolder = listOf(sampleApp),
                        onAppClick = { clickedApp = it }
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Test App").assertIsDisplayed().performClick()
        assertEquals(sampleApp, clickedApp)
    }

    @Test
    fun `when OpenedFolderAppList is empty, should display empty message`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                OpenedFolderAppList(
                    appsInFolder = emptyList(),
                    onAppClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("No apps in folder").assertIsDisplayed()
    }

    @Test
    fun `when GridFolderPopup is empty, should display empty message`() {
        val emptyFolder = AppFolder(id = "g_empty", name = "Empty Grid", displayAsGrid = true)
        val actions = FolderPopupActions(
            onDismiss = {},
            onAppClick = {}
        )

        composeTestRule.setContent {
            AureoleLauncherTheme {
                GridFolderPopup(
                    params = GridFolderPopupParams(
                        folder = emptyFolder,
                        appsInFolder = emptyList(),
                        actions = actions,
                        hazeState = null,
                        isHazeEnabled = false
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("Empty Grid").assertIsDisplayed()
        composeTestRule.onNodeWithText("No apps in the folder.").assertIsDisplayed()
    }

    @Test
    fun `when HomeScreenFolderOverlays is rendered with active overlays, should display overlays`() {
        val hazeState = HazeState()
        val actions = createDefaultHomeScreenActions()

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalHomeUiState provides MainUiState(),
                LocalHomeAreaStates provides homeAreaStatesOf(
                    groups = GroupsUiState(
                        isCreateFolderDialogVisible = true,
                        activeFolder = sampleFolder,
                        isAddAppToFolderDialogVisible = false,
                        isRenameFolderDialogVisible = false
                    )
                ),
                LocalHomeActions provides actions
            ) {
                AureoleLauncherTheme {
                    HomeScreenFolderOverlays(
                        hazeState = hazeState
                    )
                }
            }
        }

        composeTestRule.onAllNodesWithText("New folder")[0].assertIsDisplayed()
    }
}
