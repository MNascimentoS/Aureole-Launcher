package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.repository.AppLaunchStorage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchResult
import dev.mnascimentos.aureole.core.launch.LaunchTarget
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.fakes.FakeTelemetry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Opening apps from the home on the plain JVM: a gone app is synced and what does not open is said. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeLaunchLogicTest {

    private val holder = HomeAreasHolder()
    private val apps = FakeApps()

    private fun TestScope.launcher() = HomeLaunchLogic(
        apps,
        HomeFeedback(holder, UndoController(), FakeTelemetry(), backgroundScope),
        backgroundScope
    )

    private val request = LaunchRequest(LaunchTarget.App(PACKAGE), LaunchPlace.QuickButton)

    @Test
    fun `an app that opens says nothing and syncs nothing`() = runTest {
        apps.result = LaunchResult.Opened

        assertEquals(LaunchResult.Opened, launcher().launch(request))
        runCurrent()

        assertTrue(apps.synced.isEmpty())
        assertNull(holder.mainState.value.undoSnackbar)
    }

    @Test
    fun `a gone app is synced and the notice says it`() = runTest {
        apps.result = LaunchResult.Uninstalled

        launcher().launch(request)
        runCurrent()

        assertEquals(listOf(PACKAGE), apps.synced)
        assertEquals(
            TextResource.fromResId(R.string.home_launch_app_uninstalled),
            holder.mainState.value.undoSnackbar?.message
        )
    }

    private class FakeApps : AppLaunchStorage {
        var result = LaunchResult.Opened
        val synced = mutableListOf<String>()

        override fun launch(target: LaunchTarget, place: LaunchPlace): LaunchResult = result

        override suspend fun syncPackage(packageName: String) {
            synced += packageName
        }
    }

    private companion object {
        const val PACKAGE = "dev.example.app"
    }
}
