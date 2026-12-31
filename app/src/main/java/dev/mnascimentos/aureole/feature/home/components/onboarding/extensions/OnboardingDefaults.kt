package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.VisualChoice
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.resolvedTasks

internal const val DEFAULT_PALETTE_NAME = "Frostbite"
internal const val DEFAULT_FONT_NAME = "Istok Web"

/** What the Visual sheet applies to a tab left untouched the first time (as the separate pickers did). */
internal val visualDefaults = VisualChoice(paletteName = DEFAULT_PALETTE_NAME, fontName = DEFAULT_FONT_NAME)

/**
 * The checklist just opened with the widget step still to do: time to read the widget providers, so the picker
 * opens on the list instead of a spinner.
 */
internal fun shouldPreloadWidgets(previous: OnboardingUiState, current: OnboardingUiState): Boolean {
    val isOpen = current.stage == OnboardingStage.CHECKLIST && current.isChecklistExpanded
    val wasOpen = previous.stage == OnboardingStage.CHECKLIST && previous.isChecklistExpanded
    return isOpen && !wasOpen && OnboardingTask.ADD_WIDGET !in current.resolvedTasks
}

/**
 * The container the checklist places: no background, no folder labels and the folders as a grid, with the
 * [position] and [isExpandCell] of the settings, as for any new container.
 */
internal fun onboardingContainerModel(id: String, position: String, isExpandCell: Boolean) = ContainerModel(
    id = id,
    title = ONBOARDING_CONTAINER_TITLE,
    position = position,
    isExpandCell = isExpandCell,
    isBackgroundEnabled = false,
    showFolderLabels = false,
    isGridFolderEnabled = true
)

private const val ONBOARDING_CONTAINER_TITLE = "Painel Lateral"
