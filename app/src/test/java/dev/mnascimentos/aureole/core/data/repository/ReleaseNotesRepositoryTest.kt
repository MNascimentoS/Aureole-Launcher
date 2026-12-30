package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.sheets.model.compareReleaseVersions
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseNotesRepositoryTest {

    private val notes = ReleaseNotesRepository.getReleaseNotes()

    @Test
    fun `lists only the 0_9 versions, newest first`() {
        assertEquals(
            listOf("0.9.87", "0.9.38", "0.9.30", "0.9.24", "0.9.20", "0.9.18", "0.9.13"),
            notes.map { it.versionName }
        )
        val names = notes.map { it.versionName }
        assertEquals(names, names.sortedWith(::compareReleaseVersions).reversed())
    }

    @Test
    fun `every version has sections and every section has notes`() {
        notes.forEach { version ->
            assertTrue("Sections of ${version.versionName}", version.sections.isNotEmpty())
            version.sections.forEach { section -> assertTrue(section.items.isNotEmpty()) }
        }
    }

    @Test
    fun `0_9_38 keeps the save on close note and 0_9_30 its fixes`() {
        val latest = notes.first { it.versionName == "0.9.38" }
        val previous = notes.first { it.versionName == "0.9.30" }

        assertEquals(R.string.release_notes_0938_1_title, latest.sections.first().items.first().title)
        assertTrue(previous.sections.any { section -> section.items.any { it.type == ReleaseNoteType.FIX } })
    }
}
