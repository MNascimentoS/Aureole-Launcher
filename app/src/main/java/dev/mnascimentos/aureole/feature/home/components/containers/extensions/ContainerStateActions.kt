package dev.mnascimentos.aureole.feature.home.components.containers.extensions

import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.model.DroppedContainers

// What the grid and the onboarding ask of the groups area (`GroupsStateLogic`, `ContainerDropLogic`).

/** Reads the saved groups; a group on the grid that was never saved is created with the initial values. */
fun HomeViewModel.loadContainers() = groups.state.loadContainers()

/** Makes sure the container [id] exists, with the initial values of the settings. */
internal suspend fun HomeViewModel.ensureContainer(id: String): ContainerModel = groups.state.ensureContainer(id)

/** Erases the containers among [items] and returns what puts them back. */
internal fun HomeViewModel.dropContainers(items: List<LauncherItemState>): DroppedContainers =
    groups.drops.dropContainers(items)

/** Puts a container just created in the database into the state, so it renders (empty) at once. */
internal fun HomeViewModel.refreshContainerInState(model: ContainerModel) = groups.state.refreshContainerInState(model)
