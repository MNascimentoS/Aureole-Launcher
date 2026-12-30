package dev.mnascimentos.aureole.core.telemetry

import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryEvent
import timber.log.Timber

interface TelemetryLogger {
    fun logTlsPinningFailure(
        domain: String,
        reason: String,
        expectedPins: List<String>,
        details: Map<String, String> = emptyMap()
    )

    fun logSecurityEvent(
        eventName: String,
        params: Map<String, String> = emptyMap()
    )

    /**
     * A step of a home database recovery, as a non-fatal: only the versions and the type of the error, never its
     * message, so no app, group or folder name leaves the device.
     */
    fun logDatabaseRecovery(event: DatabaseRecoveryEvent, fromVersion: Int, toVersion: Int, error: Throwable?)

    /**
     * A failure the app handled (it did not close): a non-fatal with only [place] and [errorType], never the name of
     * an app, folder or group.
     */
    fun logHandledFailure(place: String, errorType: String)
}

/** The non-fatal recorded for a home database recovery. */
class DatabaseRecoveryException(message: String) : Exception(message)

/** The message of a database recovery report: event, versions and error type, nothing typed by the user. */
fun databaseRecoveryMessage(event: DatabaseRecoveryEvent, fromVersion: Int, toVersion: Int, error: Throwable?): String =
    "Database ${event.key} [from=$fromVersion, to=$toVersion, error=${error?.javaClass?.simpleName ?: "none"}]"

class DefaultTelemetryLogger : TelemetryLogger {

    override fun logTlsPinningFailure(
        domain: String,
        reason: String,
        expectedPins: List<String>,
        details: Map<String, String>
    ) {
        val message = "TLS Pinning Failure [domain=$domain, reason=$reason, pinsCount=${expectedPins.size}]"
        Timber.tag(TAG).e(message)

        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.log(message)
            crashlytics.setCustomKey("tls_failure_domain", domain)
            crashlytics.setCustomKey("tls_failure_reason", reason)
            details.forEach { (key, value) ->
                crashlytics.setCustomKey("tls_details_$key", value)
            }
            crashlytics.recordException(SecurityException(message))
        }.onFailure { e ->
            Timber.tag(TAG).w(e, "Failed to record TLS failure event to Crashlytics")
        }
    }

    override fun logSecurityEvent(
        eventName: String,
        params: Map<String, String>
    ) {
        val message = "Security Event: $eventName $params"
        Timber.tag(TAG).i(message)

        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.log(message)
            params.forEach { (key, value) ->
                crashlytics.setCustomKey(key, value)
            }
        }.onFailure { e ->
            Timber.tag(TAG).w(e, "Failed to record security event to Crashlytics")
        }
    }

    override fun logDatabaseRecovery(
        event: DatabaseRecoveryEvent,
        fromVersion: Int,
        toVersion: Int,
        error: Throwable?
    ) {
        val message = databaseRecoveryMessage(event, fromVersion, toVersion, error)
        Timber.tag(TAG).w(message)

        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.setCustomKey("db_event", event.key)
            crashlytics.setCustomKey("db_from_version", fromVersion)
            crashlytics.setCustomKey("db_to_version", toVersion)
            crashlytics.setCustomKey("db_error_type", error?.javaClass?.name.orEmpty())
            crashlytics.recordException(DatabaseRecoveryException(message))
        }.onFailure { e ->
            Timber.tag(TAG).w(e, "Failed to record database recovery event to Crashlytics")
        }
    }

    override fun logHandledFailure(place: String, errorType: String) {
        val message = "Handled failure [place=$place, error=$errorType]"
        Timber.tag(TAG).w(message)

        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.setCustomKey("handled_failure_place", place)
            crashlytics.setCustomKey("handled_failure_error", errorType)
            crashlytics.recordException(HandledFailureException(message))
        }.onFailure { e ->
            Timber.tag(TAG).w(e, "Failed to record handled failure to Crashlytics")
        }
    }

    private companion object {
        private const val TAG = "TelemetryLogger"
    }
}

/** The non-fatal of a handled failure; its message carries only the place and the kind of error. */
class HandledFailureException(message: String) : RuntimeException(message)
