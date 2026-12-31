package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.abandonPendingTask
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.endingHomePeek
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.gridItemType
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.isJudgedOnSave
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.isTaskInProgress
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.meetsRequirement
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.peekingHome
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.returningToHome
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.savingContainerTask
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.showingHome
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.taskItemId
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.withoutFailedItem
import dev.mnascimentos.aureole.feature.home.grid.area.updateMain
import dev.mnascimentos.aureole.feature.home.grid.extensions.updateActiveGridItemsInState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** The item tasks of the checklist: started, judged when their screen closes, and the home peek after them. */
class OnboardingTaskLogic(
    private val deps: OnboardingAreaDeps,
    private val items: OnboardingItemLogic,
    private val checklist: OnboardingChecklistLogic,
) {
    private val holder = deps.holder

    /**
     * Starts an item task: puts its item on the home at the onboarding size (saved at once, with no grid edit
     * mode), collapses the checklist and remembers the task until its own screen closes. A home that already has
     * the item reuses it. Returns the item id to open the task's screen with, or null when the grid has no room for
     * it (the checklist stays open and nothing is added).
     */
    fun startGridTask(task: OnboardingTask): String? {
        val type = task.gridItemType ?: return null
        val existing = holder.mainState.value.gridItems.firstOrNull { it.safeType == type }?.id
        val itemId = existing ?: items.placeSilently(type)
        if (itemId == null) {
            checklist.expandChecklist()
            return null
        }
        holder.updateMain { state ->
            state.copy(
                onboarding = state.onboarding.copy(
                    pendingTask = task,
                    createdItemId = itemId.takeIf { existing == null },
                    isPendingTaskSaved = false,
                    isChecklistExpanded = false
                )
            )
        }
        return itemId
    }

    /**
     * The clock step, before its editor: shows how to hold [itemId] and let go, which is how a component's own
     * options open, as opposed to the longer hold of the Customize. The editor opening ends it (see the reducer).
     */
    fun startHoldDemo(itemId: String) {
        holder.updateMain { it.copy(onboarding = it.onboarding.copy(holdDemoItemId = itemId)) }
    }

    /**
     * Runs after every state update. A task's screen (or the grid edit mode) closing is the moment to judge the
     * pending task, whether the user saved or not.
     */
    fun confirmPendingTask(previous: HomeAreas) {
        val state = holder.areas
        val task = state.main.onboarding.pendingTask?.takeIf { it.isJudgedOnSave } ?: return
        if (!previous.isTaskInProgress || state.isTaskInProgress) return
        onOnboardingTaskScreenClosed(task)
    }

    /**
     * The single exit of a task's screen. Done when the home shows what the task asks for, else the task stays
     * pending and the item it created goes away (a clock or container stays: they come with default content). The
     * layout step goes straight back to the list; the other tasks show the home alone for a moment first.
     */
    fun onOnboardingTaskScreenClosed(task: OnboardingTask) {
        val meets = holder.areas.meetsRequirement(task)
        val hasPeek = task != OnboardingTask.ADJUST_LAYOUT
        if (meets) completeTask(task, hasPeek) else failPendingTask(task, hasPeek)
        if (hasPeek) scheduleEndOfHomePeek()
    }

    /**
     * The container editor saved (it saves on every close): the container task counts only with at least one item
     * in the group, and is judged when the editor closes. The layout is saved in the same action in case it was
     * being edited.
     */
    fun confirmContainerTaskOnSave(hasItems: Boolean) {
        if (holder.mainState.value.onboarding.pendingTask != OnboardingTask.FILL_CONTAINER) return
        holder.updateMain { it.copy(onboarding = it.onboarding.savingContainerTask(hasItems)) }
        if (holder.mainState.value.isGridEditMode) deps.gridLinks.persistGridEditMode()
    }

    /** The home went to the background (Settings, another app, a system dialog). */
    fun onHomeHidden() {
        holder.updateMain { it.copy(onboarding = it.onboarding.copy(isHomeInForeground = false)) }
    }

    /**
     * Back on the home: completes a Settings visit at once, and plays a celebration that waited for the home only
     * once the window transition back is over, so "All set" never shows over the closing Settings.
     */
    fun onReturnedToHome() {
        holder.updateMain { it.copy(onboarding = it.onboarding.returningToHome()) }
        deps.scope.launch {
            delay(deps.waits.homeReturnSettleMillis())
            holder.updateMain { it.copy(onboarding = it.onboarding.showingHome()) }
        }
    }

    private fun scheduleEndOfHomePeek() {
        deps.scope.launch {
            delay(deps.waits.homePeekMillis())
            holder.updateMain { it.copy(onboarding = it.onboarding.endingHomePeek()) }
        }
    }

    /**
     * Marks [task] done (it leaves the skipped ones) and clears a pending task. The list comes back at once, or
     * after the home peek when [hasPeek].
     */
    private fun completeTask(task: OnboardingTask, hasPeek: Boolean) {
        holder.updateMain { state ->
            val itemId = state.taskItemId(task)
            val onboarding = state.onboarding.copy(
                completedTasks = state.onboarding.completedTasks + task,
                skippedTasks = state.onboarding.skippedTasks - task,
                pendingTask = null,
                createdItemId = null,
                isPendingTaskSaved = false,
                isChecklistExpanded = true
            )
            state.copy(onboarding = if (hasPeek) onboarding.peekingHome(itemId) else onboarding)
        }
    }

    /**
     * Takes the created item back off the home, except a clock or container, which keep their default content. An
     * apps list the task created and left without favorites stays, with the same id and "Show all apps" on, so the
     * home still shows apps and a retry reuses it; the task stays pending either way.
     */
    private fun failPendingTask(task: OnboardingTask, hasPeek: Boolean) {
        val createdId = holder.mainState.value.onboarding.createdItemId
        val keepsItem = task == OnboardingTask.ADD_CLOCK || task == OnboardingTask.FILL_CONTAINER
        holder.updateMain { state ->
            val grid = if (keepsItem) state.gridItems else state.gridItems.withoutFailedItem(task, createdId)
            val abandoned = state.onboarding.abandonPendingTask()
            updateActiveGridItemsInState(state, grid).copy(
                onboarding = if (hasPeek) abandoned.peekingHome() else abandoned
            )
        }
        if (createdId != null && !keepsItem) {
            val state = holder.mainState.value
            deps.grid.saveGridItems(state.gridItems, state.isLandscape)
        }
    }
}
