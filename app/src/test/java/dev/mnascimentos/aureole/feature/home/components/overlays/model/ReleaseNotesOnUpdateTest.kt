package dev.mnascimentos.aureole.feature.home.components.overlays.model

import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion
import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseNotesOnUpdateTest {

    private val versions = listOf(
        "0.9.38",
        "0.9.30"
    ).map { ReleaseNoteVersion(versionName = it, sections = emptyList()) }

    private fun decide(
        installedName: String = "0.9.40.1100",
        lastSeenCode: Int = 1000,
        lastSeenNote: String? = "0.9.30",
        isOnboardingDone: Boolean = true
    ) = releaseNotesOnUpdate(
        ReleaseNotesCheck(
            installedVersionCode = 1100,
            installedVersionName = installedName,
            lastSeenVersionCode = lastSeenCode,
            lastSeenNoteName = lastSeenNote,
            isOnboardingDone = isOnboardingDone
        ),
        versions
    )

    @Test
    fun `an update with a new note opens the sheet`() {
        assertEquals(ReleaseNotesOnUpdate.SHOW, decide())
    }

    @Test
    fun `an update without a new note keeps the sheet closed`() {
        assertEquals(ReleaseNotesOnUpdate.RECORD_SILENTLY, decide(lastSeenNote = "0.9.38"))
    }

    @Test
    fun `a dev build has no note to open`() {
        assertEquals(ReleaseNotesOnUpdate.RECORD_SILENTLY, decide(installedName = "0.1.1100", lastSeenNote = null))
    }

    @Test
    fun `a note never seen before the preference existed opens once`() {
        assertEquals(ReleaseNotesOnUpdate.SHOW, decide(lastSeenNote = null))
    }

    @Test
    fun `the same build does nothing`() {
        assertEquals(ReleaseNotesOnUpdate.NOTHING, decide(lastSeenCode = 1100))
    }

    @Test
    fun `a fresh install records silently`() {
        assertEquals(ReleaseNotesOnUpdate.RECORD_SILENTLY, decide(lastSeenCode = 0, lastSeenNote = null))
    }

    @Test
    fun `new notes wait while the onboarding runs`() {
        assertEquals(ReleaseNotesOnUpdate.WAIT, decide(isOnboardingDone = false))
    }
}
