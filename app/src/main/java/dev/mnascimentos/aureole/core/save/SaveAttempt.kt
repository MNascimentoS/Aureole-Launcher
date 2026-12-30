package dev.mnascimentos.aureole.core.save

/**
 * One write to the database that may be refused. [place] names it in the crash report (never the name of an app,
 * folder or group); [onSaved] runs only after [write] worked (the screen follows what is saved) and [onFailed] puts
 * the screen back to what is saved.
 */
class SaveAttempt(
    val place: String,
    val write: suspend () -> Unit,
    val onSaved: suspend () -> Unit = {},
    val onFailed: suspend () -> Unit = {},
)
