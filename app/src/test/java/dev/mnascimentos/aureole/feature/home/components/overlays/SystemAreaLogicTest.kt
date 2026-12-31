package dev.mnascimentos.aureole.feature.home.components.overlays

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion
import dev.mnascimentos.aureole.fakes.FakeReleaseNotesStorage
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The system area on the plain JVM: when the release notes open on their own and what is recorded as seen, the
 * update dialogs, and the sheets that open over a group.
 */
class SystemAreaLogicTest {

    private val holder = HomeAreasHolder()
    private val storage = FakeReleaseNotesStorage()
    private val area = SystemAreaLogic(holder, storage)
    private val versions = listOf(ReleaseNoteVersion("1.1.0", emptyList()), ReleaseNoteVersion("1.0.0", emptyList()))

    private val system get() = holder.systemState.value

    @Test
    fun `a first install records the build without opening the notes`() {
        area.checkReleaseNotes(NEW_CODE, "1.1.0", versions)

        assertFalse(system.showReleaseNotesBottomSheet)
        assertEquals("1.1.0", system.currentVersionName)
        assertEquals(NEW_CODE, storage.lastSeenVersionCode)
        assertEquals("1.1.0", storage.lastSeenReleaseNotesVersion)
    }

    @Test
    fun `an update with a note not read opens the notes and records them`() {
        storage.lastSeenVersionCode = OLD_CODE
        storage.lastSeenReleaseNotesVersion = "1.0.0"

        area.checkReleaseNotes(NEW_CODE, "1.1.0", versions)

        assertTrue(system.showReleaseNotesBottomSheet)
        assertEquals(NEW_CODE, storage.lastSeenVersionCode)
        assertEquals("1.1.0", storage.lastSeenReleaseNotesVersion)
    }

    @Test
    fun `during the onboarding the notes wait unseen`() {
        storage.lastSeenVersionCode = OLD_CODE
        storage.lastSeenReleaseNotesVersion = "1.0.0"
        holder.updateRaw {
            it.copy(main = it.main.copy(onboarding = OnboardingUiState(stage = OnboardingStage.WELCOME)))
        }

        area.checkReleaseNotes(NEW_CODE, "1.1.0", versions)

        assertFalse(system.showReleaseNotesBottomSheet)
        assertEquals(OLD_CODE, storage.lastSeenVersionCode)
    }

    @Test
    fun `the same build does nothing`() {
        storage.lastSeenVersionCode = NEW_CODE

        area.checkReleaseNotes(NEW_CODE, "1.1.0", versions)

        assertFalse(system.showReleaseNotesBottomSheet)
        assertNull(storage.lastSeenReleaseNotesVersion)
    }

    @Test
    fun `dismissing closes the notes and records the build checked`() {
        storage.lastSeenVersionCode = NEW_CODE
        area.checkReleaseNotes(NEW_CODE + 1, "1.1.0", versions)
        area.openReleaseNotes()
        assertTrue(system.showReleaseNotesBottomSheet)

        area.dismissReleaseNotes()

        assertFalse(system.showReleaseNotesBottomSheet)
        assertEquals(NEW_CODE + 1, storage.lastSeenVersionCode)
    }

    @Test
    fun `dismissing before any check records nothing`() {
        area.openReleaseNotes()

        area.dismissReleaseNotes()

        assertFalse(system.showReleaseNotesBottomSheet)
        assertEquals(0, storage.lastSeenVersionCode)
    }

    @Test
    fun `the update dialogs show and hide`() {
        area.setShowUpdateAvailableDialog(true)
        area.setShowUpdateDownloadedDialog(true)
        assertTrue(system.showUpdateAvailableDialog)
        assertTrue(system.showUpdateDownloadedDialog)

        area.setShowUpdateAvailableDialog(false)
        area.setShowUpdateDownloadedDialog(false)
        assertFalse(system.showUpdateAvailableDialog)
        assertFalse(system.showUpdateDownloadedDialog)
    }

    @Test
    fun `the rename dialog opens for the folder`() {
        val folder = AppFolder(id = "f", name = "Work")

        OverlaySheetLogic(holder).openEditFolderForFolder(folder)

        assertEquals(folder, holder.groupsState.value.activeFolder)
        assertTrue(holder.groupsState.value.isRenameFolderDialogVisible)
    }

    private companion object {
        const val OLD_CODE = 10
        const val NEW_CODE = 11
    }
}
