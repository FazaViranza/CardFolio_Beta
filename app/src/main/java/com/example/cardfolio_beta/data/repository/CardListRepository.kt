package com.example.cardfolio_beta.data.repository

import android.content.Context
import org.json.JSONArray

/** Order is newest first. Never reuse another collector's cache. */
class CardListRepository(context: Context, accountId: Long) {
    private val prefs = context.getSharedPreferences("binder_$accountId", Context.MODE_PRIVATE)
    init {
        if (accountId == 0L && !prefs.contains("owned")) {
            save(setOf("LOR-TG5", "SVI-244", "DLR-120", "LOR-186", "SVI-198",
                "DLR-001", "LOR-TG3", "SVI-230", "DLR-012", "LOR-001"), setOf("DLR-140", "DLR-025"))
        }
    }

    private fun read(key: String): Set<String> {
        val rows = JSONArray(prefs.getString(key, "[]") ?: "[]")
        return (0 until rows.length()).map { rows.getString(it) }.toSet()
    }

    fun collection() = read("owned")
    fun wishlist() = read("wanted")
    fun save(owned: Set<String>, wanted: Set<String>) {
        prefs.edit().putString("owned", JSONArray(owned).toString())
            .putString("wanted", JSONArray(wanted).toString()).apply()
    }
}
