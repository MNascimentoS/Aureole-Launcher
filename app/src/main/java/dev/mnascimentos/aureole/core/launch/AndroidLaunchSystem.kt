package dev.mnascimentos.aureole.core.launch

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.systemIntentFor
import timber.log.Timber

/** Starts what [AppLauncher] asks for with [context], which is the application one when it comes from Koin. */
class AndroidLaunchSystem(private val context: Context) : LaunchSystem {

    override fun start(target: LaunchTarget): Boolean = when (target) {
        is LaunchTarget.App -> startIntent(appIntent(target))
        is LaunchTarget.Shortcut -> startShortcut(target)
        LaunchTarget.Assistant -> startIntent(Intent(Intent.ACTION_VOICE_COMMAND))
        is LaunchTarget.SystemIntent -> startIntent(systemIntentFor(target.target))
    }

    /** Starts [intent] in a new task; false when there is none. */
    private fun startIntent(intent: Intent?): Boolean {
        intent ?: return false
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return true
    }

    override fun isInstalled(packageName: String): Boolean = try {
        context.packageManager.getPackageInfo(packageName, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    private fun appIntent(target: LaunchTarget.App): Intent? {
        val activityName = target.activityName
            ?: return context.packageManager.getLaunchIntentForPackage(target.packageName)
        return Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(target.packageName, activityName)
            flags = Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
    }

    /** Starts the shortcut; when the system refuses the shortcut itself, tries again by its id. */
    private fun startShortcut(target: LaunchTarget.Shortcut): Boolean {
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps ?: return false
        val info = target.info
        try {
            launcherApps.startShortcut(info, null, null)
        } catch (e: SecurityException) {
            Timber.tag(TAG).w(e, "Shortcut refused, trying again by its id")
            launcherApps.startShortcut(info.`package`, info.id, null, null, info.userHandle)
        }
        return true
    }

    private companion object {
        const val TAG = "AndroidLaunchSystem"
    }
}
