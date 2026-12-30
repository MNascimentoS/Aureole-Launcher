package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteItem
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteSection
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteType

internal val releaseNotes0938: List<ReleaseNoteSection> = listOf(
    ReleaseNoteSection(
        title = R.string.release_notes_0938_section_1,
        items = listOf(
            ReleaseNoteItem(
                title = R.string.release_notes_0938_1_title,
                description = R.string.release_notes_0938_1_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0938_2_title,
                description = R.string.release_notes_0938_2_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0938_3_title,
                description = R.string.release_notes_0938_3_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0938_4_title,
                description = R.string.release_notes_0938_4_description,
                type = ReleaseNoteType.FEATURE
            )
        )
    ),
    ReleaseNoteSection(
        title = R.string.release_notes_0938_section_2,
        items = listOf(
            ReleaseNoteItem(
                title = R.string.release_notes_0938_5_title,
                description = R.string.release_notes_0938_5_description,
                type = ReleaseNoteType.IMPROVEMENT
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0938_6_title,
                description = R.string.release_notes_0938_6_description,
                type = ReleaseNoteType.IMPROVEMENT
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0938_7_title,
                description = R.string.release_notes_0938_7_description,
                type = ReleaseNoteType.IMPROVEMENT
            )
        )
    )
)
