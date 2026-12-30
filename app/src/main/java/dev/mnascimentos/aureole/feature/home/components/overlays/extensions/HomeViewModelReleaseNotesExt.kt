package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import dev.mnascimentos.aureole.composable.sheets.model.currentReleaseVersionName
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion
import dev.mnascimentos.aureole.core.data.repository.ReleaseNotesRepository
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.overlays.model.ReleaseNotesCheck
import dev.mnascimentos.aureole.feature.home.components.overlays.model.ReleaseNotesOnUpdate
import dev.mnascimentos.aureole.feature.home.components.overlays.model.releaseNotesOnUpdate
import dev.mnascimentos.aureole.feature.home.extensions.updateSystemState

fun HomeViewModel.checkReleaseNotes(
    currentVersionCode: Int,
    versionName: String,
    versions: List<ReleaseNoteVersion> = ReleaseNotesRepository.getReleaseNotes()
) {
    activeVersionCode = currentVersionCode
    updateSystemState { it.copy(currentVersionName = versionName) }
    val check = ReleaseNotesCheck(
        installedVersionCode = currentVersionCode,
        installedVersionName = versionName,
        lastSeenVersionCode = systemSettings.lastSeenVersionCode,
        lastSeenNoteName = systemSettings.lastSeenReleaseNotesVersion,
        isOnboardingDone = uiState.value.onboarding.stage == OnboardingStage.COMPLETED
    )
    when (releaseNotesOnUpdate(check, versions)) {
        ReleaseNotesOnUpdate.NOTHING, ReleaseNotesOnUpdate.WAIT -> Unit
        ReleaseNotesOnUpdate.RECORD_SILENTLY -> recordSeenRelease(currentVersionCode, versionName, versions)
        ReleaseNotesOnUpdate.SHOW -> {
            updateSystemState { it.copy(showReleaseNotesBottomSheet = true) }
            recordSeenRelease(currentVersionCode, versionName, versions)
        }
    }
}

/** Remembers the build and its note, so the same notes never open on their own twice. */
private fun HomeViewModel.recordSeenRelease(versionCode: Int, versionName: String, versions: List<ReleaseNoteVersion>) {
    systemSettings.lastSeenVersionCode = versionCode
    currentReleaseVersionName(versions, versionName)?.let { systemSettings.lastSeenReleaseNotesVersion = it }
}

fun HomeViewModel.dismissReleaseNotes(versionCode: Int = activeVersionCode) {
    if (versionCode > 0) {
        systemSettings.lastSeenVersionCode = versionCode
    }
    updateSystemState { it.copy(showReleaseNotesBottomSheet = false) }
}

fun HomeViewModel.openReleaseNotes() {
    updateSystemState { it.copy(showReleaseNotesBottomSheet = true) }
}
