package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.fakes.FakeTelemetry
import dev.mnascimentos.aureole.fakes.RefusedWrite
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The snackbar of the home on the plain JVM: undo offers, notices and the "Try again" of a refused write. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeFeedbackTest {

    private val holder = HomeAreasHolder()
    private val controller = UndoController()
    private val telemetry = FakeTelemetry()

    private fun TestScope.feedback() = HomeFeedback(holder, controller, telemetry, backgroundScope)

    private val snackbar get() = holder.mainState.value.undoSnackbar

    private fun inOnboarding() = holder.updateRaw {
        it.copy(main = it.main.copy(onboarding = it.main.onboarding.copy(stage = OnboardingStage.CHECKLIST)))
    }

    @Test
    fun `an undo shows in the snackbar and undoing runs it and clears the offer`() = runTest {
        val feedback = feedback()
        var undone = false

        feedback.showUndo(MESSAGE) { undone = true }
        assertEquals(MESSAGE, snackbar?.message)

        feedback.onUndo()
        assertTrue(undone)
        assertNull(snackbar)
    }

    @Test
    fun `during the onboarding no undo shows and the offer is let go at once`() = runTest {
        inOnboarding()
        var discarded = false

        feedback().offerUndo(MESSAGE, onDiscard = { discarded = true }) {}

        assertNull(snackbar)
        assertTrue(discarded)
    }

    @Test
    fun `a notice shows during the onboarding too, with no button`() = runTest {
        inOnboarding()

        feedback().showNotice(MESSAGE)

        assertEquals(MESSAGE, snackbar?.message)
        assertEquals(false, snackbar?.hasAction)
    }

    @Test
    fun `an expired offer leaves the snackbar and lets the offer go`() = runTest {
        val feedback = feedback()
        var discarded = false
        feedback.showUndo(MESSAGE, onDiscard = { discarded = true }) {}

        feedback.onUndoExpired(snackbar!!.id)

        assertNull(snackbar)
        assertTrue(discarded)
    }

    @Test
    fun `a saved write runs what follows it and shows nothing`() = runTest {
        var saved = false

        feedback().saveOrOfferRetry(place = "test", onSaved = { saved = true }) {}
        runCurrent()

        assertTrue(saved)
        assertNull(snackbar)
    }

    @Test
    fun `a refused write puts the screen back and offers Try again, which repeats it`() = runTest {
        var attempts = 0
        var putBack = 0
        var refuse = true

        feedback().saveOrOfferRetry(place = "test", onFailed = { putBack++ }) {
            attempts++
            if (refuse) throw RefusedWrite()
        }
        runCurrent()

        assertEquals(1, putBack)
        assertEquals(TextResource.fromResId(R.string.home_save_changes_failed), snackbar?.message)
        assertEquals(TextResource.fromResId(R.string.home_save_retry), snackbar?.actionLabel)
        assertEquals(listOf("save_test" to "RefusedWrite"), telemetry.failures)

        refuse = false
        feedback().onUndo()
        runCurrent()

        assertEquals(2, attempts)
        assertNull(snackbar)
    }

    @Test
    fun `Try again shows during the onboarding too`() = runTest {
        inOnboarding()

        feedback().saveOrOfferRetry(place = "test", message = MESSAGE) { throw RefusedWrite() }
        runCurrent()

        assertEquals(MESSAGE, snackbar?.message)
        assertFalse(snackbar?.actionLabel == null)
    }

    private companion object {
        val MESSAGE = TextResource.fromResId(R.string.undo_font_changed)
    }
}
