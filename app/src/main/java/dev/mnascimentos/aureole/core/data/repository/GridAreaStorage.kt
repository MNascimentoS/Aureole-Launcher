package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchResult
import dev.mnascimentos.aureole.core.launch.LaunchTarget

/** What the grid area of the home reads and writes of the layouts ([GridRepository]) and the saved handedness. */
interface GridStorage {
    /** Reads the saved layouts into memory, once; throws when they cannot be read. */
    suspend fun load()

    /** Reads the layout of the orientation [isLandscape], in the handedness [isLeftHanded], and where it came from. */
    fun readGridItems(isLandscape: Boolean, isLeftHanded: Boolean): GridReadResult

    /** Saves [items] as the layout of the orientation [isLandscape]. */
    fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean)

    /** Whether a landscape layout was ever saved. */
    fun hasSavedLandscapeLayout(): Boolean

    /** Whether any layout was ever saved, even an empty one. */
    fun hasSavedLayout(): Boolean

    /** Puts the default layouts back. */
    fun resetToDefault()

    /** The handedness saved in the settings. */
    fun isLeftHandedSaved(): Boolean
}

/** What the home asks of the apps ([AppRepository]) to open something. */
interface AppLaunchStorage {
    /** Opens [target], asked from [place]. */
    fun launch(target: LaunchTarget, place: LaunchPlace): LaunchResult

    /** Reads the app [packageName] again (a gone app leaves the home). */
    suspend fun syncPackage(packageName: String)
}

/** The settings the home toggles from its menus ([SystemSettings], [GroupSettings], [DrawerSettings]). */
interface HomeTogglePrefs {
    var isLeftHandedMode: Boolean
    var isContainerEnabled: Boolean
    var containerPosition: String
    var homeButtonOpensAllApps: Boolean
}
