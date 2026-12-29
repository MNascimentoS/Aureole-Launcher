package dev.mnascimentos.aureole.core.data.repository

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.VisibleForTesting
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.image.BlurredWallpaperCache
import timber.log.Timber
import java.io.File

/**
 * The entry to the settings of each area, each in its own file, plus the onboarding progress kept in the old file,
 * the default launcher check and the factory reset that wipes every file.
 */
class SettingsRepository(
    private val context: Context,
    private val database: () -> AppDatabase = { AppDatabase.getInstance(context) }
) {

    /**
     * Ends the app process after a factory reset. Unit tests replace it so the reset
     * does not terminate the test JVM.
     */
    @VisibleForTesting
    internal var terminateProcess: () -> Unit = { Runtime.getRuntime().exit(0) }

    /** The device wallpaper; unit tests replace it so no real WallpaperManager call happens. */
    @VisibleForTesting
    internal var systemWallpaper: SystemWallpaper = PlatformSystemWallpaper(context)

    val onboarding: OnboardingPreferences by lazy { OnboardingPreferences { prefs } }

    /** The clock look of the settings, in its own file. */
    val clock: ClockSettings by lazy { ClockSettings(context) }

    /** The app groups, folders and favorites settings, in their own file. */
    val groups: GroupSettings by lazy { GroupSettings(context) }

    /** The widget settings, in their own file. */
    val widgets: WidgetSettings by lazy { WidgetSettings(context) }

    /** The look of the app, in its own file. */
    val appearance: AppearanceSettings by lazy { AppearanceSettings(context) }

    /** The home background, in its own file. */
    val wallpaper: WallpaperSettings by lazy { WallpaperSettings(context, appearance) { systemWallpaper } }

    /** The all apps drawer settings, in their own file. */
    val drawer: DrawerSettings by lazy { DrawerSettings(context) }

    /** Left-handed mode, in-app update and the last version seen, in their own file. */
    val system: SystemSettings by lazy { SystemSettings(context) }

    /** The hidden game score and sound, in their own file. */
    val secretGame: SecretGameSettings by lazy { SecretGameSettings(context) }

    fun checkDefaultLauncher(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            roleManager?.isRoleHeld(RoleManager.ROLE_HOME) ?: false
        } else {
            val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
            val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolveInfo?.activityInfo?.packageName == context.packageName
        }
    }

    fun performFactoryReset() {
        runCatching { wipeLocalData() }
            .onFailure { Timber.tag(TAG).w(it, "Error performing factory reset") }

        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            )
        }
        if (intent != null) {
            context.startActivity(intent)
        }
        terminateProcess()
    }

    private fun wipeLocalData() {
        runCatching { database().clearAllTables() }
            .onFailure { Timber.tag(TAG).w(it, "Error clearing Room database") }
        context.deleteDatabase("aureole_app_database.db")
        context.deleteDatabase("aureole_folders.db")

        val prefsFiles = listOf(
            "aureole_grid_prefs",
            ClockConfigRepository.PREFS_NAME,
            SettingsAreaMigration.LEGACY_PREFS_NAME,
            "aureole_widget_prefs",
            "${context.packageName}_preferences"
        ) + SettingsAreaMigration.areaPrefsNames
        prefsFiles.forEach { prefName ->
            context.getSharedPreferences(prefName, Context.MODE_PRIVATE).edit(commit = true) { clear() }
        }

        context.cacheDir.deleteRecursively()
        File(context.filesDir, WallpaperSettings.CUSTOM_WALLPAPER_FILE).delete()
        BlurredWallpaperCache.clear(context)
    }

    /** The old settings file; after the migration it keeps only the onboarding progress. */
    internal val prefs
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val TAG = "SettingsRepository"
        private const val PREFS_NAME = SettingsAreaMigration.LEGACY_PREFS_NAME
    }
}
