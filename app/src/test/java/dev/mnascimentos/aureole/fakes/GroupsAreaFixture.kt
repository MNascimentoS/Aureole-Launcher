package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.feature.home.components.containers.area.GroupsArea
import dev.mnascimentos.aureole.feature.home.components.containers.area.GroupsAreaDeps
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeFeedback
import kotlinx.coroutines.CoroutineScope

/**
 * The groups area over fakes, for a plain JVM test: the writes run in [scope] through the real [HomeFeedback] (so a
 * refused write shows its "Try again" in the snackbar), and the undos are recorded in [undo].
 */
class GroupsAreaFixture(scope: CoroutineScope) {
    val holder = HomeAreasHolder()
    val folders = FakeFolderStorage()
    val containers = FakeContainerStorage(folders)
    val favorites = FakeFavoritesStorage()
    val prefs = FakeGroupPrefs()
    val links = FakeGroupsAreaLinks()
    val undo = RecordingUndoOffers()
    val controller = UndoController()
    val telemetry = FakeTelemetry()
    val feedback = HomeFeedback(holder, controller, telemetry, scope)
    val home = FakeHomeState(FakeGridStorage(), containers, favorites, feedback)

    val area = GroupsArea(
        GroupsAreaDeps(
            holder = holder,
            home = home,
            containers = containers,
            folders = folders,
            favorites = favorites,
            prefs = prefs,
            links = links,
            undo = undo,
            saves = feedback,
            scope = scope
        )
    )

    /** The groups area as it is now. */
    val groups get() = holder.groupsState.value

    /** The snackbar offer of the main area. */
    val snackbar get() = holder.mainState.value.undoSnackbar
}
