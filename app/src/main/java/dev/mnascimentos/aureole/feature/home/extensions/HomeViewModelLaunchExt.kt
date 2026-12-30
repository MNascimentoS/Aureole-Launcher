package dev.mnascimentos.aureole.feature.home.extensions

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchResult
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.model.launchNoticeFor
import dev.mnascimentos.aureole.feature.home.model.packageToSyncAfter
import kotlinx.coroutines.launch

/**
 * Opens what [request] asks for. When it does not open, a gone app is synced at once (its icon leaves the home) and
 * the home shows the notice of [launchNoticeFor]; the launcher never closes over it.
 */
fun HomeViewModel.launch(request: LaunchRequest): LaunchResult {
    val result = appRepository.launch(request.target, request.place)
    packageToSyncAfter(request, result)?.let { packageName ->
        viewModelScope.launch { appRepository.syncPackage(packageName) }
    }
    launchNoticeFor(request, result)?.let(::showNotice)
    return result
}
