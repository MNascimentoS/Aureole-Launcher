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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AppRepository(
    private val context: Context,
    private val dao: AppInfoDao = AppDatabase.getInstance(context).appInfoDao(),
    private val iconCache: IconCache = IconCache(context)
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
            )
        }
    }

    /** Icons of every app were loaded from the system once in this process (see [syncApps]). */
    @Volatile
    private var hasLoadedIcons = false

    /**
     * Brings the stored apps in line with the installed ones. The first sync of the process loads every icon from the
     * system, so the icons in memory carry what the disk copy lacks (the monochrome layer of themed icons), and
     * writes the list so it is emitted with them. After that only what changed is touched: an app installed,
     * updated, renamed or removed. Coming back to the home with nothing changed writes nothing, so the list is not
     * emitted again and its icons are not drawn again; before, every return reloaded, saved and re-emitted them all.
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
        val loadsEveryIcon = !hasLoadedIcons
        resolveInfoList.forEach { resolveInfo ->
            val packageName = resolveInfo.activityInfo.packageName
            when {
                packageName in plan.changedIcons -> iconCache.cacheIcon(
                    packageName,
                    resolveInfo.loadIcon(packageManager)
                )
                loadsEveryIcon -> iconCache.keepInMemory(packageName, resolveInfo.loadIcon(packageManager))
            }
        }
        hasLoadedIcons = true
        plan.removed.forEach(iconCache::removeIcon)
        if (plan.isChanged || loadsEveryIcon) writeApps(plan.entities)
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

    /** The installed apps, system roles and category names the ready-made layouts are built from (RF-F2, F3). */
    suspend fun readPresetCatalog(): PresetCatalog = withContext(Dispatchers.IO) { context.readPresetCatalog() }

    suspend fun removePackage(packageName: String) = withContext(Dispatchers.IO) {
        iconCache.removeIcon(packageName)
        dao.deleteApp(packageName)
    }

    fun launchApp(packageName: String, activityName: String) {
        val componentName = ComponentName(packageName, activityName)
        launchApp(componentName)
    }

    fun launchApp(componentName: ComponentName) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = componentName
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        context.startActivity(intent)
    }
}
