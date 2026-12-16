package dev.mnascimentos.aureole.feature.home.grid

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.feature.home.grid.model.GridDragTravel
import dev.mnascimentos.aureole.feature.home.grid.model.GridHoldDrag
import dev.mnascimentos.aureole.feature.home.grid.model.HOLD_DRAG_START_SLOPS
import dev.mnascimentos.aureole.feature.home.grid.model.HoldDragStep
import dev.mnascimentos.aureole.feature.home.grid.model.holdDragStep
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GridCellHoldDragTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val events = mutableListOf<String>()
    private var dragged = Offset.Zero

    private fun setCell(isMarked: () -> Boolean) {
        val drag = GridHoldDrag(
            isMarked = isMarked,
            onStart = { events += "start" },
            onDrag = { dragged += it },
            onEnd = { events += "end" },
            onCancel = { events += "cancel" }
        )
        composeTestRule.setContent {
            Box(modifier = Modifier.size(200.dp).testTag(CELL).gridCellHoldDrag("item", drag))
        }
    }

    @Test
    fun `a marked component that is moved is dragged by the same finger and dropped when it lifts`() {
        setCell(isMarked = { true })

        composeTestRule.onNodeWithTag(CELL).performTouchInput {
            down(center)
            moveBy(Offset(0f, viewConfiguration.touchSlop * HOLD_DRAG_START_SLOPS + 1f))
            moveBy(Offset(30f, 40f))
            up()
        }

        assertEquals(listOf("start", "end"), events)
        assertEquals(Offset(30f, 40f), dragged)
    }

    @Test
    fun `a component marked while the finger is still is dragged when it moves afterwards`() {
        var isMarked = false
        setCell(isMarked = { isMarked })

        composeTestRule.onNodeWithTag(CELL).performTouchInput {
            down(center)
            moveBy(Offset(1f, 1f))
        }
        isMarked = true
        composeTestRule.onNodeWithTag(CELL).performTouchInput {
            moveBy(Offset(0f, viewConfiguration.touchSlop * HOLD_DRAG_START_SLOPS + 1f))
            up()
        }

        assertEquals(listOf("start", "end"), events)
    }

    @Test
    fun `a finger that moves with nothing marked drags nothing`() {
        setCell(isMarked = { false })

        composeTestRule.onNodeWithTag(CELL).performTouchInput {
            down(center)
            moveBy(Offset(0f, viewConfiguration.touchSlop * HOLD_DRAG_START_SLOPS + 1f))
            moveBy(Offset(30f, 40f))
            up()
        }

        assertEquals(emptyList<String>(), events)
        assertEquals(Offset.Zero, dragged)
    }

    @Test
    fun `a drag whose touch is taken away is put back`() {
        setCell(isMarked = { true })

        composeTestRule.onNodeWithTag(CELL).performTouchInput {
            down(center)
            moveBy(Offset(0f, viewConfiguration.touchSlop * HOLD_DRAG_START_SLOPS + 1f))
            cancel()
        }

        assertEquals(listOf("start", "cancel"), events)
    }

    @Test
    fun `a marked component moved only a little is not dragged, and its move is still the drag's`() {
        setCell(isMarked = { true })

        composeTestRule.onNodeWithTag(CELL).performTouchInput {
            down(center)
            moveBy(Offset(0f, viewConfiguration.touchSlop + 1f))
            up()
        }

        assertEquals(emptyList<String>(), events)
    }

    @Test
    fun `the mark is told at the touch slop and kept, and the drag starts three slops away`() {
        assertEquals(HoldDragStep.WAIT, holdDragStep(isArmed = false, isMarked = true, movedPx = 8f, slopPx = 8f))
        assertEquals(HoldDragStep.GIVE_UP, holdDragStep(isArmed = false, isMarked = false, movedPx = 9f, slopPx = 8f))
        assertEquals(HoldDragStep.ARM, holdDragStep(isArmed = false, isMarked = true, movedPx = 9f, slopPx = 8f))
        // The hold ended at the slop and took its mark away: the drag goes on by what was kept.
        assertEquals(HoldDragStep.ARM, holdDragStep(isArmed = true, isMarked = false, movedPx = 24f, slopPx = 8f))
        assertEquals(HoldDragStep.START, holdDragStep(isArmed = true, isMarked = false, movedPx = 25f, slopPx = 8f))
    }

    @Test
    fun `the travel of a drag adds every move, with no redraw in between`() {
        val travel = GridDragTravel()
        travel.offset += Offset(3f, 4f)
        travel.offset += Offset(1f, 1f)
        assertEquals(Offset(4f, 5f), travel.offset)
    }

    private companion object {
        const val CELL = "cell"
    }
}
