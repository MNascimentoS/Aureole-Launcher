package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The task actions of the home, passed on to the onboarding area (`OnboardingTaskLogic`, `OnboardingItemLogic`).

/**
 * Starts an item task: puts its item on the home at the onboarding size and remembers the task until its own
 * screen closes. Returns the item id to open the task's screen with, or null when the grid has no room for it.
 */
fun HomeViewModel.startGridTask(task: OnboardingTask): String? = onboarding.tasks.startGridTask(task)

/** The clock step, before its editor: shows how to hold [itemId] and let go. */
fun HomeViewModel.startHoldDemo(itemId: String) = onboarding.tasks.startHoldDemo(itemId)

/** The single exit of a task's screen: done when the home shows what the task asks for, else it stays pending. */
fun HomeViewModel.onOnboardingTaskScreenClosed(task: OnboardingTask) =
    onboarding.tasks.onOnboardingTaskScreenClosed(task)

/** The container editor saved: the container task counts only with at least one item in the group. */
fun HomeViewModel.confirmContainerTaskOnSave(hasItems: Boolean) = onboarding.tasks.confirmContainerTaskOnSave(hasItems)

/** The home went to the background (Settings, another app, a system dialog). */
fun HomeViewModel.onHomeHidden() = onboarding.tasks.onHomeHidden()

/** Back on the home: completes a Settings visit at once and plays a celebration that waited for the home. */
fun HomeViewModel.onReturnedToHome() = onboarding.tasks.onReturnedToHome()

/** The layout step: opens the grid edit mode, which completes the task when saved. */
fun HomeViewModel.startLayoutTask() = onboarding.items.startLayoutTask()

/** "Skip" on the current row: the task stops blocking the list without being done. */
fun HomeViewModel.skipTask(task: OnboardingTask) = onboarding.items.skipTask(task)
