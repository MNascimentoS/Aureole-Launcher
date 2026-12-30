package dev.mnascimentos.aureole.composable.sheets.model

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteSection
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseNotesModelsTest {

    private fun version(name: String) = ReleaseNoteVersion(versionName = name, sections = emptyList())

    private val versions = listOf(version("0.9.38"), version("0.9.30"), version("0.9.13"))

    @Test
    fun `parts ignore the commit count and read missing parts as zero`() {
        assertEquals(listOf(0, 9, 87), releaseVersionParts("0.9.87.1234"))
        assertEquals(listOf(1, 2, 0), releaseVersionParts("1.2"))
        assertEquals(listOf(0, 9, 5), releaseVersionParts("0.9.5-debug"))
    }

    @Test
    fun `compares part by part, not as text`() {
        assertTrue(compareReleaseVersions("0.9.100", "0.9.38") > 0)
        assertTrue(compareReleaseVersions("0.9.13", "0.10.0") < 0)
        assertEquals(0, compareReleaseVersions("0.9.38", "0.9.38.512"))
    }

    @Test
    fun `current is the note of the same version`() {
        assertEquals("0.9.30", currentReleaseVersionName(versions, "0.9.30"))
    }

    @Test
    fun `current is the newest note below a newer build with commits`() {
        assertEquals("0.9.38", currentReleaseVersionName(versions, "0.9.87.1300"))
        assertEquals("0.9.30", currentReleaseVersionName(versions, "0.9.33.900"))
    }

    @Test
    fun `no current below every note or on a dev build`() {
        assertNull(currentReleaseVersionName(versions, "0.9.12"))
        assertNull(currentReleaseVersionName(versions, "0.1.1234"))
    }

    @Test
    fun `opens on the current version, else on the newest`() {
        assertEquals("0.9.30", initialReleaseVersionName(versions, "0.9.31.10"))
        assertEquals("0.9.38", initialReleaseVersionName(versions.reversed(), "0.1.50"))
    }

    @Test
    fun `has no initial version without versions`() {
        assertNull(initialReleaseVersionName(emptyList(), "0.9.38"))
        assertNull(resolveReleaseVersion(emptyList(), null, "0.9.38"))
    }

    @Test
    fun `resolves the chosen version by name, else the initial one`() {
        assertEquals("0.9.13", resolveReleaseVersion(versions, "0.9.13", "0.9.38")?.versionName)
        assertEquals("0.9.30", resolveReleaseVersion(versions, "9.9.9", "0.9.30")?.versionName)
        assertEquals("0.9.30", resolveReleaseVersion(versions, null, "0.9.30")?.versionName)
    }

    @Test
    fun `unseen notes are the ones above the last seen and up to the installed`() {
        assertTrue(hasUnseenReleaseNotes(versions, "0.9.30", "0.9.40.1"))
        assertTrue(hasUnseenReleaseNotes(versions, null, "0.9.40.1"))
        assertFalse(hasUnseenReleaseNotes(versions, "0.9.38", "0.9.40.1"))
        assertFalse(hasUnseenReleaseNotes(versions, "0.9.13", "0.9.20"))
        assertFalse(hasUnseenReleaseNotes(versions, null, "0.1.99"))
    }

    @Test
    fun `section titles show only with several sections`() {
        val section = ReleaseNoteSection(title = R.string.release_notes_0938_section_1, items = emptyList())
        assertFalse(showsSectionTitles(emptyList()))
        assertFalse(showsSectionTitles(listOf(section)))
        assertTrue(showsSectionTitles(listOf(section, section)))
    }
}
