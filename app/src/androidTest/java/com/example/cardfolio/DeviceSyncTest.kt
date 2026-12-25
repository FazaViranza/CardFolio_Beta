package com.example.cardfolio

import android.app.Application
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cardfolio.data.remote.*
import com.example.cardfolio.viewmodel.CardfolioViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class DeviceSyncTest {
    @Test fun exchangeChanges() {
        val args = InstrumentationRegistry.getArguments()
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
        assumeTrue(app.packageName.endsWith(".syncprobe") && args.containsKey("phase"))
        val trial = requireNotNull(args.getString("trial"))
        val phase = args.getString("phase")
        val store = TokenStore(app)
        val api = ApiClient.create(store)
        val vm = CardfolioViewModel(app)
        runBlocking {
            val request = AuthRequest("Device test", "$trial@example.org", trial)
            val session = if (phase == "A1") api.register(request) else api.login(request)
            store.save(session.accessToken, session.refreshToken)
            suspend fun step(action: () -> Unit) {
                withContext(Dispatchers.Main) { action() }
                val state = withTimeout(90000) { vm.state.first { !it.busy } }
                assertNull(state.error)
                assertEquals(5447, state.cards.size)
            }
            val id = "DLR-008"
            try {
                step { vm.open(session.user.id) }
                step { vm.sync() }
                when (phase) {
                    "A1" -> {
                        step { vm.addToWishlist(id) }
                        step { vm.updateNote(id, "From A") }
                    }
                    "B1" -> {
                        assertTrue(id in vm.state.value.wanted)
                        assertEquals("From A", vm.state.value.notes[id])
                        step { vm.addToCollection(id) }
                        step { vm.updateNote(id, "From B") }
                    }
                    "A2" -> {
                        assertTrue(id in vm.state.value.owned)
                        assertFalse(id in vm.state.value.wanted)
                        assertEquals("From B", vm.state.value.notes[id])
                        step { vm.removeFromCollection(id) }
                    }
                    "B2" -> {
                        assertFalse(id in vm.state.value.owned || id in vm.state.value.wanted)
                        assertNull(vm.state.value.notes[id])
                    }
                    else -> error("Unknown test phase")
                }
            } finally {
                vm.close()
                store.clear()
                api.logout(LogoutRequest(session.refreshToken))
            }
        }
    }
}
