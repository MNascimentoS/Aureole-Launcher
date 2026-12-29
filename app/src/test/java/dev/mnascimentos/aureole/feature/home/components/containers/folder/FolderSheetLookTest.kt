package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.content.ComponentName
import android.graphics.drawable.ColorDrawable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import dev.mnascimentos.aureole.composable.dialogs.model.FOLDER_EMOJIS
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.FolderDetails
import dev.mnascimentos.aureole.core.data.model.FolderIconType
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRole
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetTab
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetRowParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetThumb
import dev.mnascimentos.aureole.testing.closeOverlayWithBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val TALL_WINDOW = "w400dp-h900dp"
private const val SHEET_ENTER_MS = 1000L

/** A choice tile: selectable and without text of its own (icon tiles). */
private val iconTile = SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected) and
    SemanticsMatcher.keyNotDefined(SemanticsProperties.Text)

/** The tile of [emoji] in the grid (the preview tile shows the marked emoji too, without being selectable). */
private fun emojiTile(emoji: String) = hasText(emoji) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)

/** Pressed through the semantics: on the small test window a touch can land on the scrim and close the sheet. */
private fun SemanticsNodeInteraction.tap() = performSemanticsAction(SemanticsActions.OnClick)

/** The Look tab of the folder sheet: how it opens, "Folder icon" and its page, the color and "Delete folder". */
@RunWith(RobolectricTestRunner::class)
class FolderSheetLookTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val camera = AppInfo(
        label = "Camera",
        packageName = "com.camera",
        componentName = ComponentName("com.camera", "Main"),
        icon = ColorDrawable()
    )

    private fun setForm(
        folder: AppFolder? = null,
        onDelete: (() -> Unit)? = null,
        widgetRow: FolderWidgetRowParams? = null,
        onDismiss: () -> Unit = {},
        onSave: (FolderDetails) -> Unit = {}
    ) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(
                        allApps = emptyList(),
                        folder = folder,
                        initialTab = FolderSheetTab.LOOK,
                        widgetRow = widgetRow
                    ),
                    actions = FolderSheetActions(
                        onDismiss = onDismiss,
                        onSave = { details, _ -> onSave(details) },
                        onDelete = onDelete
                    )
                )
            }
        }
    }

    /** A saved folder that opens as the small list, so Look shows the "Folder icon" line. */
    private fun popupFolder(name: String = "Bank", icon: String? = "account_balance") =
        AppFolder(id = "1", name = name, icon = icon, opensExpanded = false)

    /** Leaves the page of icons, then closes the sheet. */
    private fun closeFromIconPage() {
        composeTestRule.closeOverlayWithBack()
        composeTestRule.closeOverlayWithBack()
    }

    @Test
    fun `a new folder opens on How the folder opens, Expanded, without the icon line or a Create button`() {
        setForm()

        composeTestRule.onNodeWithText("New folder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Name it").assertIsDisplayed()
        composeTestRule.onNodeWithText("How the folder opens").assertExists()
        composeTestRule.onNodeWithText("Expanded").assertIsSelected()
        composeTestRule.onNodeWithText("Folder icon").assertDoesNotExist()
        composeTestRule.onNodeWithText("Folder color").assertExists()
        composeTestRule.onNodeWithText("SUGGESTED").assertDoesNotExist()
        composeTestRule.onNodeWithText("Create").assertDoesNotExist()
        composeTestRule.onNodeWithText("Create and pick apps").assertDoesNotExist()
    }

    @Test
    fun `Popup shows the Folder icon line with what the folder shows, and Expanded hides it again`() {
        setForm()

        composeTestRule.onNodeWithText("Popup").tap()
        composeTestRule.onNodeWithText("Folder icon").assertExists()
        composeTestRule.onNodeWithText("Icon · Folder").assertExists()

        composeTestRule.onNodeWithText("Expanded").tap()
        composeTestRule.onNodeWithText("Folder icon").assertDoesNotExist()
    }

    @Test
    fun `closing a new folder with nothing in it drops the draft`() {
        var saved: FolderDetails? = null
        var dismissed = false
        setForm(onDismiss = { dismissed = true }, onSave = { saved = it })

        composeTestRule.onNode(hasSetTextAction()).performTextInput("Bank")
        composeTestRule.closeOverlayWithBack()

        assertNull(saved)
        assertTrue(dismissed)
    }

    @Test
    fun `closing a new folder with a widget creates it with the placeholder name and the first suggestion`() {
        var saved: FolderDetails? = null
        val widgets = FolderWidgetRowParams(widgets = listOf(FolderWidgetThumb(7, "Clock")), onAdd = {}, onRemove = {})
        setForm(widgetRow = widgets, onSave = { saved = it })

        composeTestRule.closeOverlayWithBack()

        assertEquals(FolderDetails(name = "New folder", icon = "folder", opensExpanded = true), saved)
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `apps picked on Apps stay when switching to Look and closing creates the folder with them`() {
        var saved: FolderDetails? = null
        var savedApps: List<String>? = null
        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(allApps = listOf(camera)),
                    actions = FolderSheetActions(
                        onDismiss = {},
                        onSave = { details, apps ->
                            saved = details
                            savedApps = apps
                        }
                    )
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        // Creating, the Apps tab has no search.
        composeTestRule.onNodeWithText("Search apps").assertDoesNotExist()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("Bank")
        composeTestRule.onNodeWithText("Camera").tap()
        composeTestRule.onNodeWithText("Look").tap()
        composeTestRule.onNodeWithText("Folder color").assertExists()
        composeTestRule.closeOverlayWithBack()

        assertEquals(listOf("com.camera"), savedApps)
        assertEquals("account_balance", saved?.icon)
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `Folder icon opens the page with the kinds on top and the suggestions as the first category`() {
        setForm(folder = popupFolder())

        composeTestRule.onNodeWithText("Folder icon").tap()

        // "Apps" is both the tab and the first kind of the page.
        composeTestRule.onAllNodesWithText("Apps").assertCountEquals(2)
        composeTestRule.onNodeWithText("Icon").assertIsSelected()
        val suggested = composeTestRule.onAllNodesWithText("Suggested for “Bank”").fetchSemanticsNodes()
        assertTrue(suggested.isNotEmpty())
        composeTestRule.onNodeWithText("Back to the folder").assertDoesNotExist()
        composeTestRule.onNodeWithText("Folder color").assertDoesNotExist()
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `picking a suggested icon stays on the page and saves it on close`() {
        val saved = mutableListOf<FolderDetails>()
        setForm(folder = popupFolder(), onSave = { saved += it })

        composeTestRule.onNodeWithText("Folder icon").tap()
        // The suggestions for "Bank" with "account_balance" marked: account_balance, payments, credit_card...
        composeTestRule.onAllNodes(iconTile)[2].tap()
        composeTestRule.onAllNodes(iconTile)[2].assertIsSelected()
        composeTestRule.onNodeWithText("Icon").assertExists()
        closeFromIconPage()

        assertEquals(listOf("credit_card"), saved.map { it.icon })
    }

    @Test
    fun `back from the page of icons returns to Look without closing`() {
        var saved: FolderDetails? = null
        setForm(folder = popupFolder(), onSave = { saved = it })

        composeTestRule.onNodeWithText("Folder icon").tap()
        composeTestRule.closeOverlayWithBack()

        composeTestRule.onNodeWithText("Edit folder").assertIsDisplayed()
        composeTestRule.onNodeWithText("How the folder opens").assertExists()
        assertNull(saved)
    }

    @Test
    fun `Letter on the page saves a letter folder`() {
        var saved: FolderDetails? = null
        setForm(folder = popupFolder(), onSave = { saved = it })

        composeTestRule.onNodeWithText("Folder icon").tap()
        composeTestRule.onNodeWithText("Letter").tap()
        composeTestRule.onNodeWithText("The first letter of the name, in the theme font. It changes with the name.")
            .assertExists()
        closeFromIconPage()

        assertEquals(FolderIconType.LETTER, saved?.iconType)
    }

    @Test
    fun `Apps on the page saves a folder that shows its apps closed`() {
        var saved: FolderDetails? = null
        setForm(folder = popupFolder(), onSave = { saved = it })

        composeTestRule.onNodeWithText("Folder icon").tap()
        // The tab comes first, then the kind "Apps" of the page.
        composeTestRule.onAllNodesWithText("Apps")[1].tap()
        closeFromIconPage()

        assertEquals(true, saved?.displayAsGrid)
    }

    @Test
    fun `Emoji marks the first common emoji and saves the one picked`() {
        var saved: FolderDetails? = null
        setForm(folder = popupFolder(), onSave = { saved = it })

        composeTestRule.onNodeWithText("Folder icon").tap()
        composeTestRule.onNodeWithText("Emoji").tap()
        composeTestRule.onNode(emojiTile(FOLDER_EMOJIS.first())).assertIsSelected()
        composeTestRule.onNode(emojiTile(FOLDER_EMOJIS[4])).tap()
        closeFromIconPage()

        assertEquals(FolderIconType.EMOJI, saved?.iconType)
        assertEquals(FOLDER_EMOJIS[4], saved?.emoji)
    }

    @Test
    fun `the plus tile takes any emoji typed on the keyboard`() {
        var saved: FolderDetails? = null
        setForm(folder = popupFolder(), onSave = { saved = it })

        composeTestRule.onNodeWithText("Folder icon").tap()
        composeTestRule.onNodeWithText("Emoji").tap()
        composeTestRule.onNodeWithContentDescription("Another emoji").tap()
        composeTestRule.onNodeWithContentDescription("Type an emoji").performTextInput("🦄")
        closeFromIconPage()

        assertEquals("🦄", saved?.emoji)
    }

    @Test
    fun `switching to Expanded hides the icon line but keeps the icon chosen`() {
        var saved: FolderDetails? = null
        setForm(folder = popupFolder(), onSave = { saved = it })

        composeTestRule.onNodeWithText("Folder icon").tap()
        composeTestRule.onNodeWithText("Letter").tap()
        composeTestRule.closeOverlayWithBack()
        composeTestRule.onNodeWithText("Expanded").tap()
        composeTestRule.onNodeWithText("Folder icon").assertDoesNotExist()
        composeTestRule.closeOverlayWithBack()

        assertEquals(FolderIconType.LETTER, saved?.iconType)
        assertEquals(true, saved?.opensExpanded)
    }

    @Test
    fun `editing shows the name, no Save or Create button and Delete folder at the end`() {
        var deleted = false
        setForm(folder = AppFolder(id = "1", name = "Tools", icon = "build"), onDelete = { deleted = true })

        composeTestRule.onNodeWithText("Edit folder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tools").assertExists()
        composeTestRule.onNodeWithText("Save").assertDoesNotExist()
        composeTestRule.onNodeWithText("Create").assertDoesNotExist()
        composeTestRule.onNodeWithText("Delete folder").tap()

        assertEquals(true, deleted)
    }

    @Test
    fun `editing and changing the name saves the new details once on close`() {
        val saved = mutableListOf<FolderDetails>()
        val color = ThemeColorRef.Role(ThemeColorRole.OUTLINE)
        setForm(folder = AppFolder(id = "1", name = "Tools", icon = "build", color = color), onSave = { saved += it })

        composeTestRule.onNode(hasSetTextAction()).performTextReplacement("Work tools")
        composeTestRule.closeOverlayWithBack()

        val expected = FolderDetails(
            name = "Work tools",
            icon = "build",
            color = color,
            displayAsGrid = false,
            opensExpanded = true
        )
        assertEquals(listOf(expected), saved)
    }

    @Test
    fun `Popup in How the folder opens saves a folder that opens as the small list`() {
        val saved = mutableListOf<FolderDetails>()
        setForm(folder = AppFolder(id = "1", name = "Tools", icon = "build"), onSave = { saved += it })

        composeTestRule.onNodeWithText("Popup").tap()
        composeTestRule.closeOverlayWithBack()

        assertEquals(listOf(false), saved.map { it.opensExpanded })
    }

    @Test
    fun `editing without a change does not save, even for a folder without icon`() {
        val saved = mutableListOf<FolderDetails>()
        setForm(folder = AppFolder(id = "1", name = "Tools"), onSave = { saved += it })

        composeTestRule.closeOverlayWithBack()

        assertEquals(emptyList<FolderDetails>(), saved)
    }

    @Test
    fun `creating does not show the delete row`() {
        setForm(onDelete = {})

        composeTestRule.onNodeWithText("Delete folder").assertDoesNotExist()
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `editing the apps of a folder saves them on close, in order, with the search below`() {
        val apps = listOf("Camera", "Gallery").map {
            AppInfo(
                label = it,
                packageName = "com.${it.lowercase()}",
                componentName = ComponentName("com.${it.lowercase()}", "Main"),
                icon = ColorDrawable()
            )
        }
        var savedApps: List<String>? = null
        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderSheet(
                    params = FolderSheetParams(
                        allApps = apps,
                        folder = AppFolder(id = "f", name = "Media", appPackageNames = listOf("com.gallery"))
                    ),
                    actions = FolderSheetActions(onDismiss = {}, onSave = { _, picked -> savedApps = picked })
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHEET_ENTER_MS)

        composeTestRule.onNodeWithText("Search apps").assertExists()
        composeTestRule.onNodeWithText("Camera").tap()
        composeTestRule.closeOverlayWithBack()

        assertEquals(listOf("com.gallery", "com.camera"), savedApps)
    }
}
