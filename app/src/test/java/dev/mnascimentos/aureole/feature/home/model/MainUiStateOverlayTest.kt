package dev.mnascimentos.aureole.feature.home.model

import android.content.ComponentName
import android.graphics.drawable.ColorDrawable
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.getWidgetIdsForStack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainUiStateOverlayTest {

    private val folder = AppFolder(id = "folder_1", name = "Trabalho")
    private val app = AppInfo("Mail", "com.mail", ComponentName("com.mail", "com.mail.Main"), ColorDrawable())

    @Test
    fun `when nothing is open, should report no active overlay`() {
        assertFalse(MainUiState().withAreas().isOverlayActive)
    }

    @Test
    fun `when any single overlay is open, should report an active overlay`() {
        val overlays = mapOf<String, (HomeAreas) -> HomeAreas>(
            "grid edit mode" to mainChange { it.copy(isGridEditMode = true) },
            "favorite picker" to groupsChange { it.copy(showFavoritePickerDialog = true) },
            "widget picker" to widgetsChange { it.copy(showWidgetPicker = true) },
            "widget popup" to widgetsChange { it.copy(showWidgetPopup = true) },
            "widget resize" to widgetsChange { it.copy(showWidgetResizeDialog = true) },
            "widget stack sheet" to widgetsChange {
                it.copy(activeWidgetStackBottomSheet = WidgetStackBottomSheetState(1, "s"))
            },
            "add container" to mainChange { it.copy(showAddContainerDialog = true) },
            "editing grid item" to mainChange { it.copy(editingGridItem = LauncherItemState(id = "item")) },
            "edit container" to groupsChange { it.copy(isEditContainerDialogVisible = true) },
            "container app sheet" to groupsChange {
                it.copy(activeContainerAppBottomSheet = ContainerAppBottomSheetState(app, "p"))
            },
            "container folder sheet" to groupsChange {
                it.copy(activeContainerFolderBottomSheet = ContainerFolderBottomSheetState(folder, "p"))
            },
            "folder app sheet" to groupsChange {
                it.copy(activeFolderAppBottomSheet = FolderAppBottomSheetState(app, folder))
            },
            "release notes" to systemChange { it.copy(showReleaseNotesBottomSheet = true) },
            "customize" to mainChange { it.copy(showCustomizeBottomSheet = true) },
            "edit clock" to clockChange { it.copy(showEditClockBottomSheet = true) },
            "quick button settings" to mainChange { it.copy(showQuickButtonSettingsBottomSheet = true) },
            "quick button appearance" to mainChange { it.copy(showQuickButtonAppearanceBottomSheet = true) },
            "shortcut selection" to mainChange { it.copy(showShortcutSelectionBottomSheet = true) },
            "all apps drawer" to drawerChange { it.copy(isAllAppsDrawerOpen = true) },
            "search query" to drawerChange { it.copy(searchQuery = "ma") },
            "opened folder" to groupsChange { it.copy(activeFolder = folder) },
            "create folder" to groupsChange { it.copy(isCreateFolderDialogVisible = true) },
            "add app to folder" to groupsChange { it.copy(isAddAppToFolderDialogVisible = true) },
            "rename folder" to groupsChange { it.copy(isRenameFolderDialogVisible = true) },
        )

        overlays.forEach { (name, open) ->
            assertTrue("$name should count as an overlay", open(MainUiState().withAreas()).isOverlayActive)
        }
    }

    @Test
    fun `when the Customize is leaving, the home is already the one in front`() {
        val leaving = MainUiState(showCustomizeBottomSheet = true, isCustomizeLeaving = true)

        assertFalse(leaving.withAreas().isOverlayActive)
        assertTrue(HomeAreas(leaving, drawer = DrawerUiState(isAllAppsDrawerOpen = true)).isOverlayActive)
    }

    @Test
    fun `when a stack has widgets, should return them`() {
        val state = WidgetsUiState(widgetStacks = mapOf("stack_a" to listOf(3, 4)), topWidgetIds = listOf(9))

        assertEquals(listOf(3, 4), state.getWidgetIdsForStack("stack_a"))
    }

    @Test
    fun `when the top stack is not in the map, should fall back to the top widget ids`() {
        val state = WidgetsUiState(topWidgetIds = listOf(9))

        assertEquals(listOf(9), state.getWidgetIdsForStack("top_widgets"))
        assertEquals(emptyList<Int>(), state.getWidgetIdsForStack("unknown"))
    }

    @Test
    fun `when the onboarding blocks the home, should report an active overlay but no home overlay`() {
        val state = MainUiState(onboarding = OnboardingUiState(stage = OnboardingStage.WELCOME))

        assertTrue(state.withAreas().isOverlayActive)
        assertFalse(state.withAreas().isHomeOverlayActive)
    }

    @Test
    fun `when the onboarding does not block the home, should not report an active overlay`() {
        val state = MainUiState(onboarding = OnboardingUiState(stage = OnboardingStage.GESTURES))

        assertFalse(state.withAreas().isOverlayActive)
    }
}
