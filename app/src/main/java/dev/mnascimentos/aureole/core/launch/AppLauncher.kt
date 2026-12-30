package dev.mnascimentos.aureole.core.launch

import android.content.ActivityNotFoundException
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import timber.log.Timber

/**
 * The one place that opens an app, an app shortcut, the assistant or a system shortcut. A missing intent and the
 * errors the system throws never leave it: the answer says whether it opened, and a failure goes to the crash report
 * with only where it came from and the kind of error.
 */
class AppLauncher(
    private val system: LaunchSystem,
    private val telemetry: TelemetryLogger,
) {

    fun launch(target: LaunchTarget, place: LaunchPlace): LaunchResult {
        val error = try {
            if (system.start(target)) null else LaunchError.NoIntent
        } catch (e: ActivityNotFoundException) {
            Timber.tag(TAG).w(e, "Could not open from %s", place.key)
            LaunchError.NotFound
        } catch (e: SecurityException) {
            Timber.tag(TAG).w(e, "Not allowed to open from %s", place.key)
            LaunchError.Security
        } catch (e: IllegalStateException) {
            Timber.tag(TAG).w(e, "Could not open from %s now", place.key)
            LaunchError.IllegalState
        } ?: return LaunchResult.Opened

        telemetry.logHandledFailure(place = "launch_${place.key}", errorType = error.key)
        val packageName = target.packageName
        return if (packageName != null && !system.isInstalled(packageName)) {
            LaunchResult.Uninstalled
        } else {
            LaunchResult.Failed
        }
    }

    private companion object {
        const val TAG = "AppLauncher"
    }
}

/** What [AppLauncher] asks of the system; the real one is [AndroidLaunchSystem]. */
interface LaunchSystem {
    /** Starts [target], throwing as the system does; false when there is nothing to start. */
    fun start(target: LaunchTarget): Boolean

    /** Whether [packageName] is still installed. */
    fun isInstalled(packageName: String): Boolean
}
