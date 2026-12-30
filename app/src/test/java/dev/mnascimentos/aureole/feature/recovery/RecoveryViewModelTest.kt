package dev.mnascimentos.aureole.feature.recovery

import dev.mnascimentos.aureole.core.data.backup.DatabaseRecovery
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecoveryViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val recovery = FakeRecovery()
    private val viewModel = RecoveryViewModel(recovery, dispatcher)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun tryAgainRepeatsTheRestoreAndNeverStartsFresh() {
        viewModel.onTryAgain()

        assertEquals(1, recovery.retries)
        assertEquals(0, recovery.freshStarts)
        assertFalse(viewModel.uiState.value.isBusy)
    }

    @Test
    fun startFreshKeepsTheEmptyDatabaseAndNeverRetries() {
        viewModel.onStartFresh()

        assertEquals(1, recovery.freshStarts)
        assertEquals(0, recovery.retries)
        assertFalse(viewModel.uiState.value.isBusy)
    }

    @Test
    fun restoredNoticeIsAcknowledgedSoItShowsOnce() {
        recovery.state.value = DatabaseRecoveryState.Restored

        viewModel.onRestoredNoticeShown()

        assertEquals(DatabaseRecoveryState.Unchanged, viewModel.recoveryState.value)
    }

    @Test
    fun theStateFollowsTheRecoveryAfterATryAgainThatWorks() {
        recovery.state.value = DatabaseRecoveryState.Failed
        recovery.onRetry = { state.value = DatabaseRecoveryState.Restored }

        viewModel.onTryAgain()

        assertEquals(DatabaseRecoveryState.Restored, viewModel.recoveryState.value)
    }

    private class FakeRecovery : DatabaseRecovery {
        override val state = MutableStateFlow(DatabaseRecoveryState.Unchanged)
        var retries = 0
        var freshStarts = 0
        var onRetry: FakeRecovery.() -> Unit = {}

        override fun retry() {
            retries++
            onRetry()
        }

        override fun startFresh() {
            freshStarts++
            state.value = DatabaseRecoveryState.Unchanged
        }

        override fun acknowledgeRestored() {
            if (state.value == DatabaseRecoveryState.Restored) state.value = DatabaseRecoveryState.Unchanged
        }
    }
}
