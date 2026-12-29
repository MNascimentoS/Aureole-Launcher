package dev.mnascimentos.aureole.composable.dialogs.model

/**
 * True when closing the sheet has something to save: the name or look ([toDetails]) or the apps, in order. The
 * widgets are not counted: on a saved folder they are written as soon as they are picked or taken out.
 */
fun FolderFormDraft.isChangedFrom(initial: FolderFormDraft, placeholder: String): Boolean =
    toDetails(placeholder) != initial.toDetails(placeholder) || appPackageNames != initial.appPackageNames
