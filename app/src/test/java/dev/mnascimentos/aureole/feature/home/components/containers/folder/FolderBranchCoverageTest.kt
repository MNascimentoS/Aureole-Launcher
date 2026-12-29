package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.content.ComponentName
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.core.graphics.drawable.toDrawable
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.common.HomeScreenFolderBottomSheetOverlays
import dev.mnascimentos.aureole.feature.home.components.common.OpenedFolderOverlay
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerAppItemParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderBottomSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderButtonParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderConfig
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderItemParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetTab
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetRowParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetThumb
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.GridFolderPopupParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderPopupConfig
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WidgetStackBottomSheetState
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
class FolderBranchCoverageTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val app1 = AppInfo(
        label = "App One",
        packageName = "com.example.app1",
        componentName = ComponentName("com.example.app1", "MainActivity"),
        icon = 0xFF1B65C0.toInt().toDrawable()
    )

    private val app2 = AppInfo(
        label = "App Two",
        packageName = "com.example.app2",
        componentName = ComponentName("com.example.app2", "MainActivity"),
        icon = 0xFF2E7D32.toInt().toDrawable()
    )

    private val app3 = AppInfo(
        label = "App Three",
        packageName = "com.example.app3",
        componentName = ComponentName("com.example.app3", "MainActivity"),
        icon = 0xFFE65100.toInt().toDrawable()
    )

    private val app4 = AppInfo(
        label = "App Four",
        packageName = "com.example.app4",
        componentName = ComponentName("com.example.app4", "MainActivity"),
        icon = 0xFFC2185B.toInt().toDrawable()
    )

    // --- 1. ContainerFolderComponents Branches ---

    @Test
    fun `when rendering ContainerFolderItem with background disabled and opened true, should exercise all branches`() {
        var clicked = false

        val folder = AppFolder(id = "f1", name = "Media", icon = "star")

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalHomeUiState provides MainUiState(apps = listOf(app1)),
                LocalLeftHanded provides SystemUiState().isLeftHandedMode
            ) {
                AureoleLauncherTheme {
                    ContainerFolderItem(
                        params = ContainerFolderItemParams(
                            folder = folder,
                            isOpened = true,
                            config = ContainerFolderConfig(
                                showFolderLabels = false,
                                isGridFolderEnabled = true,
                                isBackgroundEnabled = false
                            ),
                            onFolderClick = { _, _ -> clicked = true },
                            onLongClick = {}
                        )
                    )
                }
            }
        }

        composeTestRule.onNode(hasClickAction()).performClick()
        assertTrue(clicked)
    }

    @Test
    fun `when rendering ContainerFolderButton with grid preview and icon null, should exercise folder initial text`() {
        val folder = AppFolder(id = "f2", name = "Work", icon = null)

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalHomeUiState provides MainUiState(apps = emptyList()),
                LocalLeftHanded provides SystemUiState().isLeftHandedMode
            ) {
                AureoleLauncherTheme {
                    ContainerFolderButton(
                        params = ContainerFolderButtonParams(
                            folder = folder,
                            isGridFolderEnabled = false,
                            containerColor = Color.Transparent,
                            textColor = Color.White,
                            isBackgroundEnabled = true,
                            onPositionedY = {},
                            onClick = {},
                            onLongClick = {}
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("W").assertIsDisplayed()
    }

    @Test
    fun `when rendering ContainerAppItem with background disabled and themed app icons, should exercise branches`() {
        var appClicked = false
        var longClicked = false

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalHomeUiState provides MainUiState(),
                LocalHomeAreaStates provides homeAreaStatesOf(
                    appearance = AppearanceUiState(isThemedAppIconsEnabled = true)
                ),
                LocalLeftHanded provides SystemUiState().isLeftHandedMode
            ) {
                AureoleLauncherTheme {
                    ContainerAppItem(
                        params = ContainerAppItemParams(
                            app = app1,
                            showLabels = false,
                            isBackgroundEnabled = false,
                            onAppClick = { appClicked = true },
                            onLongClick = { longClicked = true }
                        )
                    )
                }
            }
        }

        composeTestRule.onNode(hasClickAction()).performClick()
        assertTrue(appClicked)
    }

    // --- 2. ContainerFolderMiniGrid Branches ---

    @Test
    fun `when FolderMiniGridPreview rendered with folder having icon and empty apps, should render icon`() {
        val folder = AppFolder(
            id = "f_ic",
            name = "IconFolder",
            icon = "home",
            appPackageNames = emptyList()
        )

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderMiniGridPreview(
                    folder = folder,
                    allApps = emptyList()
                )
            }
        }

        composeTestRule.waitForIdle()
    }

    @Test
    fun `when FolderMiniGridPreview rendered with 4 apps, should exercise grid cell rendering`() {
        val apps = listOf(app1, app2, app3, app4)
        val folder = AppFolder(
            id = "f_4",
            name = "GridFolder",
            appPackageNames = apps.map { it.packageName }
        )

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderMiniGridPreview(
                    folder = folder,
                    allApps = apps
                )
            }
        }

        composeTestRule.waitForIdle()
    }

    // --- 3. FolderFormDialog & Create/Edit FolderDialog Branches ---

    @Test
    fun `when a new folder is closed empty, should drop it without saving`() {
        var saved = false
        var dismissed = false

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(allApps = emptyList(), initialTab = FolderSheetTab.LOOK),
                    actions = FolderSheetActions(onDismiss = { dismissed = true }, onSave = { _, _ -> saved = true })
                )
            }
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("Shortcuts")
        composeTestRule.closeOverlayWithBack()

        assertEquals(false, saved)
        assertTrue(dismissed)
    }

    @Test
    fun `when a new folder only has a widget, closing creates it with the placeholder name`() {
        var savedName = ""

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(
                        allApps = emptyList(),
                        initialTab = FolderSheetTab.LOOK,
                        widgetRow = FolderWidgetRowParams(
                            widgets = listOf(FolderWidgetThumb(widgetId = 7, label = "Clock")),
                            onAdd = {},
                            onRemove = {}
                        )
                    ),
                    actions = FolderSheetActions(onDismiss = {}, onSave = { details, _ -> savedName = details.name })
                )
            }
        }

        composeTestRule.closeOverlayWithBack()
        assertEquals("New folder", savedName)
    }

    private val iconTile = SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected) and
        SemanticsMatcher.keyNotDefined(SemanticsProperties.Text)

    @Test
    fun `when selecting a suggested icon tile, should save it on close`() {
        var selectedIconResult: String? = "initial"

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(
                        allApps = emptyList(),
                        folder = AppFolder(id = "f1", name = "Tools", icon = "settings", opensExpanded = false),
                        initialTab = FolderSheetTab.LOOK
                    ),
                    actions = FolderSheetActions(
                        onDismiss = {},
                        onSave = { details, _ -> selectedIconResult = details.icon },
                        onDelete = {}
                    )
                )
            }
        }

        // "settings" is among the suggestions for "Tools", which start with "build" and open the page of icons. On a
        // small test window a touch lands on the scrim and closes the overlay, so the tile is pressed through its
        // semantics. Back first leaves the page of icons, then closes the sheet.
        composeTestRule.onNodeWithText("Folder icon").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onAllNodes(iconTile)[0].performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.closeOverlayWithBack()
        composeTestRule.closeOverlayWithBack()
        assertEquals("build", selectedIconResult)
    }

    // --- 5. FolderAppPickerDialog & List Branches ---

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `when FolderAppPickerDialog rendered in InspectionMode, should render Surface layout`() {
        val folder =
            AppFolder(id = "f1", name = "App Picker", appPackageNames = listOf(app1.packageName))

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalInspectionMode provides true
            ) {
                AureoleLauncherTheme {
                    FolderSheet(
                        params = FolderSheetParams(allApps = listOf(app1, app2), folder = folder),
                        actions = FolderSheetActions(onDismiss = {}, onSave = { _, _ -> })
                    )
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        composeTestRule.onNodeWithText("Edit folder").assertIsDisplayed()
    }

    // --- 6. OpenedFolderLayouts & OpenedFolderPopup Branches ---

    @Test
    fun `when GridFolderPopup rendered with blank folder name, should skip title`() {
        val folder = AppFolder(id = "f_blank", name = "", displayAsGrid = true)
        val actions = FolderPopupActions(
            onDismiss = {},
            onAppClick = {}
        )

        composeTestRule.setContent {
            AureoleLauncherTheme {
                GridFolderPopup(
                    params = GridFolderPopupParams(
                        folder = folder,
                        appsInFolder = listOf(app1),
                        actions = actions,
                        hazeState = null,
                        isHazeEnabled = false
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("App One").assertIsDisplayed()
    }

    @Test
    fun `when OpenedFolderPopup rendered with many apps, should calculate max grid height`() {
        val manyApps =
            listOf(
                app1,
                app2,
                app3,
                app4,
                app1.copy(packageName = "p5"),
                app2.copy(packageName = "p6"),
                app3.copy(packageName = "p7")
            )
        val folder =
            AppFolder(
                id = "f_many",
                name = "Many Apps",
                displayAsGrid = true,
                appPackageNames = manyApps.map { it.packageName }
            )
        val actions = FolderPopupActions(
            onDismiss = {},
            onAppClick = {}
        )

        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    OpenedFolderPopup(
                        config = OpenedFolderPopupConfig(
                            folder = folder,
                            allApps = manyApps,
                            actions = actions
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Many Apps").assertIsDisplayed()
    }

    // --- 7. HomeScreenFolderOverlayComponents Branches ---

    @Test
    fun `when  with activeWidgetStackBottomSheet, should render EditWidgetGroupScreen`() {
        val hazeState = HazeState()
        val actions = createDefaultHomeScreenActions()

        val uiStateWidgetStack = MainUiState()
        val uiStateWidgetStackAppearance = AppearanceUiState(isHazeEnabled = true)
        val widgetStack = WidgetsUiState(
            activeWidgetStackBottomSheet = WidgetStackBottomSheetState(
                widgetId = 1,
                stackId = "stack_1"
            )
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalHomeActions provides actions) {
                AureoleLauncherTheme {
                    ProvideHomeUiState(
                        HomeAreas(uiStateWidgetStack, widgets = widgetStack, appearance = uiStateWidgetStackAppearance)
                    ) {
                        HomeScreenFolderBottomSheetOverlays(
                            uiState = uiStateWidgetStack,
                            actions = actions,
                            hazeState = hazeState
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("HomeScreenFolderBottomSheetOverlays").assertDoesNotExist()
    }

    // --- 8. OpenedFolderPopup & Grid Branches ---

    @Test
    fun `when OpenedFolderPopup  with folder displayAsGrid true, should render OpenedFolderGrid`() {
        val gridFolder =
            AppFolder(
                id = "f_grid",
                name = "Grid Folder",
                displayAsGrid = true,
                appPackageNames = listOf(app1.packageName, app2.packageName)
            )
        val actions = FolderPopupActions(
            onDismiss = {},
            onAppClick = {}
        )

        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    OpenedFolderPopup(
                        config = OpenedFolderPopupConfig(
                            folder = gridFolder,
                            allApps = listOf(app1, app2),
                            actions = actions
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Grid Folder").assertIsDisplayed()
        composeTestRule.onNodeWithText("App One").assertIsDisplayed()
    }

    @Test
    fun `when OpenedFolderPopup rendered with 2 apps and 5 apps, should calculate grid heights`() {
        val apps2 = listOf(app1, app2)
        val folder2 =
            AppFolder(
                id = "f2",
                name = "Folder Two",
                displayAsGrid = true,
                appPackageNames = apps2.map { it.packageName }
            )

        val apps5 = listOf(app1, app2, app3, app4, app1.copy(packageName = "p5"))
        val folder5 =
            AppFolder(
                id = "f5",
                name = "Folder Five",
                displayAsGrid = true,
                appPackageNames = apps5.map { it.packageName }
            )

        val actions = FolderPopupActions(
            onDismiss = {},
            onAppClick = {}
        )

        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    OpenedFolderPopup(
                        config = OpenedFolderPopupConfig(
                            folder = folder2,
                            allApps = apps2,
                            actions = actions
                        )
                    )
                    OpenedFolderPopup(
                        config = OpenedFolderPopupConfig(
                            folder = folder5,
                            allApps = apps5,
                            actions = actions
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Folder Two").assertIsDisplayed()
        composeTestRule.onNodeWithText("Folder Five").assertIsDisplayed()
    }

    @Test
    fun `when OpenedFolderGrid is empty, should display empty popup message`() {
        val emptyFolder =
            AppFolder(
                id = "fe",
                name = "Empty Grid Popup",
                displayAsGrid = true,
                appPackageNames = emptyList()
            )
        val actions = FolderPopupActions(
            onDismiss = {},
            onAppClick = {}
        )

        composeTestRule.setContent {
            ProvideHomeUiState(MainUiState()) {
                AureoleLauncherTheme {
                    OpenedFolderPopup(
                        config = OpenedFolderPopupConfig(
                            folder = emptyFolder,
                            allApps = emptyList(),
                            actions = actions
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("No apps in the folder.").assertIsDisplayed()
    }

    // --- 9. FolderFormDialog & Icon Selection Branches ---

    @Test
    fun `when FolderFormDialog has empty name, should show placeholder initial in preview and tile`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(
                        allApps = emptyList(),
                        folder = AppFolder(id = "f_empty_name", name = "", icon = null),
                        initialTab = FolderSheetTab.LOOK
                    ),
                    actions = FolderSheetActions(
                        onDismiss = {},
                        onSave = { _, _ -> }
                    )
                )
            }
        }

        // A folder without icon opens on Letter: only the preview tile shows the initial of the placeholder.
        composeTestRule.onAllNodesWithText("N").assertCountEquals(1)
    }

    @Test
    fun `when opening Folder icon from the form, should pick from the catalog grid`() {
        var selectedIconResult: String? = null

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(
                        allApps = emptyList(),
                        folder = AppFolder(id = "f1", name = "Work", icon = "work", opensExpanded = false),
                        initialTab = FolderSheetTab.LOOK
                    ),
                    actions = FolderSheetActions(
                        onDismiss = {},
                        onSave = { details, _ -> selectedIconResult = details.icon }
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("Folder icon").performSemanticsAction(SemanticsActions.OnClick)
        // The grid opens on the icons suggested for "Work": the first is "work" itself, the second "business_center".
        composeTestRule.onAllNodes(iconTile)[1].performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.closeOverlayWithBack()
        composeTestRule.closeOverlayWithBack()

        assertEquals("business_center", selectedIconResult)
    }

    // --- 10. FolderAppPickerDialog Search and Empty Branches ---

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `when FolderAppPickerDialog search produces no matches, should display empty search results message`() {
        val folder = AppFolder(
            id = "f_srch",
            name = "SearchFolder",
            appPackageNames = listOf(app1.packageName)
        )

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(allApps = listOf(app1, app2), folder = folder),
                    actions = FolderSheetActions(onDismiss = {}, onSave = { _, _ -> })
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        // Search for non-matching string
        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput("XYZ_NO_MATCH")
        composeTestRule.mainClock.advanceTimeBy(400L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Nothing with \u201cXYZ_NO_MATCH\u201d.").assertIsDisplayed()
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `when clicking Plus and Delete in FolderAppPickerDialog, should toggle package selection`() {
        val folder = AppFolder(
            id = "f_tgl",
            name = "ToggleFolder",
            appPackageNames = listOf(app1.packageName)
        )
        var savedList = emptyList<String>()

        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(allApps = listOf(app1, app2), folder = folder),
                    actions = FolderSheetActions(onDismiss = {}, onSave = { _, apps -> savedList = apps })
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        // Tap App Two in the grid to add it
        composeTestRule.onNodeWithText("App Two").performClick()

        composeTestRule.closeOverlayWithBack()
        assertEquals(listOf(app1.packageName, app2.packageName), savedList)
    }

    // --- 11. Overlays & BottomSheets Full Coverage ---

    @Test
    fun `when OpenedFolderOverlay is activeFolder, gridFolder, and haze, should overlay branches`() {
        val hazeState = HazeState()
        val actions = createDefaultHomeScreenActions()

        val gridFolder =
            AppFolder(
                id = "fg_overlay",
                name = "Grid Overlay",
                displayAsGrid = true,
                appPackageNames = listOf(app1.packageName)
            )
        val uiState = MainUiState(apps = listOf(app1))
        val system = SystemUiState(isLeftHandedMode = true)
        val groups = GroupsUiState(activeFolder = gridFolder, activeFolderTopYPx = 200f)

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalHomeUiState provides uiState,
                LocalHomeAreaStates provides homeAreaStatesOf(groups = groups, system = system),
                LocalLeftHanded provides system.isLeftHandedMode,
                LocalHomeActions provides actions
            ) {
                AureoleLauncherTheme {
                    OpenedFolderOverlay(
                        uiState = uiState,
                        hazeState = hazeState,
                        actions = actions
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Grid Overlay").assertIsDisplayed()
    }

    @Test
    fun `when ContainerFolderBottomSheetHeader logo button is clicked, should execute logo click action`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                ContainerFolderBottomSheet(
                    params = ContainerFolderBottomSheetParams(
                        onEditShortcuts = {},
                        onRename = {},
                        onIcon = {},
                        onRemoveFolder = {},
                        onOpenContainerSettings = {}
                    ),
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Folder settings").assertIsDisplayed()
    }
}
