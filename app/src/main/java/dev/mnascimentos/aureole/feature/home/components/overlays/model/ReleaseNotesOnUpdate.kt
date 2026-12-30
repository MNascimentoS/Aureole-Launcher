package dev.mnascimentos.aureole.feature.home.components.overlays.model

import dev.mnascimentos.aureole.composable.sheets.model.hasUnseenReleaseNotes
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion

/** What the home does with the release notes when it resumes. */
enum class ReleaseNotesOnUpdate {
    /** Same build as last time: nothing to do. */
    NOTHING,

    /** Fresh install, or an update without new notes: remember the build and keep the sheet closed. */
    RECORD_SILENTLY,

    /** An update with notes not read yet: open the sheet and remember the build and the note. */
    SHOW,

    /** New notes, but the onboarding is running: they wait, unseen, for the first resume after it. */
    WAIT
}

/** The installed build and what was last seen, as [releaseNotesOnUpdate] reads them. */
data class ReleaseNotesCheck(
    val installedVersionCode: Int,
    val installedVersionName: String,
    val lastSeenVersionCode: Int,
    val lastSeenNoteName: String?,
    val isOnboardingDone: Boolean
)

/** Decides whether the release notes open on their own: only after an update that brought a note not read yet. */
fun releaseNotesOnUpdate(check: ReleaseNotesCheck, versions: List<ReleaseNoteVersion>): ReleaseNotesOnUpdate =
    when {
        check.lastSeenVersionCode >= check.installedVersionCode -> ReleaseNotesOnUpdate.NOTHING
        check.lastSeenVersionCode == 0 -> ReleaseNotesOnUpdate.RECORD_SILENTLY
        !hasUnseenReleaseNotes(versions, check.lastSeenNoteName, check.installedVersionName) ->
            ReleaseNotesOnUpdate.RECORD_SILENTLY
        check.isOnboardingDone -> ReleaseNotesOnUpdate.SHOW
        else -> ReleaseNotesOnUpdate.WAIT
    }
