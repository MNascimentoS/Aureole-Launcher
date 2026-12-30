package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.R
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Every release note text is a string in English and in Portuguese (lint's MissingTranslation, with a clear message). */
class ReleaseNotesStringsTest {

    private val names: Map<Int, String> = R.string::class.java.fields.associate { it.getInt(null) to it.name }

    private fun keys(folder: String): Set<String> {
        val file = listOf("src/main/res/$folder/strings.xml", "app/src/main/res/$folder/strings.xml")
            .map(::File)
            .first { it.exists() }
        return Regex("""<string name="([a-z0-9_]+)">""").findAll(file.readText()).map { it.groupValues[1] }.toSet()
    }

    private fun noteKeys(): List<String> = ReleaseNotesRepository.getReleaseNotes().flatMap { version ->
        version.sections.flatMap { section ->
            listOf(section.title) + section.items.flatMap { listOf(it.title, it.description) }
        }
    }.map { names.getValue(it) }

    @Test
    fun `every note string exists in values and values-pt-rBR`() {
        val english = keys("values")
        val portuguese = keys("values-pt-rBR")
        val keys = noteKeys()

        assertTrue(keys.size > 100)
        keys.forEach { key ->
            assertTrue("Release note string $key is missing in values/strings.xml", key in english)
            assertTrue("Release note string $key is missing in values-pt-rBR/strings.xml", key in portuguese)
            assertTrue("Release note string $key must start with release_notes_", key.startsWith("release_notes_"))
        }
    }
}
