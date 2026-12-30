package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion

/** The release notes shipped with the app, newest first. Every text is a string in `values/` and `values-pt-rBR/`. */
object ReleaseNotesRepository {

    fun getReleaseNotes(): List<ReleaseNoteVersion> = listOf(
        ReleaseNoteVersion(versionName = "0.9.87", sections = releaseNotes0987),
        ReleaseNoteVersion(versionName = "0.9.38", sections = releaseNotes0938),
        ReleaseNoteVersion(versionName = "0.9.30", sections = releaseNotes0930),
        ReleaseNoteVersion(versionName = "0.9.24", sections = releaseNotes0924),
        ReleaseNoteVersion(versionName = "0.9.20", sections = releaseNotes0920),
        ReleaseNoteVersion(versionName = "0.9.18", sections = releaseNotes0918),
        ReleaseNoteVersion(versionName = "0.9.13", sections = releaseNotes0913)
    )
}
