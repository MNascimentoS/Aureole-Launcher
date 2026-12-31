package dev.mnascimentos.aureole.feature.home.components.containers.area

/**
 * The groups area of the home: the app groups and their editor, the folders (sheet, edits, widgets and undos) and
 * the favorites of the apps lists, all working with [deps].
 */
class GroupsArea(deps: GroupsAreaDeps) {
    /** The groups and folders on screen, read again after each write. */
    val state = GroupsStateLogic(deps)

    /** Groups that leave the home and what brings them back. */
    val drops = ContainerDropLogic(deps, state)

    /** The group editor. */
    val containers = ContainerEditLogic(deps, state, drops)

    /** The folder sheet and its dialogs. */
    val folderSheet = FolderSheetLogic(deps, state)

    /** The widgets of a folder. */
    val folderWidgets = FolderWidgetLogic(deps, state)

    /** Folders created, changed and erased. */
    val folderEdits = FolderEditLogic(deps, state, folderSheet)

    /** What the folder views ask. */
    val folders = FolderIntentLogic(deps, state, folderSheet, folderEdits, folderWidgets)

    /** The favorites of the apps lists. */
    val favorites = FavoritesLogic(deps)
}
