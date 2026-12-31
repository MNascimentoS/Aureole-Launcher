package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchResult
import dev.mnascimentos.aureole.core.launch.LaunchTarget

// The ports of the grid area and of the home menus over the real repositories and settings, which stay as they are.

/** [GridStorage] over the real [repository] and the handedness of [system]. */
class GridRepositoryStorage(
    private val repository: GridRepository,
    private val system: SystemSettings,
) : GridStorage {
    override fun readGridItems(isLandscape: Boolean, isLeftHanded: Boolean): GridReadResult =
        repository.readGridItems(isLandscape = isLandscape, isLeftHanded = isLeftHanded)

    override fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean) =
        repository.saveGridItems(items, isLandscape)

    override fun hasSavedLandscapeLayout(): Boolean = repository.hasSavedLandscapeLayout()

    override fun hasSavedLayout(): Boolean = repository.hasSavedLayout()

    override fun resetToDefault() = repository.resetToDefault()

    override fun isLeftHandedSaved(): Boolean = system.isLeftHandedMode
}

/** [AppLaunchStorage] over the real [repository]. */
class AppRepositoryLaunchStorage(private val repository: AppRepository) : AppLaunchStorage {
    override fun launch(target: LaunchTarget, place: LaunchPlace): LaunchResult = repository.launch(target, place)

    override suspend fun syncPackage(packageName: String) {
        repository.syncPackage(packageName)
    }
}

/** [HomeTogglePrefs] over the real [system], [group] and [drawer] settings. */
class HomeSettingsTogglePrefs(
    private val system: SystemSettings,
    private val group: GroupSettings,
    private val drawer: DrawerSettings,
) : HomeTogglePrefs {
    override var isLeftHandedMode: Boolean
        get() = system.isLeftHandedMode
        set(value) {
            system.isLeftHandedMode = value
        }

    override var isContainerEnabled: Boolean
        get() = group.isContainerEnabled
        set(value) {
            group.isContainerEnabled = value
        }

    override var containerPosition: String
        get() = group.containerPosition
        set(value) {
            group.containerPosition = value
        }

    override var homeButtonOpensAllApps: Boolean
        get() = drawer.homeButtonOpensAllApps
        set(value) {
            drawer.homeButtonOpensAllApps = value
        }
}
