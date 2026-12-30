package dev.mnascimentos.aureole.feature.home.components.clock

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.provider.AlarmClock
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.launch.AndroidLaunchSystem
import dev.mnascimentos.aureole.core.launch.AppLauncher
import dev.mnascimentos.aureole.core.telemetry.DefaultTelemetryLogger
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ClockTapTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val application: Application = RuntimeEnvironment.getApplication()
    private var editorOpened = false

    private fun showClock() {
        val launcher = AppLauncher(AndroidLaunchSystem(application), DefaultTelemetryLogger())
        val actions = createDefaultHomeScreenActions().copy(
            onOpenEditClockBottomSheet = { editorOpened = true },
            onLaunch = { launcher.launch(it.target, it.place) }
        )
        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(LocalHomeActions provides actions) { ClockContainer() }
            }
        }
    }

    private fun installClock(hasStartScreen: Boolean) {
        val alarms = ComponentName(CLOCK_PACKAGE, "$CLOCK_PACKAGE.Alarms")
        val start = ComponentName(CLOCK_PACKAGE, "$CLOCK_PACKAGE.Main")
        shadowOf(application.packageManager).apply {
            addActivityIfNotPresent(alarms)
            addIntentFilterForActivity(
                alarms,
                IntentFilter(AlarmClock.ACTION_SHOW_ALARMS).apply { addCategory(Intent.CATEGORY_DEFAULT) }
            )
            if (hasStartScreen) {
                addActivityIfNotPresent(start)
                addIntentFilterForActivity(
                    start,
                    IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
                )
            }
        }
    }

    private fun tap(): Intent? {
        composeTestRule.onRoot().performClick()
        composeTestRule.waitForIdle()
        return shadowOf(application).nextStartedActivity
    }

    @Test
    fun `when the clock is tapped, should open the start screen of the clock app`() {
        installClock(hasStartScreen = true)
        showClock()

        assertEquals("$CLOCK_PACKAGE.Main", tap()?.component?.className)
    }

    @Test
    fun `when the clock app has no start screen, should ask the system to show the alarms`() {
        installClock(hasStartScreen = false)
        showClock()

        assertEquals(AlarmClock.ACTION_SHOW_ALARMS, tap()?.action)
    }

    @Test
    fun `when the clock is held, should open its editor and not the clock app`() {
        installClock(hasStartScreen = true)
        showClock()

        composeTestRule.onRoot().performTouchInput { longClick() }
        composeTestRule.waitForIdle()

        assertTrue(editorOpened)
        assertNull(shadowOf(application).nextStartedActivity)
    }

    private companion object {
        const val CLOCK_PACKAGE = "com.example.clock"
    }
}
