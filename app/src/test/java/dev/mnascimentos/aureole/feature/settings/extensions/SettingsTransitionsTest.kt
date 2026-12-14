package dev.mnascimentos.aureole.feature.settings.extensions

import android.app.Activity
import android.os.Build
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.utils.AppMotion
import dev.mnascimentos.aureole.feature.settings.SettingsActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class SettingsTransitionsTest {

    @After
    fun restore() {
        AppMotion.isDisabled = false
    }

    private fun open(check: (Activity) -> Unit) {
        val controller = Robolectric.buildActivity(Activity::class.java).create()
        controller.get().openAureoleSettings()
        assertEquals(
            SettingsActivity::class.java.name,
            shadowOf(controller.get()).nextStartedActivity.component?.className
        )
        check(controller.get())
        controller.destroy()
    }

    @Test
    fun `from Android 11 on the settings grow over the home`() = open { assertTrue(canRevealSettings) }

    @Test
    @Config(sdk = [Build.VERSION_CODES.P])
    fun `before Android 11 they rise into place and go back down`() = open { activity ->
        assertFalse(canRevealSettings)

        activity.finish()
        activity.applySettingsCloseTransition()
        assertEquals(R.anim.settings_close, shadowOf(activity).pendingTransitionExitAnimationResourceId)

        AppMotion.isDisabled = true
        activity.applySettingsCloseTransition()
        assertEquals(0, shadowOf(activity).pendingTransitionExitAnimationResourceId)
    }
}
