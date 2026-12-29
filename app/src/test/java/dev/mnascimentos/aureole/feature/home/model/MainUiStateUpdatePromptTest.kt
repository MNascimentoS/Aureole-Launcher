package dev.mnascimentos.aureole.feature.home.model

import android.content.ComponentName
import android.graphics.drawable.ColorDrawable
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainUiStateUpdatePromptTest {

    private val app = AppInfo("Mail", "com.mail", ComponentName("com.mail", "com.mail.Main"), ColorDrawable())

    @Test
    fun `when the home has nothing in front, should allow the update prompt`() {
        assertTrue(MainUiState().withAreas().canShowUpdatePrompt)
    }

    @Test
    fun `when the drawer or any sheet, dialog or folder is in front, should hold the update prompt`() {
        val inFront = mapOf<String, (HomeAreas) -> HomeAreas>(
            "all apps drawer" to mainChange { it.copy(isAllAppsDrawerOpen = true) },
            "grid edit mode" to mainChange { it.copy(isGridEditMode = true) },
            "widget picker" to widgetsChange { it.copy(showWidgetPicker = true) },
            "customize sheet" to mainChange { it.copy(showCustomizeBottomSheet = true) },
            "release notes sheet" to mainChange { it.copy(showReleaseNotesBottomSheet = true) },
            "edit clock sheet" to clockChange { it.copy(showEditClockBottomSheet = true) },
            "search query" to mainChange { it.copy(searchQuery = "ma") },
            "opened folder" to groupsChange { it.copy(activeFolder = AppFolder(id = "f", name = "Trabalho")) },
            "favorite picker" to groupsChange { it.copy(showFavoritePickerDialog = true) },
            "settings dialog" to mainChange { it.copy(showSettingsDialog = true) },
            "container app sheet" to groupsChange {
                it.copy(activeContainerAppBottomSheet = ContainerAppBottomSheetState(app, "p"))
            },
        )
        inFront.forEach { (name, open) ->
            assertFalse("$name in front", open(MainUiState().withAreas()).canShowUpdatePrompt)
        }
    }

    @Test
    fun `when the onboarding blocks the home, should hold the update prompt`() {
        val onboarding = OnboardingUiState(stage = OnboardingStage.WELCOME)
        assertFalse(MainUiState(onboarding = onboarding).withAreas().canShowUpdatePrompt)
    }

    @Test
    fun `when the prompt is held, should keep the pending flag so it shows back on the home`() {
        val pending = MainUiState(showUpdateAvailableDialog = true, isAllAppsDrawerOpen = true)
        assertFalse(pending.withAreas().canShowUpdatePrompt)
        assertTrue(
            pending.copy(isAllAppsDrawerOpen = false).let {
                it.showUpdateAvailableDialog && it.withAreas().canShowUpdatePrompt
            }
        )
    }
}
