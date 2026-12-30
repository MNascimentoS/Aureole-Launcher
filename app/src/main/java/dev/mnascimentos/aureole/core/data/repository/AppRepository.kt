package dev.mnascimentos.aureole.core.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import dev.mnascimentos.aureole.core.data.cache.IconCache
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.AppInfoDao
import dev.mnascimentos.aureole.core.data.db.AppInfoEntity
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.PresetCatalog
import dev.mnascimentos.aureole.core.data.model.planAppSync
import dev.mnascimentos.aureole.core.launch.AndroidLaunchSystem
import dev.mnascimentos.aureole.core.launch.AppLauncher
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchResult
import dev.mnascimentos.aureole.core.launch.LaunchTarget
import dev.mnascimentos.aureole.core.telemetry.DefaultTelemetryLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AppRepository(
    private val context: Context,
    private val dao: AppInfoDao = AppDatabase.getInstance(context).appInfoDao(),
    private val iconCache: IconCache = IconCache(context),
    private val appLauncher: AppLauncher = AppLauncher(AndroidLaunchSystem(context), DefaultTelemetryLogger()),
) {

    val appsFlow: Flow<List<AppInfo>> = dao.getAppsFlow().map { entities ->
        entities.map { entity ->
            val componentName = ComponentName(entity.packageName, entity.activityName)
            val icon = iconCache.getIcon(entity.packageName, componentName)
            AppInfo(
                label = entity.label,
                packageName = entity.packageName,
                componentName = componentName,
                icon = icon,
                glyphSource = iconCache,
            )
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val entities = dao.getAllApps()
        if (entities.isNotEmpty()) {
            return@withContext entities.map { entity ->
                val component = ComponentName(entity.packageName, entity.activityName)
                AppInfo(
                    label = entity.label,
                    packageName = entity.packageName,
                    componentName = component,
                    icon = iconCache.getIcon(entity.packageName, component),
                    glyphSource = iconCache,
                )
            }
        }
        syncApps()
        dao.getAllApps().map { entity ->
            val component = ComponentName(entity.packageName, entity.activityName)
            AppInfo(
                label = entity.label,
                packageName = entity.packageName,
                componentName = component,
                icon = iconCache.getIcon(entity.packageName, component),
                glyphSource = iconCache,
            )
        }
    }

    /**
     * Brings the stored apps in line with the installed ones, touching only what changed: an app installed, updated,
     * renamed or removed. Its icon and its themed glyph are stored again then; an app whose glyph is missing (the
     * first sync after the launcher is updated) gets it drawn. Coming back to the home with nothing changed writes
     * nothing, so the list is not emitted again and its icons are not drawn again.
     */
    suspend fun syncApps() = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val ownPackageName = context.packageName
        val resolveInfoList = packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != ownPackageName }
        val updateTimes = mutableMapOf<String, Long>()
        val installed = resolveInfoList.map { resolveInfo ->
            val packageName = resolveInfo.activityInfo.packageName
            AppInfoEntity(
                packageName = packageName,
                label = resolveInfo.loadLabel(packageManager).toString(),
                activityName = resolveInfo.activityInfo.name,
                lastUpdated = updateTimes.getOrPut(packageName) { packageUpdateTime(packageName) }
            )
        }
        val plan = planAppSync(dao.getAllApps(), installed)
        resolveInfoList.forEach { resolveInfo ->
            val packageName = resolveInfo.activityInfo.packageName
            when {
                packageName in plan.changedIcons ->
                    iconCache.cacheIcon(packageName, resolveInfo.loadIcon(packageManager))
                !iconCache.glyphs.has(packageName) ->
                    iconCache.glyphs.store(packageName, resolveInfo.loadIcon(packageManager))
            }
        }
        plan.removed.forEach(iconCache::removeIcon)
        if (plan.isChanged) writeApps(plan.entities)
    }

    private suspend fun writeApps(entities: List<AppInfoEntity>) {
        dao.insertApps(entities)
        if (entities.isNotEmpty()) {
            dao.deleteAppsNotIn(entities.map { it.packageName })
        } else {
            dao.clearAll()
        }
    }

    /** When [packageName] was installed or last updated; 0 when the system does not say. */
    private fun packageUpdateTime(packageName: String): Long = runCatching {
        context.packageManager.getPackageInfo(packageName, 0).lastUpdateTime
    }.getOrDefault(0L)

    suspend fun syncPackage(packageName: String) = withContext(Dispatchers.IO) {
        if (packageName == context.packageName) return@withContext

        val packageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            `package` = packageName
        }

        val resolveInfoList = packageManager.queryIntentActivities(intent, 0)
        val resolveInfo = resolveInfoList.firstOrNull()

        if (resolveInfo != null) {
            val label = resolveInfo.loadLabel(packageManager).toString()
            val activityName = resolveInfo.activityInfo.name
            val icon = resolveInfo.loadIcon(packageManager)

            iconCache.cacheIcon(packageName, icon)
            val entity = AppInfoEntity(
                packageName = packageName,
                label = label,
                activityName = activityName,
                // The package's own update time, so the next full sync sees this app as already up to date.
                lastUpdated = packageUpdateTime(packageName),
            )
            dao.insertApp(entity)
        } else {
            removePackage(packageName)
        }
    }

    /** The installed apps, system roles and category names the ready-made layouts are built from. */
    suspend fun readPresetCatalog(): PresetCatalog = withContext(Dispatchers.IO) { context.readPresetCatalog() }

    suspend fun removePackage(packageName: String) = withContext(Dispatchers.IO) {
        iconCache.removeIcon(packageName)
        dao.deleteApp(packageName)
    }

    /** Opens [packageName] on [activityName]; a failure is answered, never thrown. */
    fun launchApp(packageName: String, activityName: String): LaunchResult =
        launch(LaunchTarget.App(packageName, activityName), LaunchPlace.Home)

    /** Opens [target]; see [AppLauncher]. */
    fun launch(target: LaunchTarget, place: LaunchPlace): LaunchResult = appLauncher.launch(target, place)
}
