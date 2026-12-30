package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteItem
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteSection
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteType

internal val releaseNotes0987: List<ReleaseNoteSection> = listOf(
    ReleaseNoteSection(
        title = R.string.release_notes_0987_section_1,
        items = listOf(
            ReleaseNoteItem(
                title = R.string.release_notes_0987_1_title,
                description = R.string.release_notes_0987_1_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0987_2_title,
                description = R.string.release_notes_0987_2_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0987_3_title,
                description = R.string.release_notes_0987_3_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0987_4_title,
                description = R.string.release_notes_0987_4_description,
                type = ReleaseNoteType.FEATURE
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0987_5_title,
                description = R.string.release_notes_0987_5_description,
                type = ReleaseNoteType.FEATURE
            )
        )
    ),
    ReleaseNoteSection(
        title = R.string.release_notes_0987_section_2,
        items = listOf(
            ReleaseNoteItem(
                title = R.string.release_notes_0987_6_title,
                description = R.string.release_notes_0987_6_description,
                type = ReleaseNoteType.IMPROVEMENT
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0987_7_title,
                description = R.string.release_notes_0987_7_description,
                type = ReleaseNoteType.IMPROVEMENT
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0987_8_title,
                description = R.string.release_notes_0987_8_description,
                type = ReleaseNoteType.IMPROVEMENT
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0987_9_title,
                description = R.string.release_notes_0987_9_description,
                type = ReleaseNoteType.IMPROVEMENT
            )
        )
    ),
    ReleaseNoteSection(
        title = R.string.release_notes_0987_section_3,
        items = listOf(
            ReleaseNoteItem(
                title = R.string.release_notes_0987_10_title,
                description = R.string.release_notes_0987_10_description,
                type = ReleaseNoteType.FIX
            ),
            ReleaseNoteItem(
                title = R.string.release_notes_0987_11_title,
                description = R.string.release_notes_0987_11_description,
                type = ReleaseNoteType.FIX
            )
        )
    )
)
