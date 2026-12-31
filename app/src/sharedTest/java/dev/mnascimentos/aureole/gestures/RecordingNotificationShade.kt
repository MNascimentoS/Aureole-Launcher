package dev.mnascimentos.aureole.gestures

import android.content.Context
import dev.mnascimentos.aureole.util.NotificationShade
import java.util.concurrent.atomic.AtomicInteger

/** Counts the times the home asks for the notification shade, without opening the one of the system. */
class RecordingNotificationShade : NotificationShade {

    private val count = AtomicInteger()

    val calls: Int
        get() = count.get()

    override fun expand(context: Context) {
        count.incrementAndGet()
    }
}
