package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteItem
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteSection
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteType

internal val releaseNotes0913: List<ReleaseNoteSection> = listOf(
    ReleaseNoteSection(
        title = R.string.release_notes_0913_section_1,
        items = listOf(
            ReleaseNoteItem(
                title = R.string.release_notes_0913_1_title,
                description = R.string.release_notes_0913_1_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0913_2_title,
                description = R.string.release_notes_0913_2_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0913_3_title,
                description = R.string.release_notes_0913_3_description,
                type = ReleaseNoteType.IMPROVEMENT
            )
        )
    ),
    ReleaseNoteSection(
        title = R.string.release_notes_0913_section_2,
        items = listOf(
            ReleaseNoteItem(
                title = R.string.release_notes_0913_4_title,
                description = R.string.release_notes_0913_4_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0913_5_title,
                description = R.string.release_notes_0913_5_description,
                type = ReleaseNoteType.IMPROVEMENT
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0913_6_title,
                description = R.string.release_notes_0913_6_description,
                type = ReleaseNoteType.IMPROVEMENT
            )
        )
    ),
    ReleaseNoteSection(
        title = R.string.release_notes_0913_section_3,
        items = listOf(
            ReleaseNoteItem(
                title = R.string.release_notes_0913_7_title,
                description = R.string.release_notes_0913_7_description,
                type = ReleaseNoteType.FIX
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0913_8_title,
                description = R.string.release_notes_0913_8_description,
                type = ReleaseNoteType.FIX
            )
        )
    )
)
