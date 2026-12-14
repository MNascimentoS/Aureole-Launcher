package dev.mnascimentos.aureole.core.designsystem.utils

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.createLifecycleAwareWindowRecomposer

/**
 * Whether the app animates: "Disable animations" (Settings › Behavior, D-51) on top of the system's own setting. Every
 * Compose animation of an activity made with [motionCompositionContext] follows it through [durationScale]; what runs
 * on its own (a frame loop, a press pose, a hold's waves) asks [areAnimationsEnabled].
 */
object AppMotion {
    /** The setting of the app. Set when the app starts and whenever the switch changes. */
    var isDisabled by mutableStateOf(false)

    private var systemScale by mutableFloatStateOf(1f)

    /** False with the app's switch on or with "Remove animations" on in the system. */
    val areAnimationsEnabled: Boolean
        get() = !isDisabled && ValueAnimator.areAnimatorsEnabled()

    /** Length of every animation: 0 (straight to the end) with them disabled, else the scale of the system. */
    val durationScale: MotionDurationScale = object : MotionDurationScale {
        override val scaleFactor: Float
            get() = if (isDisabled) 0f else systemScale
    }

    /** Reads the animation scale of the system again: it can only change outside the app. */
    fun readSystemScale(context: Context) {
        systemScale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
    }
}

/** Composition of this activity, with its animations following [AppMotion]. */
fun ComponentActivity.motionCompositionContext(): CompositionContext =
    window.decorView.createLifecycleAwareWindowRecomposer(AppMotion.durationScale, lifecycle)
