package dev.mnascimentos.aureole.core.undo

import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UndoControllerTest {

    private val controller = UndoController()

    @Test
    fun `show publishes a state with the message and the default 4 s duration`() {
        controller.show(TextResource.fromString("A")) {}

        val state = controller.state.value
        assertNotNull(state)
        assertEquals(TextResource.fromString("A"), state?.message)
        assertEquals(4000L, state?.durationMs)
    }

    @Test
    fun `the button says Undo unless the offer names it, as Try again does`() {
        controller.show(TextResource.fromString("A")) {}
        assertNull(controller.state.value?.actionLabel)

        var retried = false
        controller.show(TextResource.fromString("B"), TextResource.fromString("Try again")) { retried = true }
        assertEquals(TextResource.fromString("Try again"), controller.state.value?.actionLabel)

        controller.undo()
        assertEquals(true, retried)
    }

    @Test
    fun `show replaces the previous offer and drops its undo`() {
        var firstUndone = false
        var secondUndone = false
        controller.show(TextResource.fromString("A")) { firstUndone = true }
        controller.show(TextResource.fromString("B")) { secondUndone = true }

        assertEquals(TextResource.fromString("B"), controller.state.value?.message)
        controller.undo()

        assertEquals(false, firstUndone)
        assertEquals(true, secondUndone)
    }

    @Test
    fun `show with a new offer gets a different id`() {
        controller.show(TextResource.fromString("A")) {}
        val firstId = controller.state.value?.id
        controller.show(TextResource.fromString("A")) {}

        assertNotEquals(firstId, controller.state.value?.id)
    }

    @Test
    fun `undo runs the pending action once and clears the state`() {
        var count = 0
        controller.show(TextResource.fromString("A")) { count++ }

        controller.undo()
        controller.undo()

        assertEquals(1, count)
        assertNull(controller.state.value)
    }

    @Test
    fun `undo without a pending offer does nothing`() {
        controller.undo()

        assertNull(controller.state.value)
    }

    @Test
    fun `expire with the current id clears the offer and its undo`() {
        var count = 0
        controller.show(TextResource.fromString("A")) { count++ }
        val id = controller.state.value!!.id

        controller.expire(id)
        controller.undo()

        assertNull(controller.state.value)
        assertEquals(0, count)
    }

    @Test
    fun `expire with a stale id keeps the current offer`() {
        controller.show(TextResource.fromString("A")) {}
        val staleId = controller.state.value!!.id
        controller.show(TextResource.fromString("B")) {}

        controller.expire(staleId)

        assertEquals(TextResource.fromString("B"), controller.state.value?.message)
    }

    @Test
    fun `a notice has no button and drops the pending undo`() {
        var count = 0
        controller.show(TextResource.fromString("A")) { count++ }

        controller.showNotice(TextResource.fromString("No room"))
        val notice = controller.state.value
        controller.undo()

        assertEquals(TextResource.fromString("No room"), notice?.message)
        assertEquals(false, notice?.hasAction)
        assertEquals(0, count)
    }

    @Test
    fun `an offer that expires lets go of what it kept, once`() {
        var discarded = 0
        controller.show(TextResource.fromString("A"), onDiscard = { discarded++ }) {}
        val id = requireNotNull(controller.state.value).id

        controller.expire(id)
        controller.expire(id)

        assertEquals(1, discarded)
    }

    @Test
    fun `an offer replaced by another or by a notice lets go of what it kept`() {
        var discarded = 0
        controller.show(TextResource.fromString("A"), onDiscard = { discarded++ }) {}
        controller.show(TextResource.fromString("B"), onDiscard = { discarded++ }) {}
        assertEquals(1, discarded)

        controller.showNotice(TextResource.fromString("No room"))
        assertEquals(2, discarded)
    }

    @Test
    fun `an offer that is undone keeps what it kept`() {
        var discarded = false
        var undone = false
        controller.show(TextResource.fromString("A"), onDiscard = { discarded = true }) { undone = true }

        controller.undo()
        controller.showNotice(TextResource.fromString("Later"))

        assertEquals(true, undone)
        assertEquals(false, discarded)
    }
}
