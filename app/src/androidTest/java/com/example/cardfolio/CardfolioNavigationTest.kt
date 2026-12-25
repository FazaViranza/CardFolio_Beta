package com.example.cardfolio

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CardfolioNavigationTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun label(id: Int) = ui.activity.getString(id)

    private fun awaitText(id: Int) {
        val text = label(id)
        ui.waitUntil(10_000) {
            ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun openDemo() {
        awaitText(R.string.try_demo)
        ui.onNodeWithText(label(R.string.try_demo)).performScrollTo().performClick()
        awaitText(R.string.home)
        ui.waitForIdle()
    }

    @Test
    fun backFromDetailRestoresCatalogQueryAcrossTabs() {
        openDemo()
        ui.onNodeWithText(label(R.string.catalog)).performClick()
        ui.onNode(hasSetTextAction()).performTextInput("DLR-008")
        ui.onNodeWithText("Shaymin").performClick()
        awaitText(R.string.view_full_card)
        ui.onNodeWithText(label(R.string.back)).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains("DLR-008")
        ui.onNodeWithText(label(R.string.collection)).performClick()
        ui.onNodeWithText(label(R.string.catalog)).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains("DLR-008")
        ui.onNodeWithText("Shaymin").assertExists()
    }

    @Test
    fun notesFollowCardFromWishlistToCollection() {
        openDemo()
        ui.onNodeWithText(label(R.string.catalog)).performClick()
        ui.onNode(hasSetTextAction()).performTextInput("DLR-008")
        ui.onNodeWithText("Shaymin").performClick()
        fun tap(id: Int) {
            awaitText(id)
            val button = ui.onNodeWithText(label(id))
            ui.waitUntil(10000) { runCatching { button.assertIsEnabled() }.isSuccess }
            button.performScrollTo().performClick()
        }
        fun edit(id: Int, note: String) {
            tap(id)
            ui.onNode(hasSetTextAction()).performTextReplacement(note)
            ui.onNodeWithText(label(R.string.save_changes)).performClick()
            ui.waitUntil(10000) { ui.onAllNodesWithText(note).fetchSemanticsNodes().size == 1 }
        }
        tap(R.string.add_wishlist)
        edit(R.string.wishlist_note, "Find foil")
        tap(R.string.add_collection)
        awaitText(R.string.collection_note)
        ui.onNodeWithText("Find foil").assertExists()
        edit(R.string.collection_note, "Binder 2")
        tap(R.string.collection_note)
        ui.onNode(hasSetTextAction()).performTextReplacement("Discard")
        ui.onNodeWithText(label(R.string.cancel)).performClick()
        ui.onNodeWithText("Binder 2").assertExists()
        tap(R.string.remove_collection)
        awaitText(R.string.add_wishlist)
        ui.onNodeWithText("Binder 2").assertDoesNotExist()
    }

    @Test
    fun appearanceSwitchUpdatesProfileAndKeepsDestination() {
        openDemo()
        ui.onNodeWithText(label(R.string.profile)).performClick()
        val toggle = ui.onNodeWithText(label(R.string.dark_mode))
        toggle.performScrollTo()
        val dark = ui.onAllNodesWithText(label(R.string.dark_palette)).fetchSemanticsNodes().isNotEmpty()
        toggle.performClick()
        ui.onNodeWithText(label(if (dark) R.string.light_palette else R.string.dark_palette)).assertExists()
        toggle.performClick()
        ui.onNodeWithText(label(if (dark) R.string.dark_palette else R.string.light_palette)).assertExists()
    }
}
