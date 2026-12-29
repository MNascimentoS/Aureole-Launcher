package dev.mnascimentos.aureole.feature.settings.extensions

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.FolderDetails
import dev.mnascimentos.aureole.core.data.model.withDetails
import dev.mnascimentos.aureole.feature.settings.SettingsViewModel
import kotlinx.coroutines.launch

/** Creates the folder with the name, look and apps chosen in the folder sheet. */
fun SettingsViewModel.createFolder(details: FolderDetails, apps: List<String> = emptyList()) {
    viewModelScope.launch {
        val newFolder = AppFolder(name = details.name, appPackageNames = apps).withDetails(details)
        folderRepository.addFolder(newFolder)
        updateUiState {
            it.copy(
                showCreateFolderDialog = false,
                shouldFinishActivity = true
            )
        }
    }
}
