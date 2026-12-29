package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.content.ComponentName
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toDrawable
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FOLDER_PICKER_SCRUBBER_TEST_TAG
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderAppPickerBodyParams
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.toAreaStates
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val GRID_HEIGHT_DP = 500
private const val SHORT_GRID_HEIGHT_DP = 200
private const val LETTER_STEP_DP = 20
private const val BOTTOM_GAP_DP = 8
private const val TOLERANCE_DP = 1f

/** The picker's alphabet is pinned at the bottom of the grid, only as tall as its letters. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class FolderPickerScrubberTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun app(label: String) = AppInfo(
        label = label,
        packageName = "pkg.${label.lowercase()}",
        componentName = ComponentName("pkg.${label.lowercase()}", "Main"),
        icon = 0xFF2E7D32.toInt().toDrawable()
    )

    /** One app per letter, from A on. */
    private fun apps(letters: Int) = ('A' until 'A' + letters).map { app("${it}pp") }

    private fun setGrid(letters: Int, gridHeightDp: Int, isLeftHanded: Boolean = false) {
        val state = MainUiState()
        val stateAreas = HomeAreas(state, system = SystemUiState(isLeftHandedMode = isLeftHanded))
        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalHomeUiState provides state,
                LocalHomeAreaStates provides stateAreas.toAreaStates(),
                LocalLeftHanded provides stateAreas.system.isLeftHandedMode
            ) {
                AureoleLauncherTheme {
                    Box(modifier = Modifier.fillMaxWidth().height(gridHeightDp.dp)) {
                        FolderAppPickerBrowseGrid(
                            params = FolderAppPickerBodyParams(
                                searchQuery = "",
                                gridApps = apps(letters),
                                selectedPackages = mutableListOf(),
                                isLeftHandedMode = isLeftHanded
                            ),
                            onToggleSelect = {}
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `few letters sit at the bottom with the empty space on top`() {
        setGrid(letters = 9, gridHeightDp = GRID_HEIGHT_DP)

        val bounds = composeTestRule.onNodeWithTag(FOLDER_PICKER_SCRUBBER_TEST_TAG).getUnclippedBoundsInRoot()
        assertEquals(GRID_HEIGHT_DP.toFloat(), bounds.bottom.value, TOLERANCE_DP)
        assertEquals((9 * LETTER_STEP_DP + BOTTOM_GAP_DP).toFloat(), (bounds.bottom - bounds.top).value, TOLERANCE_DP)
        assertEquals(411f, bounds.right.value, TOLERANCE_DP)
    }

    @Test
    fun `left handed keeps the letters at the bottom start`() {
        setGrid(letters = 9, gridHeightDp = GRID_HEIGHT_DP, isLeftHanded = true)

        val bounds = composeTestRule.onNodeWithTag(FOLDER_PICKER_SCRUBBER_TEST_TAG).getUnclippedBoundsInRoot()
        assertEquals(GRID_HEIGHT_DP.toFloat(), bounds.bottom.value, TOLERANCE_DP)
        assertEquals(0f, bounds.left.value, TOLERANCE_DP)
    }

    @Test
    fun `a short grid shrinks the step so the letters fit`() {
        setGrid(letters = 26, gridHeightDp = SHORT_GRID_HEIGHT_DP)

        val bounds = composeTestRule.onNodeWithTag(FOLDER_PICKER_SCRUBBER_TEST_TAG).getUnclippedBoundsInRoot()
        assertEquals(0f, bounds.top.value, TOLERANCE_DP)
        assertEquals(SHORT_GRID_HEIGHT_DP.toFloat(), bounds.bottom.value, TOLERANCE_DP)
    }
}
