package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import kotlinx.coroutines.Job

/**
 * Writes of the home that never close the launcher when the database refuses them. The view model passes its own
 * ([HomeFeedback]); a test passes the same class over a test scope.
 */
interface HomeSaves {
    /**
     * Writes with [write] and, only once it worked, runs [onSaved]. A refused write runs [onFailed] (the screen goes
     * back to what is saved) and the home shows [message] with "Try again", which repeats the same write.
     */
    fun saveOrOfferRetry(
        place: String,
        message: TextResource = TextResource.fromResId(R.string.home_save_changes_failed),
        onFailed: suspend () -> Unit = {},
        onSaved: suspend () -> Unit = {},
        write: suspend () -> Unit,
    ): Job
}
