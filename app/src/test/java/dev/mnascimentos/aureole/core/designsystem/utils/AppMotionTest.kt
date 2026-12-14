package dev.mnascimentos.aureole.core.designsystem.utils

import android.content.Context
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.MotionDurationScale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class AppMotionTest {

    private val context: Context = RuntimeEnvironment.getApplication()

    private fun setSystemScale(scale: Float) {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, scale)
        AppMotion.readSystemScale(context)
    }

    @After
    fun restore() {
        AppMotion.isDisabled = false
        setSystemScale(1f)
    }

    @Test
    fun `follows the scale of the system until it is disabled in the app`() {
        setSystemScale(0.5f)
        assertEquals(0.5f, AppMotion.durationScale.scaleFactor)
        assertTrue(AppMotion.areAnimationsEnabled)

        AppMotion.isDisabled = true
        assertEquals(0f, AppMotion.durationScale.scaleFactor)
        assertFalse(AppMotion.areAnimationsEnabled)
    }

    @Test
    fun `the animations of an activity run on the scale of the app`() {
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).create()
        val activity = controller.get()
        // What the effects of its compositions, and so their animations, run on.
        val scale = activity.motionCompositionContext().effectCoroutineContext[MotionDurationScale]

        AppMotion.isDisabled = true
        assertEquals(0f, scale?.scaleFactor)
        AppMotion.isDisabled = false
        assertEquals(1f, scale?.scaleFactor)
        controller.destroy()
    }
}
