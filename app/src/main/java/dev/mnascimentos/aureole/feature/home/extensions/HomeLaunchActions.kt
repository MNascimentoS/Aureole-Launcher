package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchResult
import dev.mnascimentos.aureole.feature.home.HomeViewModel

/**
 * Opens what [request] asks for. When it does not open, a gone app is synced at once (its icon leaves the home) and
 * the home shows a notice; the launcher never closes over it. Passed on to `HomeLaunchLogic`.
 */
fun HomeViewModel.launch(request: LaunchRequest): LaunchResult = launcher.launch(request)
