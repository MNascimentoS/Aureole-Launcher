package dev.mnascimentos.aureole.composable.dialogs.model

/**
 * True when closing the sheet has something to save: the name or look ([toDetails]) or the apps, in order. The
 * widgets are not counted: on a saved folder they are written as soon as they are picked or taken out.
 */
fun FolderFormDraft.isChangedFrom(initial: FolderFormDraft, placeholder: String): Boolean =
    toDetails(placeholder) != initial.toDetails(placeholder) || appPackageNames != initial.appPackageNames

/** A folder being created is made on closing only when it holds something: an app or a widget. */
fun FolderFormDraft.holdsSomething(): Boolean = appPackageNames.isNotEmpty() || widgetIds.isNotEmpty()

/**
 * What closing the folder sheet does: a saved folder ([isEditing]) saves when something changed; a new one is
 * created when it holds an app or a widget, and otherwise the draft is just dropped.
 */
fun FolderFormDraft.savesOnClose(initial: FolderFormDraft, placeholder: String, isEditing: Boolean): Boolean =
    if (isEditing) isChangedFrom(initial, placeholder) else holdsSomething()
