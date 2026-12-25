package com.example.cardfolio

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.Assume.assumeTrue

class AdminFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun manageTemporaryCatalog() {
        val args = InstrumentationRegistry.getArguments()
        assumeTrue(BuildConfig.CARDFOLIO_API_BASE_URL == "http://127.0.0.1:14613/" && args.containsKey("trial"))
        val trial = requireNotNull(args.getString("trial"))
        val code = "QA" + trial.take(6)
        fun text(id: Int) = ui.activity.getString(id)
        fun waitFor(value: String) = ui.waitUntil(30000) {
            ui.onAllNodesWithText(value).fetchSemanticsNodes().isNotEmpty()
        }
        fun tap(id: Int, scroll: Boolean = false) {
            val node = ui.onNode(hasText(text(id)) and hasClickAction())
            ui.waitUntil(30000) { runCatching { node.assertIsEnabled() }.isSuccess }
            if (scroll) node.performScrollTo()
            node.performClick()
        }
        fun fill(i: Int, value: String) {
            ui.onAllNodes(hasSetTextAction())[i].performScrollTo().performTextReplacement(value)
        }
        fun search(value: String) {
            ui.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextReplacement(value)
        }
        try {
            waitFor(text(R.string.sign_in))
            fill(0, trial + "@example.org")
            fill(1, trial)
            tap(R.string.sign_in, true)
            tap(R.string.profile)
            tap(R.string.manage_sets, true)
            tap(R.string.manage_add)
            fill(0,code)
            fill(1,"Test expansion")
            tap(R.string.save_changes)
            waitFor(text(R.string.manage_add))
            search(code)
            tap(R.string.manage_edit)
            fill(0,"Renamed expansion")
            tap(R.string.save_changes)
            waitFor("Renamed expansion")
            tap(R.string.manage_close)
            tap(R.string.manage_cards,true)
            tap(R.string.manage_add)
            fill(0,code+"-1")
            fill(1,"Trial card")
            tap(R.string.manage_choose,true)
            ui.onNodeWithText(code+" · Renamed expansion").performScrollTo().performClick()
            fill(2,"1")
            fill(3,"Trainer")
            fill(4,"Water")
            fill(5,"Common")
            tap(R.string.save_changes)
            waitFor(text(R.string.manage_add))
            search(code)
            tap(R.string.manage_edit)
            fill(0,"Renamed card")
            tap(R.string.save_changes)
            waitFor("Renamed card")
            tap(R.string.manage_delete)
            tap(R.string.manage_delete)
            waitFor(text(R.string.manage_empty))
            tap(R.string.manage_close)
            tap(R.string.manage_sets,true)
            search(code)
            tap(R.string.manage_delete)
            tap(R.string.manage_delete)
            waitFor(text(R.string.manage_empty))
        } finally {
            com.example.cardfolio.data.remote.TokenStore(ui.activity.application).clear()
        }
    }
}
