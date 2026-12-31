package dev.mnascimentos.aureole.feature.home.components.containers.extensions

import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.feature.home.HomeViewModel

// What the grid and the onboarding ask of the groups area (`GroupsStateLogic`).

/** Reads the saved groups; one on the grid with nothing saved for it leaves the grid. */
fun HomeViewModel.loadContainers() = groups.state.loadContainers()

/** Makes sure the container [id] exists, with the initial values of the settings. */
internal suspend fun HomeViewModel.ensureContainer(id: String): ContainerModel = groups.state.ensureContainer(id)

/** Puts a container just created in the database into the state, so it renders (empty) at once. */
internal fun HomeViewModel.refreshContainerInState(model: ContainerModel) = groups.state.refreshContainerInState(model)
