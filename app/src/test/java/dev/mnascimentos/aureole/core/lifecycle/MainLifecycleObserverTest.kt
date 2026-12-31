package dev.mnascimentos.aureole.core.lifecycle

import android.content.Context
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.fakes.homeStateRepository
import dev.mnascimentos.aureole.fakes.loadedGridRepository
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.model.HomeRepositories
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class MainLifecycleObserverTest {

    private lateinit var context: Context
    private lateinit var viewModel: HomeViewModel
    private lateinit var observer: MainLifecycleObserver
    private var wasResumedCalled = false

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        val settingsRepository = SettingsRepository(context)
        val appRepository = AppRepository(context)
        val widgetRepository = WidgetRepository(context)
        val containerRepository = ContainerRepository(context)
        val folderRepository = FolderRepository(context)
        val favoriteContainerRepository = FavoriteContainerRepository(context, settingsRepository)
        val gridRepository = loadedGridRepository(context)

        viewModel = HomeViewModel(
            HomeRepositories(
                appRepository = appRepository,
                widgetRepository = widgetRepository,
                settingsRepository = settingsRepository,
                folderRepository = folderRepository,
                favoriteContainerRepository = favoriteContainerRepository,
                containerRepository = containerRepository,
                gridRepository = gridRepository,
                homeStateRepository = homeStateRepository(context, gridRepository, settingsRepository),
                clockConfigRepository = ClockConfigRepository(context, gridRepository, settingsRepository),
            )
        )

        observer = MainLifecycleObserver(
            context = context,
            viewModel = viewModel,
            onResumed = { wasResumedCalled = true },
        )
    }

    @After
    fun tearDown() = runBlocking(Dispatchers.IO) {
        AppDatabase.getInstance(context).clearAllTables()
    }

    @Test
    fun `when onResume triggered, should load data and invoke onResumed callback`() {
        val dummyOwner = object : LifecycleOwner {
            override val lifecycle: Lifecycle
                get() = error("Not needed")
        }

        observer.onResume(dummyOwner)

        assertTrue(wasResumedCalled)
    }

    @Test
    fun `when resumed on a fresh install, should start the welcome without release notes`() {
        val dummyOwner = object : LifecycleOwner {
            override val lifecycle: Lifecycle
                get() = error("Not needed")
        }

        observer.onResume(dummyOwner)

        assertEquals(OnboardingStage.WELCOME, viewModel.uiState.value.onboarding.stage)
        assertFalse(viewModel.systemState.value.showReleaseNotesBottomSheet)
    }
}
