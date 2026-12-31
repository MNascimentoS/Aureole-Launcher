package dev.mnascimentos.aureole.gestures

import dev.mnascimentos.aureole.core.data.db.AppInfoDao
import dev.mnascimentos.aureole.core.data.db.AppInfoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * The installed apps of a gesture test: always [apps], sorted like the real table. Writes are dropped, so the sync
 * the home runs when it opens never brings the apps of the device or of Robolectric in.
 */
class FixedAppInfoDao(apps: List<AppInfoEntity>) : AppInfoDao {

    private val sorted = apps.sortedBy { it.label.lowercase() }

    override fun getAppsFlow(): Flow<List<AppInfoEntity>> = flowOf(sorted)

    override suspend fun getAllApps(): List<AppInfoEntity> = sorted

    override suspend fun insertApps(apps: List<AppInfoEntity>) = Unit

    override suspend fun insertApp(app: AppInfoEntity) = Unit

    override suspend fun deleteApp(packageName: String): Int = 0

    override suspend fun deleteAppsNotIn(packageNames: List<String>): Int = 0

    override suspend fun clearAll(): Int = 0
}
