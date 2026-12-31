package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.repository.AppLaunchStorage
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchResult
import dev.mnascimentos.aureole.feature.home.model.launchNoticeFor
import dev.mnascimentos.aureole.feature.home.model.packageToSyncAfter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Opens what the home asks for through [apps]; what does not open is said in the snackbar of [feedback]. */
class HomeLaunchLogic(
    private val apps: AppLaunchStorage,
    private val feedback: HomeFeedback,
    private val scope: CoroutineScope,
) {
    /**
     * Opens what [request] asks for. When it does not open, a gone app is synced at once (its icon leaves the home)
     * and the home shows the notice of [launchNoticeFor]; the launcher never closes over it.
     */
    fun launch(request: LaunchRequest): LaunchResult {
        val result = apps.launch(request.target, request.place)
        packageToSyncAfter(request, result)?.let { packageName ->
            scope.launch { apps.syncPackage(packageName) }
        }
        launchNoticeFor(request, result)?.let(feedback::showNotice)
        return result
    }
}
