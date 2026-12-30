package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

/** What the intent did, for the crash report of a write that failed; never the name of the folder or of an app. */
val FolderViewIntent.telemetryKey: String
    get() = when (this) {
        is FolderViewIntent.OpenCreateFolderDialog -> "open_create"
        is FolderViewIntent.SubmitFolderName -> "create"
        is FolderViewIntent.OpenFolder -> "open"
        FolderViewIntent.CloseFolder -> "close"
        is FolderViewIntent.LaunchApp -> "launch"
        is FolderViewIntent.AddAppToFolder -> "add_app"
        is FolderViewIntent.SaveFolder -> "save"
        is FolderViewIntent.DeleteFolder -> "delete"
        is FolderViewIntent.AddWidgetToFolder -> "add_widget"
        is FolderViewIntent.RemoveFolderWidget -> "remove_widget"
    }
