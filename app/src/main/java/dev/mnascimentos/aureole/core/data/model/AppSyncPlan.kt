package dev.mnascimentos.aureole.core.data.model

import dev.mnascimentos.aureole.core.data.db.AppInfoEntity

/**
 * What a sync of the installed apps has to do.
 *
 * @property entities The apps to store, one per package (the last launcher activity of a package wins, as before).
 * @property changedIcons Packages whose icon must be loaded and saved again: new, or updated since the last sync.
 * @property removed Packages no longer installed, whose cached icon can go.
 * @property isChanged Whether the stored list differs from the installed one; when it does not, nothing is written,
 * so the apps list is not emitted again and the icons already drawn stay as they are.
 */
data class AppSyncPlan(
    val entities: List<AppInfoEntity>,
    val changedIcons: Set<String>,
    val removed: Set<String>,
    val isChanged: Boolean
)

/**
 * Compares the [stored] apps with the [installed] ones, whose `lastUpdated` is the package's own update time: an app
 * keeps its icon and row until it is installed, updated, renamed or removed.
 */
fun planAppSync(stored: List<AppInfoEntity>, installed: List<AppInfoEntity>): AppSyncPlan {
    val installedByPackage = installed.associateBy { it.packageName }
    val storedByPackage = stored.associateBy { it.packageName }
    val changedIcons = installedByPackage.values
        .filter { storedByPackage[it.packageName]?.lastUpdated != it.lastUpdated }
        .map { it.packageName }
        .toSet()
    return AppSyncPlan(
        entities = installedByPackage.values.toList(),
        changedIcons = changedIcons,
        removed = storedByPackage.keys - installedByPackage.keys,
        isChanged = storedByPackage != installedByPackage
    )
}
