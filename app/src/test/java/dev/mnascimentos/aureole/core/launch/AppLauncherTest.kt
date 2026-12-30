package dev.mnascimentos.aureole.core.launch

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryEvent
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/** Runs on Robolectric only for the framework's exception classes and package manager; no ViewModel is built. */
@RunWith(RobolectricTestRunner::class)
class AppLauncherTest {

    private val telemetry = RecordingTelemetry()

    @Test
    fun `when the app starts, should answer opened and report nothing`() {
        val launcher = AppLauncher(FakeSystem(start = { true }), telemetry)

        assertEquals(LaunchResult.Opened, launcher.launch(LaunchTarget.App(MAIL), LaunchPlace.Home))
        assertTrue(telemetry.failures.isEmpty())
    }

    @Test
    fun `when the activity is gone and the app is not installed, should answer uninstalled`() {
        val system = FakeSystem(start = { throw ActivityNotFoundException("$MAIL/.Main") }, installed = emptySet())

        val result = AppLauncher(system, telemetry).launch(LaunchTarget.App(MAIL, "$MAIL.Main"), LaunchPlace.Folder)

        assertEquals(LaunchResult.Uninstalled, result)
        assertEquals(listOf("launch_folder" to "activity_not_found"), telemetry.failures)
    }

    @Test
    fun `when there is no launch intent and the app is not installed, should answer uninstalled`() {
        val system = FakeSystem(start = { false }, installed = emptySet())

        val result = AppLauncher(system, telemetry).launch(LaunchTarget.App(MAIL), LaunchPlace.QuickButton)

        assertEquals(LaunchResult.Uninstalled, result)
        assertEquals(listOf("launch_quick_button" to "no_intent"), telemetry.failures)
    }

    @Test
    fun `when an installed app refuses to open, should answer failed`() {
        val system = FakeSystem(start = { throw SecurityException("blocked $MAIL") }, installed = setOf(MAIL))

        val result = AppLauncher(system, telemetry).launch(LaunchTarget.App(MAIL), LaunchPlace.Home)

        assertEquals(LaunchResult.Failed, result)
        assertEquals(listOf("launch_home" to "security"), telemetry.failures)
    }

    @Test
    fun `when the system is not ready for a shortcut, should answer failed`() {
        val system = FakeSystem(start = { throw IllegalStateException("user locked") }, installed = setOf(MAIL))

        val result = AppLauncher(system, telemetry).launch(LaunchTarget.App(MAIL), LaunchPlace.AppShortcut)

        assertEquals(LaunchResult.Failed, result)
        assertEquals(listOf("launch_app_shortcut" to "illegal_state"), telemetry.failures)
    }

    @Test
    fun `when the assistant or a system shortcut does not open, should answer failed with no package to check`() {
        val system = FakeSystem(start = { throw ActivityNotFoundException() }, installed = emptySet())
        val launcher = AppLauncher(system, telemetry)

        assertEquals(LaunchResult.Failed, launcher.launch(LaunchTarget.Assistant, LaunchPlace.QuickButton))
        assertEquals(LaunchResult.Failed, launcher.launch(LaunchTarget.SystemIntent("Clock"), LaunchPlace.Clock))
        assertNull(LaunchTarget.Assistant.packageName)
        assertNull(LaunchTarget.SystemIntent("Clock").packageName)
    }

    @Test
    fun `the crash report never carries the package name`() {
        val system = FakeSystem(start = { throw ActivityNotFoundException(MAIL) }, installed = emptySet())

        AppLauncher(system, telemetry).launch(LaunchTarget.App(MAIL), LaunchPlace.Home)

        assertFalse(telemetry.failures.any { (place, error) -> MAIL in place || MAIL in error })
    }

    @Test
    fun `the android system opens an app by its activity in a new task`() {
        val context = RuntimeEnvironment.getApplication()
        val system = AndroidLaunchSystem(context)

        assertTrue(system.start(LaunchTarget.App(MAIL, "$MAIL.Main")))

        val started = shadowOf(context).nextStartedActivity
        assertEquals(ComponentName(MAIL, "$MAIL.Main"), started.component)
        assertTrue(started.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
    }

    @Test
    fun `the android system has nothing to start for an app with no launch screen or an unknown shortcut`() {
        val system = AndroidLaunchSystem(RuntimeEnvironment.getApplication())

        assertFalse(system.start(LaunchTarget.App("com.gone")))
        assertFalse(system.start(LaunchTarget.SystemIntent("Unknown")))
    }

    @Test
    fun `the android system knows which packages are installed`() {
        val context = RuntimeEnvironment.getApplication()
        val info = PackageInfo().apply {
            packageName = MAIL
            applicationInfo = ApplicationInfo().apply { packageName = MAIL }
        }
        shadowOf(context.packageManager).installPackage(info)
        val system = AndroidLaunchSystem(context)

        assertTrue(system.isInstalled(MAIL))
        assertFalse(system.isInstalled("com.gone"))
    }

    @Test
    fun `the android system starts the assistant`() {
        val context = RuntimeEnvironment.getApplication()

        assertTrue(AndroidLaunchSystem(context).start(LaunchTarget.Assistant))

        assertEquals(Intent.ACTION_VOICE_COMMAND, shadowOf(context).nextStartedActivity.action)
    }

    private class FakeSystem(
        private val start: () -> Boolean,
        private val installed: Set<String> = emptySet(),
    ) : LaunchSystem {
        override fun start(target: LaunchTarget): Boolean = start()
        override fun isInstalled(packageName: String): Boolean = packageName in installed
    }

    private class RecordingTelemetry : TelemetryLogger {
        val failures = mutableListOf<Pair<String, String>>()

        override fun logTlsPinningFailure(
            domain: String,
            reason: String,
            expectedPins: List<String>,
            details: Map<String, String>
        ) = Unit

        override fun logSecurityEvent(eventName: String, params: Map<String, String>) = Unit

        override fun logHandledFailure(place: String, errorType: String) {
            failures += place to errorType
        }

        override fun logDatabaseRecovery(
            event: DatabaseRecoveryEvent,
            fromVersion: Int,
            toVersion: Int,
            error: Throwable?
        ) = Unit
    }

    private companion object {
        const val MAIL = "com.example.mail"
    }
}
