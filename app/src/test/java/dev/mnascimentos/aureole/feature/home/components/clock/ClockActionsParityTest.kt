package dev.mnascimentos.aureole.feature.home.components.clock

import android.app.Application
import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.ClockSettings
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.fakes.homeStateRepository
import dev.mnascimentos.aureole.fakes.loadedGridRepository
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.closeEditClockBottomSheet
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.openEditClockBottomSheet
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.resetClockSettings
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockFontFamily
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockStyle
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.extensions.onUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateClockState
import dev.mnascimentos.aureole.feature.home.model.HomeRepositories
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * The clock editor's actions end in the same state: opening keeps a snapshot, closing with another look offers an
 * undo that puts the snapshot back, and the reset of the settings clock brings the factory look to state and prefs.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ClockActionsParityTest {

    private val context: Application = RuntimeEnvironment.getApplication()
    private val settingsRepository = SettingsRepository(context)
    private val gridRepository = loadedGridRepository(context)
    private val viewModels = mutableListOf<HomeViewModel>()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        settingsRepository.clock.resetClockSettings()
    }

    @After
    fun tearDown() {
        viewModels.forEach { runBlocking { it.viewModelScope.coroutineContext.job.cancelAndJoin() } }
        settingsRepository.clock.resetClockSettings()
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HomeViewModel = HomeViewModel(
        HomeRepositories(
            appRepository = AppRepository(context),
            widgetRepository = WidgetRepository(context),
            settingsRepository = settingsRepository,
            folderRepository = FolderRepository(context),
            favoriteContainerRepository = FavoriteContainerRepository(context, settingsRepository),
            containerRepository = ContainerRepository(context),
            gridRepository = gridRepository,
            homeStateRepository = homeStateRepository(context, gridRepository, settingsRepository),
            clockConfigRepository = ClockConfigRepository(context, gridRepository, settingsRepository)
        ),
        gridLoadDispatcher = UnconfinedTestDispatcher()
    ).also { viewModels += it }.apply {
        updateUiState { it.copy(onboarding = OnboardingUiState(stage = OnboardingStage.COMPLETED)) }
    }

    @Test
    fun `closing the settings clock editor with a new font offers an undo that brings the old font back`() {
        val vm = createViewModel()

        vm.openEditClockBottomSheet()
        val opened = vm.clockState.value
        assertTrue(opened.showEditClockBottomSheet)
        assertNull(opened.editingClockId)
        assertEquals(ClockConfig.DEFAULT_FONT_FAMILY, opened.editingClockSnapshot?.fontFamily)

        vm.updateClockFontFamily(FONT)
        assertEquals(FONT, vm.clockState.value.clockFontFamily)
        assertEquals(FONT, settingsRepository.clock.clockFontFamily)

        vm.closeEditClockBottomSheet()
        val closed = vm.clockState.value
        assertFalse(closed.showEditClockBottomSheet)
        assertNull(closed.editingClockSnapshot)
        assertNotNull(vm.uiState.value.undoSnackbar)

        vm.onUndo()
        assertEquals(ClockConfig.DEFAULT_FONT_FAMILY, vm.clockState.value.clockFontFamily)
        assertEquals(ClockConfig.DEFAULT_FONT_FAMILY, settingsRepository.clock.clockFontFamily)
    }

    @Test
    fun `closing the editor without a change offers no undo`() {
        val vm = createViewModel()

        vm.openEditClockBottomSheet()
        vm.closeEditClockBottomSheet()

        assertNull(vm.uiState.value.undoSnackbar)
    }

    @Test
    fun `editing a clock of the grid changes only its own config`() {
        val vm = createViewModel()
        vm.areasHolder.updateClockState { it.copy(clockConfigs = mapOf(CLOCK_ID to ClockConfig())) }

        vm.openEditClockBottomSheet(CLOCK_ID)
        vm.updateClockStyle(STYLE)

        val state = vm.clockState.value
        assertEquals(STYLE, state.clockConfigs.getValue(CLOCK_ID).style)
        assertEquals(ClockSettings.DEFAULT_CLOCK_STYLE, state.clockStyle)
        assertEquals(CLOCK_ID, state.editingClockId)

        vm.closeEditClockBottomSheet()
        vm.onUndo()
        assertEquals(ClockConfig.DEFAULT_STYLE, vm.clockState.value.clockConfigs.getValue(CLOCK_ID).style)
    }

    @Test
    fun `the reset of the settings clock puts the factory look in the state and in the settings`() {
        val vm = createViewModel()
        vm.openEditClockBottomSheet()
        vm.updateClockFontFamily(FONT)
        vm.updateClockStyle(STYLE)

        vm.resetClockSettings()

        val state = vm.clockState.value
        assertEquals(ClockSettings.DEFAULT_CLOCK_FONT_FAMILY, state.clockFontFamily)
        assertEquals(ClockSettings.DEFAULT_CLOCK_STYLE, state.clockStyle)
        assertEquals(ClockSettings.DEFAULT_CLOCK_FONT_FAMILY, settingsRepository.clock.clockFontFamily)
        assertTrue(state.showEditClockBottomSheet)
    }

    private companion object {
        const val FONT = "Montserrat"
        const val STYLE = "Greeting"
        const val CLOCK_ID = "clock_a"
    }
}
