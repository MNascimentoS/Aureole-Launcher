package dev.mnascimentos.aureole.feature.settings.extensions

import dev.mnascimentos.aureole.core.designsystem.utils.AppMotion
import dev.mnascimentos.aureole.feature.settings.SettingsViewModel
import dev.mnascimentos.aureole.feature.settings.model.SettingToggle

internal object SettingsToggleManager {
    fun toggleSetting(vm: SettingsViewModel, toggle: SettingToggle) {
        when (toggle) {
            SettingToggle.HAZE,
            SettingToggle.LEFT_HANDED_MODE,
            SettingToggle.CONTAINER_BACKGROUND,
            SettingToggle.CONTAINER_EXPAND_CELL,
            SettingToggle.CLOCK_BACKGROUND,
            SettingToggle.SHOW_CONTAINER_ADD_FOLDER_BUTTON,
            SettingToggle.CONTAINER -> toggleGroupOne(vm, toggle)
            SettingToggle.SHOW_FOLDER_LABELS,
            SettingToggle.HOME_OPENS_ALL_APPS,
            SettingToggle.WIDGET_ROW,
            SettingToggle.DISABLE_ALPHABET_SCRUBBER,
            SettingToggle.SHOW_SETTINGS_BUTTON_IN_ALL_APPS,
            SettingToggle.SHOW_SEARCH_BAR_IN_ALL_APPS -> toggleGroupTwo(vm, toggle)
            SettingToggle.DYNAMIC_WALLPAPER,
            SettingToggle.IN_APP_UPDATE,
            SettingToggle.THEMED_APP_ICONS,
            SettingToggle.HIDE_SHEET_HANDLE,
            SettingToggle.SWIPE_DOWN_NOTIFICATIONS,
            SettingToggle.SWIPE_UP_ALL_APPS -> toggleGroupThree(vm, toggle)
            SettingToggle.ALL_APPS_WHILE_SCRUBBING -> toggleAllAppsWhileScrubbing(vm)
            SettingToggle.DISABLE_ANIMATIONS -> toggleAnimations(vm)
        }
    }

    private fun toggleGroupOne(vm: SettingsViewModel, toggle: SettingToggle) {
        when (toggle) {
            SettingToggle.HAZE -> {
                if (!vm.appearanceSettings.isHazeSupported) return
                val newValue = !vm.uiState.value.isHazeEnabled
                vm.appearanceSettings.isHazeEnabled = newValue
                vm.updateUiState { it.copy(isHazeEnabled = newValue) }
            }
            SettingToggle.LEFT_HANDED_MODE -> {
                val newValue = !vm.uiState.value.isLeftHandedMode
                vm.systemSettings.isLeftHandedMode = newValue
                vm.updateUiState { it.copy(isLeftHandedMode = newValue) }
            }
            SettingToggle.CONTAINER_BACKGROUND -> {
                val newValue = !vm.uiState.value.isContainerBackgroundEnabled
                vm.groupSettings.isContainerBackgroundEnabled = newValue
                vm.updateUiState { it.copy(isContainerBackgroundEnabled = newValue) }
            }
            SettingToggle.CONTAINER_EXPAND_CELL -> {
                val newValue = !vm.uiState.value.isContainerExpandCell
                vm.groupSettings.isContainerExpandCell = newValue
                vm.updateUiState { it.copy(isContainerExpandCell = newValue) }
            }
            SettingToggle.CLOCK_BACKGROUND -> {
                val newValue = !vm.uiState.value.isClockBackgroundEnabled
                vm.clockSettings.isClockBackgroundEnabled = newValue
                vm.updateUiState { it.copy(isClockBackgroundEnabled = newValue) }
            }
            SettingToggle.CONTAINER -> {
                val newValue = !vm.uiState.value.isContainerEnabled
                vm.groupSettings.isContainerEnabled = newValue
                vm.updateUiState { it.copy(isContainerEnabled = newValue) }
            }
            SettingToggle.SHOW_CONTAINER_ADD_FOLDER_BUTTON -> {
                val newValue = !vm.uiState.value.showContainerAddFolderButton
                vm.groupSettings.showContainerAddFolderButton = newValue
                vm.updateUiState { it.copy(showContainerAddFolderButton = newValue) }
            }
            else -> {}
        }
    }

    private fun toggleGroupTwo(vm: SettingsViewModel, toggle: SettingToggle) {
        when (toggle) {
            SettingToggle.SHOW_FOLDER_LABELS -> {
                val newValue = !vm.uiState.value.showFolderLabels
                vm.groupSettings.showFolderLabels = newValue
                vm.updateUiState { it.copy(showFolderLabels = newValue) }
            }
            SettingToggle.HOME_OPENS_ALL_APPS -> {
                val newValue = !vm.uiState.value.homeButtonOpensAllApps
                vm.drawerSettings.homeButtonOpensAllApps = newValue
                vm.updateUiState { it.copy(homeButtonOpensAllApps = newValue) }
            }
            SettingToggle.WIDGET_ROW -> {
                val newValue = !vm.uiState.value.isWidgetRowEnabled
                vm.widgetSettings.isWidgetRowEnabled = newValue
                vm.updateUiState { it.copy(isWidgetRowEnabled = newValue) }
            }
            SettingToggle.DISABLE_ALPHABET_SCRUBBER -> {
                val newValue = !vm.uiState.value.isAlphabetScrubberDisabled
                vm.drawerSettings.isAlphabetScrubberDisabled = newValue
                vm.updateUiState { it.copy(isAlphabetScrubberDisabled = newValue) }
            }
            SettingToggle.SHOW_SETTINGS_BUTTON_IN_ALL_APPS -> {
                val newValue = !vm.uiState.value.showSettingsButtonInAllApps
                vm.drawerSettings.showSettingsButtonInAllApps = newValue
                vm.updateUiState { it.copy(showSettingsButtonInAllApps = newValue) }
            }
            SettingToggle.SHOW_SEARCH_BAR_IN_ALL_APPS -> {
                val newValue = !vm.uiState.value.showSearchBarInAllApps
                vm.drawerSettings.showSearchBarInAllApps = newValue
                vm.updateUiState { it.copy(showSearchBarInAllApps = newValue) }
            }
            else -> {}
        }
    }

    /** Every animation of the app follows the switch at once ([AppMotion]), the home's included. */
    private fun toggleAnimations(vm: SettingsViewModel) {
        val newValue = !vm.uiState.value.isAnimationsDisabled
        vm.appearanceSettings.isAnimationsDisabled = newValue
        AppMotion.isDisabled = newValue
        vm.updateUiState { it.copy(isAnimationsDisabled = newValue) }
    }

    private fun toggleAllAppsWhileScrubbing(vm: SettingsViewModel) {
        val newValue = !vm.uiState.value.isAllAppsShownWhileScrubbing
        vm.drawerSettings.isAllAppsShownWhileScrubbing = newValue
        vm.updateUiState { it.copy(isAllAppsShownWhileScrubbing = newValue) }
    }

    private fun toggleGroupThree(vm: SettingsViewModel, toggle: SettingToggle) {
        when (toggle) {
            SettingToggle.DYNAMIC_WALLPAPER -> {
                val newValue = !vm.uiState.value.isDynamicWallpaperEnabled
                vm.appearanceSettings.isDynamicWallpaperEnabled = newValue
                vm.updateUiState { it.copy(isDynamicWallpaperEnabled = newValue) }
            }
            SettingToggle.IN_APP_UPDATE -> {
                val newValue = !vm.uiState.value.isInAppUpdateEnabled
                vm.systemSettings.isInAppUpdateEnabled = newValue
                vm.updateUiState { it.copy(isInAppUpdateEnabled = newValue) }
            }
            SettingToggle.HIDE_SHEET_HANDLE -> {
                val newValue = !vm.uiState.value.isSheetHandleHidden
                vm.appearanceSettings.isSheetHandleHidden = newValue
                vm.updateUiState { it.copy(isSheetHandleHidden = newValue) }
            }
            SettingToggle.THEMED_APP_ICONS -> {
                val newValue = !vm.uiState.value.isThemedAppIconsEnabled
                vm.appearanceSettings.isThemedAppIconsEnabled = newValue
                vm.updateUiState { it.copy(isThemedAppIconsEnabled = newValue) }
            }
            SettingToggle.SWIPE_DOWN_NOTIFICATIONS -> {
                val newValue = !vm.uiState.value.isSwipeDownNotificationsEnabled
                vm.drawerSettings.isSwipeDownNotificationsEnabled = newValue
                vm.updateUiState { it.copy(isSwipeDownNotificationsEnabled = newValue) }
            }
            SettingToggle.SWIPE_UP_ALL_APPS -> {
                val newValue = !vm.uiState.value.isSwipeUpAllAppsEnabled
                vm.drawerSettings.isSwipeUpAllAppsEnabled = newValue
                vm.updateUiState { it.copy(isSwipeUpAllAppsEnabled = newValue) }
            }
            else -> {}
        }
    }
}
