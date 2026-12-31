package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.completingLayoutOnOwnSave
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.hasItemTaskDone
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.onboardingContainerModel
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.placeOnboardingItem
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.skipping
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingPlacementRequest
import dev.mnascimentos.aureole.feature.home.grid.area.updateMain
import dev.mnascimentos.aureole.feature.home.grid.extensions.updateActiveGridItemsInState
import java.util.UUID

/** The layout step, the items the checklist places on the home at the onboarding size and the skipped tasks. */
class OnboardingItemLogic(private val deps: OnboardingAreaDeps, private val checklist: OnboardingChecklistLogic) {
    private val holder = deps.holder

    /**
     * The layout step: opens the grid edit mode, which completes the task when saved. Before any item task is done
     * there is nothing to adjust, so only the hint shows and nothing changes.
     */
    fun startLayoutTask() {
        if (!holder.mainState.value.onboarding.hasItemTaskDone) {
            holder.updateMain {
                it.copy(gridErrorMessage = TextResource.fromResId(R.string.home_onboarding_layout_needs_item))
            }
            checklist.expandChecklist()
            return
        }
        if (!holder.mainState.value.isGridEditMode) deps.gridLinks.enterGridEditMode()
        holder.updateMain { it.copy(onboarding = it.onboarding.copy(pendingTask = OnboardingTask.ADJUST_LAYOUT)) }
    }

    /** The user saved the grid edit mode on their own, outside any task: the layout step counts as done. */
    fun completeLayoutOnOwnSave() {
        holder.updateMain { it.copy(onboarding = it.onboarding.completingLayoutOnOwnSave()) }
    }

    /** "Skip" on the current row: the task stops blocking the list without being done. */
    fun skipTask(task: OnboardingTask) {
        holder.updateMain { state ->
            if (state.onboarding.stage != OnboardingStage.CHECKLIST) {
                state
            } else {
                state.copy(onboarding = state.onboarding.skipping(task, hasHomeItems = state.gridItems.isNotEmpty()))
            }
        }
    }

    /** Adds the item of [type] at its onboarding size to the active layout, saved; its id, or null with no room. */
    fun placeSilently(type: LauncherItemType): String? {
        val state = holder.mainState.value
        val item = placeOnboardingItem(
            OnboardingPlacementRequest(
                id = UUID.randomUUID().toString(),
                type = type,
                items = state.gridItems,
                limits = state.gridLimits,
                isLandscape = state.isLandscape,
                isLeftHanded = deps.grid.isLeftHandedSaved()
            )
        ) ?: return null
        holder.updateMain { updateActiveGridItemsInState(it, it.gridItems + item) }
        deps.grid.saveGridItems(holder.mainState.value.gridItems, holder.mainState.value.isLandscape)
        when (type) {
            LauncherItemType.CLOCK -> deps.gridLinks.giveNewClockItsConfig(item.id)
            LauncherItemType.SHORTCUTS_CONTAINER -> saveOnboardingContainer(item.id)
            else -> Unit
        }
        return item.id
    }

    /**
     * Saves the config of the container [id] the checklist just placed: no background, no folder labels and the
     * folders as a grid. The layout's own container and the one from Customize keep their initial values. Position
     * and expand cell come from the settings, as for any new container.
     */
    private fun saveOnboardingContainer(id: String) {
        deps.feedback.saveOrOfferRetry(
            place = "onboarding_group",
            onFailed = { deps.links.loadContainers() },
            onSaved = { deps.links.loadContainers() }
        ) {
            deps.containers.saveContainer(
                onboardingContainerModel(
                    id = id,
                    position = deps.groupPrefs.containerPosition,
                    isExpandCell = deps.groupPrefs.isContainerExpandCell
                )
            )
        }
    }
}
