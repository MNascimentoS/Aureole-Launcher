package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.feature.home.model.HomeAreas

/**
 * The onboarding of the home: the welcome and its presets, the home app step, the gesture coach and the checklist
 * with its tasks, all working with [deps]. [afterUpdate] is what runs after every change of the home.
 */
class OnboardingArea(deps: OnboardingAreaDeps) {
    /** The layouts the tour starts with, completes with and adds its items to. */
    val layout = OnboardingLayoutLogic(deps)

    /** The saved progress, the home app status, the signals of the other areas and the back press. */
    val progress = OnboardingProgressLogic(deps, layout)

    /** The welcome, the home app step and the gesture coach. */
    val flow = OnboardingFlowLogic(deps, progress)

    /** The checklist and its Visual sheet. */
    val checklist = OnboardingChecklistLogic(deps, layout, progress)

    /** The layout step, the items the checklist places and the skipped tasks. */
    val items = OnboardingItemLogic(deps, checklist)

    /** The item tasks: started, judged when their screen closes, and the home peek after them. */
    val tasks = OnboardingTaskLogic(deps, items, checklist)

    /** The ready-made layouts of the welcome, with their undo. */
    val presets = OnboardingPresetLogic(deps)

    private val effects = OnboardingEffects(deps, tasks, layout)

    /** Runs after every change of the home, with the areas before it. */
    fun afterUpdate(previous: HomeAreas) = effects.afterUpdate(previous)
}
