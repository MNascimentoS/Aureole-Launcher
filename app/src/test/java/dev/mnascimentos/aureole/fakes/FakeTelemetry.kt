package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryEvent
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger

/** Keeps the handled failures reported (place and error type); the other reports are dropped. */
class FakeTelemetry : TelemetryLogger {
    val failures = mutableListOf<Pair<String, String>>()

    override fun logTlsPinningFailure(
        domain: String,
        reason: String,
        expectedPins: List<String>,
        details: Map<String, String>
    ) = Unit

    override fun logSecurityEvent(eventName: String, params: Map<String, String>) = Unit

    override fun logDatabaseRecovery(
        event: DatabaseRecoveryEvent,
        fromVersion: Int,
        toVersion: Int,
        error: Throwable?
    ) = Unit

    override fun logHandledFailure(place: String, errorType: String) {
        failures += place to errorType
    }
}
