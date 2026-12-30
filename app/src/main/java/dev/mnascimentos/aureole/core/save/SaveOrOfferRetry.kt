package dev.mnascimentos.aureole.core.save

import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Runs [attempt] in this scope. A refused write never leaves it: it becomes a non-fatal with only the place and the
 * kind of error, the screen goes back to what is saved and [offerRetry] gets a "Try again" that repeats the same
 * write, as many times as the person asks. The retry runs in this same scope, never in the finished attempt's own
 * coroutine (a child of a finished job would be cancelled before it started).
 */
fun CoroutineScope.saveOrOfferRetry(
    attempt: SaveAttempt,
    telemetry: TelemetryLogger,
    offerRetry: (retry: () -> Unit) -> Unit,
): Job {
    val scope = this
    return scope.launch { runAttempt(scope, attempt, telemetry, offerRetry) }
}

private suspend fun runAttempt(
    scope: CoroutineScope,
    attempt: SaveAttempt,
    telemetry: TelemetryLogger,
    offerRetry: (retry: () -> Unit) -> Unit,
) {
    val error = runCatching { attempt.write() }.exceptionOrNull()
    if (error == null) {
        // Saved: a failure while following it on screen is reported, but there is nothing to try again.
        runCatching { attempt.onSaved() }.onFailure { reportReloadFailure(attempt, telemetry, it) }
        return
    }
    if (error is CancellationException) throw error
    Timber.tag(TAG).w(error, "Could not save %s", attempt.place)
    telemetry.logHandledFailure(place = "save_${attempt.place}", errorType = error.javaClass.simpleName)
    runCatching { attempt.onFailed() }.onFailure { reportReloadFailure(attempt, telemetry, it) }
    offerRetry { scope.saveOrOfferRetry(attempt, telemetry, offerRetry) }
}

private fun reportReloadFailure(attempt: SaveAttempt, telemetry: TelemetryLogger, error: Throwable) {
    if (error is CancellationException) throw error
    Timber.tag(TAG).w(error, "Could not reload after saving %s", attempt.place)
    telemetry.logHandledFailure(place = "reload_${attempt.place}", errorType = error.javaClass.simpleName)
}

private const val TAG = "SaveOrOfferRetry"
