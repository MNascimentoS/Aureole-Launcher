package dev.mnascimentos.aureole.feature.home.components.overlays

import dev.mnascimentos.aureole.composable.sheets.model.currentReleaseVersionName
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion
import dev.mnascimentos.aureole.core.data.repository.ReleaseNotesRepository
import dev.mnascimentos.aureole.core.data.repository.ReleaseNotesStorage
import dev.mnascimentos.aureole.feature.home.components.overlays.model.ReleaseNotesCheck
import dev.mnascimentos.aureole.feature.home.components.overlays.model.ReleaseNotesOnUpdate
import dev.mnascimentos.aureole.feature.home.components.overlays.model.releaseNotesOnUpdate
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateSystemState

/**
 * The system area of the home: the release notes that open on their own after an update and the in-app update
 * dialogs. It changes the areas of [holder] and keeps what was seen in [storage].
 */
class SystemAreaLogic(private val holder: HomeAreasHolder, private val storage: ReleaseNotesStorage) {

    /** The build running now, set by [checkReleaseNotes]; 0 before it. */
    var activeVersionCode: Int = 0
        private set

    /**
     * Opens the notes of the installed build [currentVersionCode] ([versionName]) when an update brought notes not
     * read yet; a first install or a build with nothing new only records it as seen.
     */
    fun checkReleaseNotes(
        currentVersionCode: Int,
        versionName: String,
        versions: List<ReleaseNoteVersion> = ReleaseNotesRepository.getReleaseNotes()
    ) {
        activeVersionCode = currentVersionCode
        holder.updateSystemState { it.copy(currentVersionName = versionName) }
        val check = ReleaseNotesCheck(
            installedVersionCode = currentVersionCode,
            installedVersionName = versionName,
            lastSeenVersionCode = storage.lastSeenVersionCode,
            lastSeenNoteName = storage.lastSeenReleaseNotesVersion,
            isOnboardingDone = holder.mainState.value.onboarding.stage == OnboardingStage.COMPLETED
        )
        when (releaseNotesOnUpdate(check, versions)) {
            ReleaseNotesOnUpdate.NOTHING, ReleaseNotesOnUpdate.WAIT -> Unit
            ReleaseNotesOnUpdate.RECORD_SILENTLY -> recordSeenRelease(currentVersionCode, versionName, versions)
            ReleaseNotesOnUpdate.SHOW -> {
                holder.updateSystemState { it.copy(showReleaseNotesBottomSheet = true) }
                recordSeenRelease(currentVersionCode, versionName, versions)
            }
        }
    }

    /** Closes the notes and records [versionCode] (when known) as seen. */
    fun dismissReleaseNotes(versionCode: Int = activeVersionCode) {
        if (versionCode > 0) {
            storage.lastSeenVersionCode = versionCode
        }
        holder.updateSystemState { it.copy(showReleaseNotesBottomSheet = false) }
    }

    /** Opens the release notes (from the settings). */
    fun openReleaseNotes() {
        holder.updateSystemState { it.copy(showReleaseNotesBottomSheet = true) }
    }

    /** Shows or hides the "update available" dialog, outside the onboarding rules. */
    fun setShowUpdateAvailableDialog(visible: Boolean) {
        holder.updateRaw { it.copy(system = it.system.copy(showUpdateAvailableDialog = visible)) }
    }

    /** Shows or hides the "update downloaded" dialog, outside the onboarding rules. */
    fun setShowUpdateDownloadedDialog(visible: Boolean) {
        holder.updateRaw { it.copy(system = it.system.copy(showUpdateDownloadedDialog = visible)) }
    }

    /** Remembers the build and its note, so the same notes never open on their own twice. */
    private fun recordSeenRelease(versionCode: Int, versionName: String, versions: List<ReleaseNoteVersion>) {
        storage.lastSeenVersionCode = versionCode
        currentReleaseVersionName(versions, versionName)?.let { storage.lastSeenReleaseNotesVersion = it }
    }
}
