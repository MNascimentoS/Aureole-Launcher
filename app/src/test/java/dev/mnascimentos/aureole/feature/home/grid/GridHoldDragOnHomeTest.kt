package dev.mnascimentos.aureole.feature.home.grid

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.common.homeHold
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHold
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHoldController
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.isHomeDragAttached
import dev.mnascimentos.aureole.feature.home.grid.model.GridEditConfig
import dev.mnascimentos.aureole.feature.home.grid.model.GridGestureTracker
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** A component held on the home and then moved: the home goes into edit mode and the component goes with the finger. */
@RunWith(RobolectricTestRunner::class)
class GridHoldDragOnHomeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var menus = 0
    private var isEditing = false

    private fun showHome() {
        val items = listOf(
            LauncherItemState(id = "c1", type = LauncherItemType.CLOCK, colSpan = 2, rowSpan = 2, col = 0, row = 0)
        )
        composeTestRule.setContent {
            AureoleLauncherTheme {
                var isEditMode by remember { mutableStateOf(false) }
                isEditing = isEditMode
                val controller = rememberHomeHoldController(onCustomize = {}, isTutorial = false)
                val tracker = remember { GridGestureTracker() }
                val actions = createDefaultHomeScreenActions().copy(
                    holdController = controller,
                    gridGestureTracker = tracker,
                    onEnterGridEditMode = { isEditMode = true }
                )
                // As the home does: its own touch listener goes away with an overlay on, unless a gesture is on.
                val isAttached = isHomeDragAttached(isEditMode, actions.gridGestureTracker.isHoldDragging)
                val homeDrag = if (isAttached) Modifier.pointerInput(Unit) { detectTapGestures() } else Modifier
                CompositionLocalProvider(LocalHomeActions provides actions) {
                    Box(modifier = Modifier.size(400.dp).then(homeDrag)) {
                        DynamicGridContainer(
                            items = items,
                            config = GridEditConfig(isEditMode = isEditMode),
                            actions = actions
                        ) {
                            val hold = rememberHomeHold(onMenu = { menus++ }, onClick = {})
                            Box(
                                modifier = Modifier.fillMaxSize().testTag(ITEM)
                                    .homeHold(hold, customizeLabel = "Customize")
                            )
                        }
                    }
                }
            }
        }
    }

    private fun top() = composeTestRule.onNodeWithTag(ITEM).getBoundsInRoot().top

    @Test
    fun `a component held until marked and moved goes into edit mode following the finger`() {
        showHome()
        val before = top()

        composeTestRule.onNodeWithTag(ITEM).performTouchInput {
            down(center)
            advanceEventTime(HOLD_MS)
            moveBy(Offset(0f, 1f))
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(ITEM).performTouchInput {
            repeat(STEPS) { moveBy(Offset(0f, STEP_PX)) }
        }
        composeTestRule.waitForIdle()

        assertTrue(isEditing)
        assertTrue("the component did not follow: $before -> ${top()}", top() > before + 20.dp)
        composeTestRule.onNodeWithTag(ITEM).performTouchInput { up() }
        composeTestRule.waitForIdle()
        assertEquals(0, menus)
    }

    private companion object {
        const val ITEM = "item"
        const val HOLD_MS = 600L
        const val STEPS = 12
        const val STEP_PX = 20f
    }
}
