package dev.mnascimentos.aureole.feature.home.model

/** The system area of the home: in-app update and its prompts, release notes, hand mode and app version. */
data class SystemUiState(
    val isLeftHandedMode: Boolean = false,
    val isInAppUpdateEnabled: Boolean = true,
    val showUpdateAvailableDialog: Boolean = false,
    val showUpdateDownloadedDialog: Boolean = false,
    val showReleaseNotesBottomSheet: Boolean = false,
    val currentVersionName: String = "0.3.13"
)
