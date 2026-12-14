package dev.mnascimentos.aureole.core.lifecycle

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import dev.mnascimentos.aureole.core.designsystem.utils.AppMotion

/** Reads the animation scale of the system each time the activity shows: the user may have changed it meanwhile. */
class MotionLifecycleObserver(private val context: Context) : DefaultLifecycleObserver {

    override fun onCreate(owner: LifecycleOwner) = AppMotion.readSystemScale(context)

    override fun onStart(owner: LifecycleOwner) = AppMotion.readSystemScale(context)
}
