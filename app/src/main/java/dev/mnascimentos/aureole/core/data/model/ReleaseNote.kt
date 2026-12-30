package dev.mnascimentos.aureole.core.data.model

import androidx.annotation.StringRes

enum class ReleaseNoteType {
    FEATURE,
    IMPROVEMENT,
    FIX
}

/** One change of a version; [title] and [description] are string resources, so they follow the app language. */
data class ReleaseNoteItem(
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    val type: ReleaseNoteType = ReleaseNoteType.FEATURE
)

data class ReleaseNoteSection(
    @param:StringRes val title: Int,
    val items: List<ReleaseNoteItem>
)

/** The notes of one version, named "x.y.z"; the installed version decides which one is current. */
data class ReleaseNoteVersion(
    val versionName: String,
    val sections: List<ReleaseNoteSection>
)
