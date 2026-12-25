package com.example.cardfolio.data.repository

import android.content.Context
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

/** Order is newest first. Never reuse another collector's cache. */
class CardListRepository(context: Context, accountId: Long) {
    private val prefs = context.getSharedPreferences("binder_$accountId", Context.MODE_PRIVATE)
    private val file = AtomicFile(File(context.noBackupFilesDir, "binder_$accountId.json"))

    init {
        if (accountId == 0L && !prefs.contains("owned")) {
            save(setOf("LOR-TG5", "SVI-244", "DLR-120", "LOR-186", "SVI-198",
                "DLR-001", "LOR-TG3", "SVI-230", "DLR-012", "LOR-001"), setOf("DLR-140", "DLR-025"))
        }
    }

    data class Snapshot(val first: Set<String>, val second: Set<String>, val notes: Map<String, String>)

    @Synchronized
    fun load(): Snapshot {
        fun notes(obj: JSONObject?) = obj?.keys()?.asSequence()?.associateWith { obj.getString(it) }.orEmpty()
        fun ids(rows: JSONArray) = (0 until rows.length()).map { rows.getString(it) }.toSet()
        return runCatching {
            val json = JSONObject(file.readFully().decodeToString())
            Snapshot(ids(json.getJSONArray("owned")), ids(json.getJSONArray("wanted")), notes(json.optJSONObject("notes")))
        }.getOrElse {
            fun legacy(key: String) = runCatching {
                ids(JSONArray(prefs.getString(key, "[]") ?: "[]"))
            }.getOrDefault(emptySet())
            val owned = legacy("owned")
            val wanted = legacy("wanted") - owned
            val restored = runCatching { notes(JSONObject(prefs.getString("notes", "{}") ?: "{}")) }
                .getOrDefault(emptyMap())
            save(owned, wanted, restored)
            Snapshot(owned, wanted, restored)
        }
    }

    @Synchronized
    fun save(owned: Set<String>, wanted: Set<String>, notes: Map<String, String> = emptyMap()) {
        val memo = JSONObject(notes)
        val cards = JSONArray(owned)
        val wishes = JSONArray(wanted - owned)
        prefs.edit().putString("owned", cards.toString())
            .putString("wanted", wishes.toString()).putString("notes", memo.toString()).apply()
        val data = JSONObject().put("owned", cards).put("wanted", wishes).put("notes", memo)
        try {
            val stream = file.startWrite()
            try {
                stream.write(data.toString().encodeToByteArray())
                file.finishWrite(stream)
            } catch (error: IOException) {
                file.failWrite(stream)
                throw error
            }
        } catch (error: IOException) {
            // Read the preferences copy instead of an outdated snapshot.
            file.delete()
        }
    }
}
