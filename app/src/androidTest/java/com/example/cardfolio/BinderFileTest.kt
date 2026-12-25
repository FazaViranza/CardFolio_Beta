package com.example.cardfolio

import androidx.test.platform.app.InstrumentationRegistry
import com.example.cardfolio.data.repository.CardListRepository
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class BinderFileTest {
    @Test fun migrateReopenAndRecoverPerAccount() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val id = -System.nanoTime()
        val prefs = context.getSharedPreferences("binder_$id", 0)
        val file = File(context.noBackupFilesDir, "binder_$id.json")
        prefs.edit().putString("owned", """["old"]""").commit()
        fun reopen() = CardListRepository(context, id).load()
        assertEquals(setOf("old"), reopen().first)
        assertTrue(file.exists())
        CardListRepository(context, id).save(linkedSetOf("b", "a"), setOf("b", "c"))
        prefs.edit().clear().commit()
        assertEquals(listOf("b", "a"), reopen().first.toList())
        assertEquals(setOf("c"), reopen().second)
        assertTrue(CardListRepository(context, id - 1).load().first.isEmpty())
        CardListRepository(context, id).save(setOf("d"), emptySet(), mapOf("d" to "signed"))
        assertEquals("signed", reopen().notes["d"])
        assertTrue(CardListRepository(context, id - 1).load().notes.isEmpty())
        file.writeText("{")
        assertEquals(setOf("d"), reopen().first)
        assertEquals("signed", reopen().notes["d"])
    }
}
