package dev.mnascimentos.aureole.feature.home.components.containers

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.clock.scaledLayout
import dev.mnascimentos.aureole.composable.controls.AureoleSheetTabBar
import dev.mnascimentos.aureole.composable.dialogs.model.folderFormTitleRes
import dev.mnascimentos.aureole.composable.homeClockState
import dev.mnascimentos.aureole.composable.preview.AureolePreviewFrame
import dev.mnascimentos.aureole.composable.preview.aureoleDashedBorder
import dev.mnascimentos.aureole.composable.preview.fitInRoom
import dev.mnascimentos.aureole.composable.preview.model.previewScale
import dev.mnascimentos.aureole.composable.sheets.AureoleSheetSavedHint
import dev.mnascimentos.aureole.composable.sheets.asSheetPage
import dev.mnascimentos.aureole.composable.tips.TipPulse
import dev.mnascimentos.aureole.composable.undo.AureoleUndoSnackbar
import dev.mnascimentos.aureole.composable.undo.model.UndoSnackbarState
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.LocalOverlayLayout
import dev.mnascimentos.aureole.core.designsystem.model.OverlayLayout
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.feature.home.components.clock.model.showsClockSaveHint
import dev.mnascimentos.aureole.feature.home.components.containers.model.GROUP_POSITION_BADGE_TAG
import dev.mnascimentos.aureole.feature.home.components.containers.model.GROUP_PREVIEW_TAG
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupRemovalBar
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupSheetNav
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupSheetPage
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupTab
import dev.mnascimentos.aureole.feature.home.components.containers.model.addSlotCountFor
import dev.mnascimentos.aureole.feature.home.components.containers.model.groupItemCount
import dev.mnascimentos.aureole.feature.home.components.containers.model.groupPreviewCellSize
import dev.mnascimentos.aureole.feature.home.components.containers.model.groupPreviewOrientation
import dev.mnascimentos.aureole.feature.home.components.containers.model.isLyingDown
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions

/**
 * The header of the page open in [nav]: title and subtitle centered, no back arrow and no tab bar; on the tabs,
 * [this]. The system back ([onBack]) returns to the tab; dragging down or tapping outside closes the sheet
 * ([onClose]). While the tab bar still shrinks away under a color page ([isTabBarDrawn]) it keeps its margins, so the
 * sheet does not jump.
 */
@Composable
internal fun AureoleEditOverlayConfig.forGroupPage(
    nav: GroupSheetNav,
    state: EditContainerState,
    onBack: () -> Unit,
    onClose: () -> Unit,
    isTabBarDrawn: Boolean = false
): AureoleEditOverlayConfig {
    val (title, subtitle) = when (val page = nav.page) {
        GroupSheetPage.Tabs -> return this
        GroupSheetPage.AddApps -> {
            val count = groupItemCount(state.itemsList)
            stringResource(R.string.home_container_group_add_apps_title) to if (count == 0) {
                stringResource(R.string.home_container_group_add_apps_empty)
            } else {
                pluralStringResource(R.plurals.home_container_group_add_apps_count, count, count)
            }
        }
        GroupSheetPage.NewFolder -> stringResource(R.string.home_container_group_new_folder_title) to
            stringResource(R.string.home_container_group_new_folder_subtitle)
        GroupSheetPage.QuickButton -> stringResource(R.string.home_container_group_add_quick_button) to
            stringResource(R.string.home_container_add_quick_button_subtitle)
        is GroupSheetPage.Color -> stringResource(page.target.titleRes) to null
        is GroupSheetPage.FolderEditor -> stringResource(folderFormTitleRes(nav.folderMode, isEditing = true)) to null
        is GroupSheetPage.QuickButtonEditor -> stringResource(R.string.home_quickbutton_appearance_title) to null
    }
    return asSheetPage(
        title = title,
        subtitle = subtitle,
        onBack = onBack,
        onClose = onClose,
        hasBackArrow = false
    ).copy(hasTabBottomBar = nav.page is GroupSheetPage.Color && isTabBarDrawn)
}

/**
 * The group drawn above the sheet: always lying down in a row there, and standing up in a column next to the sheet
 * (landscape), whatever position it saves ([groupPreviewOrientation]); the saved one shows in a badge on the top
 * corner. Inside the dashed outline of the cell, with the "+" slots that open "Add apps" ([onAddApps]), the whole
 * row (or column) shrinks to fit the room, never scrolls. Short, so it rises with the sheet and stays pinned on top.
 */
@Composable
internal fun GroupSheetPreview(state: EditContainerState, homeSize: DpSize?, onAddApps: () -> Unit) {
    val layout = LocalOverlayLayout.current
    val isSideBySide = layout == OverlayLayout.SIDE_BY_SIDE
    val orientation = groupPreviewOrientation(layout)
    val config = state.toConfig().copy(
        orientation = orientation,
        addSlotCount = addSlotCountFor(state.itemsList.size),
        onAddSlotClick = onAddApps
    )
    // Half of the badge rises above the outline: the preview keeps room for it, so it is never under the status bar.
    val badgeOverhang = AureoleDS.dimens.large / 2
    AureolePreviewFrame {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AureoleDS.dimens.large),
            contentAlignment = Alignment.Center
        ) {
            // A group that fills its cell is as big as the cell on the home, turned to lie as the preview draws it.
            // Any other wraps its items, so it grows as they are added; in both the whole shrinks to the room.
            // Next to the sheet (landscape) it grows to the width of its column instead.
            val roomHeight = (maxHeight - badgeOverhang).value
            val sizeModifier = homeSize?.takeIf { state.isExpandCell && it.width.value >= 1f && it.height.value >= 1f }
                ?.let { groupPreviewCellSize(it, isLyingDown(orientation)) }
                ?.let { size ->
                    val scale =
                        previewScale(isSideBySide, size.width.value, size.height.value, maxWidth.value, roomHeight)
                    Modifier.scaledLayout(scale).size(size)
                } ?: Modifier.fitInRoom(grows = isSideBySide)
            Box(modifier = Modifier.padding(top = badgeOverhang)) {
                Container(
                    config = config,
                    onFolderClick = { _, _ -> },
                    modifier = Modifier
                        .testTag(GROUP_PREVIEW_TAG)
                        .aureoleDashedBorder()
                        .padding(AureoleDS.dimens.xSmall)
                        .then(sizeModifier)
                )
                GroupPositionBadge(
                    isUpright = !isLyingDown(state.orientation),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = -AureoleDS.dimens.medium, y = -badgeOverhang)
                        .testTag(GROUP_POSITION_BADGE_TAG)
                )
            }
        }
    }
}

/**
 * Below the tabs' content: the "removed" snackbar with Undo while one shows, the "saved when you
 * close" line on the Items tab during the onboarding only, and the tab bar; [isLayoutPulsing] rings the
 * Layout tab (tip 2).
 */
@Composable
internal fun ColumnScope.GroupSheetBottomBar(
    nav: GroupSheetNav,
    removal: GroupRemovalBar,
    isLayoutPulsing: Boolean,
    onTabSelected: (GroupTab) -> Unit
) {
    AureoleUndoSnackbar(
        state = removal.removed?.let {
            UndoSnackbarState(
                id = it.id,
                message = TextResource.fromResId(R.string.home_container_group_removed, it.name)
            )
        },
        isLeftHanded = removal.isLeftHanded,
        onUndo = removal.onUndo,
        onTimeout = removal.onTimeout,
        modifier = Modifier.padding(bottom = AureoleDS.dimens.xSmall)
    )
    val homeState = LocalHomeUiState.current
    val homeActions = LocalHomeActions.current
    val showsSavedHint = showsClockSaveHint(homeState.onboarding.stage, homeClockState().isClockSaveHintDismissed)
    if (nav.tab == GroupTab.ITEMS && showsSavedHint) {
        AureoleSheetSavedHint(onClick = homeActions.onDismissClockSaveHint)
    }
    Box(modifier = Modifier.fillMaxWidth()) {
        AureoleSheetTabBar(
            labels = GroupTab.entries.map { stringResource(it.labelRes) },
            selectedIndex = GroupTab.entries.indexOf(nav.tab),
            description = stringResource(R.string.home_container_group_tab_bar_description),
            onSelect = { onTabSelected(GroupTab.entries[it]) }
        )
        if (isLayoutPulsing) {
            // The ring over the Layout segment takes no touch: the tab below still gets the tap.
            Row(modifier = Modifier.matchParentSize().padding(AureoleDS.dimens.xxSmall)) {
                GroupTab.entries.forEach { tab ->
                    TipPulse(isActive = tab == GroupTab.LAYOUT, modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Spacer(modifier = Modifier.matchParentSize())
                    }
                }
            }
        }
    }
}
