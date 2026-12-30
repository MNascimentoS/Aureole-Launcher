package dev.mnascimentos.aureole.feature.home.components.quickbutton

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.dialogs.model.FolderButtonMetrics
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.model.ShortcutAction
import dev.mnascimentos.aureole.core.data.model.ShortcutType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchTarget
import dev.mnascimentos.aureole.feature.home.components.containers.folder.ContainerFolderLabel
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.QuickButtonGridItemCallbacks
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.QuickButtonGridItemStyle
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.displayTitle
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.quickButtonGlassOf
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.util.IntentUtils

@Composable
fun GridQuickButtonContent(
    item: LauncherItemState,
    actions: HomeScreenActions,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    val appearance = homeAppearanceState()
    val context = LocalContext.current
    val uiState = LocalHomeUiState.current
    val defaultModel = QuickButtonModel(id = item.id)
    val model = item.quickButtonModel ?: defaultModel
    val appInfo = remember(model.shortcuts.click, uiState.apps) {
        if (model.shortcuts.click.type == ShortcutType.OPEN_APP) {
            uiState.apps.find { it.packageName == model.shortcuts.click.target }
        } else {
            null
        }
    }

    val title = model.displayTitle(appInfo?.label)

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(FolderButtonMetrics.MediumSize)) {
            QuickButtonGridItem(
                model = model,
                callbacks = QuickButtonGridItemCallbacks(
                    onAction = { runQuickButtonAction(context, actions, it, title) },
                    onLongPress = { actions.onOpenQuickButtonSettings(item.id) }
                ),
                style = QuickButtonGridItemStyle(
                    appInfo = appInfo,
                    glass = quickButtonGlassOf(hazeState, appearance.isHazeEnabled, appearance.hazeOpacity)
                )
            )
        }
        if (model.appearance.showLabel) {
            ContainerFolderLabel(name = title)
        }
    }
}

/**
 * Runs what a tap on a quick button does: [action] is its click shortcut and [title] the button's name, for the
 * notice when what it opens does not open.
 */
internal fun runQuickButtonAction(
    context: Context,
    actions: HomeScreenActions,
    action: ShortcutAction,
    title: String,
) {
    val launch = { target: LaunchTarget ->
        actions.onLaunch(LaunchRequest(target, LaunchPlace.QuickButton, TextResource.fromString(title)))
    }
    when (action.type) {
        ShortcutType.ALL_APPS -> actions.onAllAppsDrawerOpen()
        ShortcutType.SETTINGS -> actions.onSettingsClick()
        ShortcutType.NOTIFICATIONS -> IntentUtils.expandNotificationShade(context)
        ShortcutType.NONE -> Unit
        ShortcutType.ASSISTANT -> launch(LaunchTarget.Assistant)
        ShortcutType.OPEN_APP -> if (action.target.isNotEmpty()) launch(LaunchTarget.App(action.target))
        ShortcutType.SYSTEM_INTENT -> launch(LaunchTarget.SystemIntent(action.target))
    }
}

@AureolePreview
@Composable
private fun GridQuickButtonContentPreview() {
    val dummyActions = HomeScreenActions(
        onWidgetRowHeightChanged = {},
        onAppClick = {},
        onExpandNotificationShade = {},
        onFolderIntent = {},
        onSetAddAppToFolderDialogVisible = {},
        onSetRenameFolderDialogVisible = {},
        onSearchQueryChanged = {},
        onSettingsClick = {},
        onAllAppsDrawerClose = {},
        onAllAppsDrawerOpen = {}
    )
    AureoleLauncherTheme {
        Box(modifier = Modifier.size(100.dp)) {
            GridQuickButtonContent(
                item = LauncherItemState(id = "test"),
                actions = dummyActions
            )
        }
    }
}
