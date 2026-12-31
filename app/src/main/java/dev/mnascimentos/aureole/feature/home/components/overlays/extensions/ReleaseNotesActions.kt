package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion
import dev.mnascimentos.aureole.core.data.repository.ReleaseNotesRepository
import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The release notes of the home, passed on to the system area (`SystemAreaLogic`).

/** Opens the notes of the installed build when an update brought notes not read yet. */
fun HomeViewModel.checkReleaseNotes(
    currentVersionCode: Int,
    versionName: String,
    versions: List<ReleaseNoteVersion> = ReleaseNotesRepository.getReleaseNotes()
) = system.checkReleaseNotes(currentVersionCode, versionName, versions)

/** Closes the notes and records [versionCode] (when known) as seen. */
fun HomeViewModel.dismissReleaseNotes(versionCode: Int = system.activeVersionCode) =
    system.dismissReleaseNotes(versionCode)

/** Opens the release notes (from the settings). */
fun HomeViewModel.openReleaseNotes() = system.openReleaseNotes()
