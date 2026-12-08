package dev.mnascimentos.aureole.core.designsystem.model

import androidx.compose.runtime.MonotonicFrameClock
import dev.mnascimentos.aureole.core.designsystem.utils.expandFractionOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val FRAME_NANOS = 16_000_000L
private val BOUNDS = SheetBounds(restMaxPx = 600f, expandedPx = 900f)
private val ELASTIC_BOUNDS = SheetBounds(
    restMaxPx = 600f,
    expandedPx = 900f,
    elasticLimitPx = 64f,
    bouncePx = 24f,
    fitSlackPx = 8f
)

@OptIn(ExperimentalCoroutinesApi::class)
class OverlaySheetMotionTest {

    private val expandedChanges = mutableListOf<Boolean>()
    private var dismissCount = 0
    private var tickCount = 0
    private val events = OverlaySheetEvents(
        onExpandedChanged = { expandedChanges += it },
        onDismiss = { dismissCount++ },
        onTick = { tickCount++ }
    )

    private fun controller(motion: OverlaySheetMotion, isExpanded: Boolean = false, scope: TestScope = TestScope()) =
        OverlaySheetController(motion, BOUNDS, isExpanded, events, scope, density = 1f)

    @Test
    fun `when rest is not measured yet, should fall back to the rest maximum`() {
        val motion = OverlaySheetMotion()
        assertEquals(600f, motion.restOrFallback(BOUNDS))
        motion.restHeight = 400f
        assertEquals(400f, motion.restOrFallback(BOUNDS))
        motion.restHeight = 700f
        assertEquals(600f, motion.restOrFallback(BOUNDS))
    }

    @Test
    fun `when settled, should hug at rest and fix the height when expanded`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        assertNull(motion.fixedHeight(isExpanded = false, bounds = BOUNDS))
        assertEquals(900f, motion.fixedHeight(isExpanded = true, bounds = BOUNDS))
        assertEquals(400f, motion.currentHeight(isExpanded = false, bounds = BOUNDS))
        assertEquals(0f, motion.translation(BOUNDS))
    }

    @Test
    fun `when dragged below rest, should keep rest height and slide down`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        motion.dragBy(delta = 100f, isExpanded = false, bounds = BOUNDS)
        assertEquals(300f, motion.pinnedHeight)
        assertEquals(400f, motion.fixedHeight(isExpanded = false, bounds = BOUNDS))
        assertEquals(100f, motion.translation(BOUNDS))
    }

    @Test
    fun `when dragged past the edges, should clamp between zero and expanded`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        motion.dragBy(delta = -2000f, isExpanded = false, bounds = BOUNDS)
        assertEquals(900f, motion.pinnedHeight)
        motion.dragBy(delta = 5000f, isExpanded = false, bounds = BOUNDS)
        assertEquals(0f, motion.pinnedHeight)
    }

    @Test
    fun `when dragging crosses rest or expanded, should tick once per detent`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        val controller = controller(motion)
        controller.onDrag(-100f)
        assertEquals(0, tickCount)
        controller.onDrag(-450f)
        assertEquals(1, tickCount)
        controller.onDrag(500f)
        assertEquals(2, tickCount)
    }

    @Test
    fun `when released low, should dismiss without changing height state`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        val controller = controller(motion)
        controller.onDrag(200f)
        assertTrue(controller.isHeld)
        controller.onRelease(velocityPx = 0f)
        assertEquals(1, dismissCount)
        assertTrue(expandedChanges.isEmpty())
    }

    @Test
    fun `when released near expanded, should expand and tick`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        val controller = controller(motion)
        controller.onDrag(-450f)
        tickCount = 0
        controller.onRelease(velocityPx = 0f)
        assertEquals(listOf(true), expandedChanges)
        assertTrue(controller.isExpanded)
        assertEquals(1, tickCount)
        assertFalse(controller.isHeld)
    }

    @Test
    fun `when flung down from expanded, should collapse to rest`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        val controller = controller(motion, isExpanded = true)
        controller.onDrag(20f)
        controller.onRelease(velocityPx = 2000f)
        assertEquals(listOf(false), expandedChanges)
    }

    @Test
    fun `when density is converted, should compare velocity in dp per second`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        val controller = OverlaySheetController(motion, BOUNDS, false, events, TestScope(), density = 4f)
        controller.onDrag(-10f)
        controller.onRelease(velocityPx = -1000f)
        assertEquals(listOf(false), expandedChanges)
    }

    @Test
    fun `when toggled, should switch between rest and expanded`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        val controller = controller(motion)
        controller.toggle()
        controller.toggle()
        assertEquals(listOf(true, false), expandedChanges)
        assertEquals(2, tickCount)
    }

    @Test
    fun `when nested scroll moves the sheet, should report the consumed part`() {
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        val controller = controller(motion)
        assertEquals(-100f, controller.scrollBy(-100f))
        assertEquals(500f, controller.currentHeight())
        assertEquals(-400f, controller.scrollBy(-1000f))
        assertEquals(900f, controller.expandedHeight())
        assertEquals(900f, controller.scrollBy(2000f))
    }

    @Test
    fun `when drag starts during a settle, should cancel the animation`() {
        val scope = TestScope(StandardTestDispatcher())
        val motion = OverlaySheetMotion().apply { restHeight = 400f }
        val controller = controller(motion, scope = scope)
        controller.toggle()
        assertTrue(motion.settleJob?.isActive == true)
        controller.onDragStarted()
        assertTrue(motion.settleJob?.isCancelled == true)
    }

    @Test
    fun `when height animation ends, should unpin the sheet`() = runTest {
        val motion = OverlaySheetMotion()
        var frame = 0L
        val clock = object : MonotonicFrameClock {
            override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R {
                frame += FRAME_NANOS
                return onFrame(frame)
            }
        }
        withContext(clock) { motion.animateHeight(from = 400f, to = 900f) }
        assertNull(motion.pinnedHeight)
    }

    private fun fittingMotion() = OverlaySheetMotion().apply {
        restHeight = 400f
        contentFullHeight = 400f
    }

    private fun fittingController(motion: OverlaySheetMotion, scope: TestScope = TestScope()) =
        OverlaySheetController(motion, ELASTIC_BOUNDS, false, events, scope, density = 1f)

    @Test
    fun `when the content fits, should not expand`() {
        val motion = fittingMotion()
        assertFalse(motion.canExpand(ELASTIC_BOUNDS))
        assertNull(motion.expandedHeight(ELASTIC_BOUNDS))
        assertEquals(400f, motion.settledHeight(isExpanded = true, bounds = ELASTIC_BOUNDS))
    }

    @Test
    fun `when a little content is below, should expand only to the content`() {
        val motion = OverlaySheetMotion().apply {
            restHeight = 400f
            contentFullHeight = 700f
        }
        assertEquals(700f, motion.expandedHeight(ELASTIC_BOUNDS))
        assertEquals(700f, motion.fixedHeight(isExpanded = true, bounds = ELASTIC_BOUNDS))
        motion.dragBy(delta = -2000f, isExpanded = false, bounds = ELASTIC_BOUNDS)
        assertEquals(700f, motion.pinnedHeight)
    }

    @Test
    fun `when the content fits and is pulled up, should stretch below the elastic limit`() {
        val motion = fittingMotion()
        motion.dragBy(delta = -30f, isExpanded = false, bounds = ELASTIC_BOUNDS)
        val small = motion.pinnedHeight!!
        motion.dragBy(delta = -5000f, isExpanded = false, bounds = ELASTIC_BOUNDS)
        val large = motion.pinnedHeight!!
        assertTrue(small > 400f && small < 430f)
        assertTrue(large > small && large < 400f + ELASTIC_BOUNDS.elasticLimitPx)
    }

    @Test
    fun `when the stretched sheet is pulled back down, should follow the finger back to rest`() {
        val motion = fittingMotion()
        motion.dragBy(delta = -100f, isExpanded = false, bounds = ELASTIC_BOUNDS)
        motion.dragBy(delta = 100f, isExpanded = false, bounds = ELASTIC_BOUNDS)
        assertEquals(400f, motion.pinnedHeight!!, 0.5f)
        motion.dragBy(delta = 50f, isExpanded = false, bounds = ELASTIC_BOUNDS)
        assertEquals(350f, motion.pinnedHeight!!, 0.5f)
    }

    @Test
    fun `when the content fits, stretching and releasing should not tick nor expand`() {
        val scope = TestScope(StandardTestDispatcher())
        val motion = fittingMotion()
        val controller = fittingController(motion, scope)
        controller.onDrag(-300f)
        controller.onRelease(velocityPx = 0f)
        assertEquals(0, tickCount)
        assertTrue(expandedChanges.isEmpty())
        assertFalse(controller.isExpanded)
        assertTrue(motion.settleJob?.isActive == true)
    }

    @Test
    fun `when the content fits and is flung up, should bounce back without expanding`() {
        val motion = fittingMotion()
        val controller = fittingController(motion)
        controller.onDrag(-10f)
        controller.onRelease(velocityPx = -3000f)
        assertTrue(expandedChanges.isEmpty())
        assertEquals(0, tickCount)
        assertEquals(0, dismissCount)
    }

    @Test
    fun `when the content fits and is double tapped, should bounce and stay at rest`() {
        val motion = fittingMotion()
        val controller = fittingController(motion)
        controller.toggle()
        assertFalse(controller.isExpanded)
        assertTrue(expandedChanges.isEmpty())
        assertEquals(0, tickCount)
    }

    @Test
    fun `when the content fits and is pulled down, should still dismiss`() {
        val motion = fittingMotion()
        val controller = fittingController(motion)
        controller.onDrag(300f)
        controller.onRelease(velocityPx = 0f)
        assertEquals(1, dismissCount)
    }

    @Test
    fun `when the stretch springs back, should end at rest and unpin`() = runTest {
        val motion = fittingMotion()
        var frame = 0L
        val clock = object : MonotonicFrameClock {
            override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R {
                frame += FRAME_NANOS
                return onFrame(frame)
            }
        }
        withContext(clock) { motion.animateSpringBack(from = 430f, peak = 440f, rest = 400f) }
        assertNull(motion.pinnedHeight)
    }

    @Test
    fun `when stretched, the preview should not fade`() {
        val motion = fittingMotion()
        motion.dragBy(delta = -200f, isExpanded = false, bounds = ELASTIC_BOUNDS)
        assertEquals(0f, expandFractionOf(motion, isExpanded = false, bounds = ELASTIC_BOUNDS))
        val expandable = OverlaySheetMotion().apply { restHeight = 400f }
        expandable.dragBy(delta = -250f, isExpanded = false, bounds = ELASTIC_BOUNDS)
        assertEquals(0.5f, expandFractionOf(expandable, isExpanded = false, bounds = ELASTIC_BOUNDS), 0.001f)
    }

    @Test
    fun `expanded, content that now fits asks to settle again from the old expanded height (RF-21)`() {
        val motion = OverlaySheetMotion().apply { restHeight = 500f }
        motion.updateContentFullHeight(800f, BOUNDS, resettles = false)

        motion.updateContentFullHeight(450f, BOUNDS, resettles = true)

        assertEquals(800f, motion.pendingResettleFrom)
        // Held at the old height until the settle starts: no frame at the new height first.
        assertEquals(800f, motion.fixedHeight(isExpanded = true, bounds = BOUNDS))
        assertFalse(motion.canExpand(BOUNDS))
    }

    @Test
    fun `a sheet that does not follow its content, or keeps its height, asks nothing`() {
        val motion = OverlaySheetMotion().apply { restHeight = 500f }
        motion.updateContentFullHeight(800f, BOUNDS, resettles = false)

        motion.updateContentFullHeight(450f, BOUNDS, resettles = false)
        assertNull(motion.pendingResettleFrom)

        motion.updateContentFullHeight(450f, BOUNDS, resettles = true)
        assertNull(motion.pendingResettleFrom)
        assertNull(motion.pinnedHeight)
    }

    @Test
    fun `resettle animates from the old height back to rest when the content fits`() {
        val motion = OverlaySheetMotion().apply { restHeight = 500f }
        motion.updateContentFullHeight(450f, BOUNDS, resettles = false)
        val controller = controller(motion, isExpanded = true)

        controller.resettleFrom(motion, from = 800f)

        assertEquals(800f, motion.pinnedHeight)
        assertEquals(listOf(false), expandedChanges)
        assertFalse(controller.isExpanded)
    }

    @Test
    fun `resettle keeps the measured rest height, so the preview stays and the sheet still bounces`() {
        // The clock sheet rests taller than its content (the tallest tab of the session): the rest height is the
        // measured one, not the content's, or the sheet at rest reads as expanded (clock-round-13 RF-13).
        val motion = OverlaySheetMotion().apply { restHeight = 500f }
        motion.updateContentFullHeight(450f, BOUNDS, resettles = false)
        val controller = controller(motion, isExpanded = true)

        controller.resettleFrom(motion, from = 800f)

        assertEquals(500f, motion.settledHeight(isExpanded = false, bounds = BOUNDS))
        assertFalse(motion.canExpand(BOUNDS))
    }

    @Test
    fun `collapse takes an expanded sheet back to rest from where it is (D-18)`() {
        val motion = OverlaySheetMotion().apply { restHeight = 500f }
        val controller = controller(motion, isExpanded = true)

        controller.collapseToRest(motion)

        // Held at the expanded height until the settle starts: no frame at rest first.
        assertEquals(900f, motion.pinnedHeight)
        assertEquals(listOf(false), expandedChanges)
        assertFalse(controller.isExpanded)
        assertEquals(500f, motion.settledHeight(isExpanded = false, bounds = BOUNDS))
    }

    @Test
    fun `collapse at rest does nothing`() {
        val motion = OverlaySheetMotion().apply { restHeight = 500f }
        val controller = controller(motion)

        controller.collapseToRest(motion)

        assertNull(motion.pinnedHeight)
        assertTrue(expandedChanges.isEmpty())
        assertEquals(0, tickCount)
    }

    @Test
    fun `how much the sheet grows is its expanded height less the rest height (D-19)`() {
        val motion = OverlaySheetMotion().apply { restHeight = 600f }
        motion.updateContentFullHeight(630f, BOUNDS, resettles = false)
        assertEquals(30f, motion.expandGrowth(BOUNDS), 0.001f)

        motion.updateContentFullHeight(600f, BOUNDS, resettles = false)
        assertEquals(0f, motion.expandGrowth(BOUNDS), 0f)
    }

    @Test
    fun `content that passes rest only by its end margin does not expand the sheet (D-19)`() {
        // Slack of 8 plus an end margin of 16.
        val bounds = BOUNDS.copy(fitSlackPx = 24f)
        val motion = OverlaySheetMotion().apply { restHeight = 600f }

        motion.updateContentFullHeight(617f, bounds, resettles = false)
        assertFalse(motion.canExpand(bounds))
        assertEquals(0f, expandFractionOf(motion, isExpanded = true, bounds = bounds))

        motion.updateContentFullHeight(630f, bounds, resettles = false)
        assertTrue(motion.canExpand(bounds))
    }
}
