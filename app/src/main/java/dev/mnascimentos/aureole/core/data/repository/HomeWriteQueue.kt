package dev.mnascimentos.aureole.core.data.repository

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.completeWith
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * The single line of the database writes of the home: one at a time, in the order they were asked for. It lives as
 * long as the app, so a write asked for right before the screen goes away still happens.
 */
class HomeWriteQueue(scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) {
    private val turns = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    init {
        scope.launch { for (turn in turns) turn() }
    }

    /** Puts [work] at the end of the line. A failure goes to whoever awaits the result, never to the line. */
    fun enqueue(work: suspend () -> Unit): Deferred<Unit> {
        val result = CompletableDeferred<Unit>()
        turns.trySend {
            result.completeWith(runCatching { work() }.onFailure { Timber.tag(TAG).w(it, "A home write failed") })
        }
        return result
    }

    private companion object {
        const val TAG = "HomeWriteQueue"
    }
}
