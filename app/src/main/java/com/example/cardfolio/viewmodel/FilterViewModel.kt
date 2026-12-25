package com.example.cardfolio.viewmodel

import android.app.Application
import android.util.AtomicFile
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardfolio.R
import com.google.gson.Gson
import kotlinx.coroutines.*
import java.io.File
import java.util.UUID

data class Preset(val name: String, val query: String, val expansion: String, val type: String,
    val rarity: String, val status: String, val sort: String, val id: String = UUID.randomUUID().toString())

class FilterStore(dir: File, account: Long) {
    private val file = AtomicFile(File(dir, "filters_$account.json"))
    fun read(): List<Preset> = if (!file.baseFile.exists() && !File(file.baseFile.path + ".bak").exists()) emptyList()
        else Gson().fromJson(file.readFully().decodeToString(), Array<Preset>::class.java).toList()

    fun write(rows: List<Preset>) {
        val bytes = Gson().toJson(rows).encodeToByteArray()
        val out = file.startWrite()
        try {
            out.write(bytes)
            file.finishWrite(out)
        } catch (e: Exception) {
            file.failWrite(out)
            throw e
        }
    }
}

class FilterViewModel(app: Application) : AndroidViewModel(app) {
    var rows by mutableStateOf(emptyList<Preset>())
        private set
    var busy by mutableStateOf(false)
    var error by mutableIntStateOf(0)
    private var store: FilterStore? = null

    fun open(account: Long) {
        if (busy) return
        val source = FilterStore(getApplication<Application>().noBackupFilesDir, account)
        store = null
        rows = emptyList()
        run { rows = withContext(Dispatchers.IO) { source.read() }; store = source }
    }

    fun change(item: Preset, delete: Boolean, done: () -> Unit) {
        val source = store ?: return
        if (!delete && rows.any { it.id != item.id && it.name.equals(item.name, true) }) {
            error = R.string.filter_duplicate
            return
        }
        val next = rows.filterNot { it.id == item.id } + if (delete) emptyList() else listOf(item)
        run {
            withContext(Dispatchers.IO) { source.write(next) }
            rows = next
            done()
        }
    }

    private fun run(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = 0
        viewModelScope.launch {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = R.string.manage_failed }
            finally { busy = false }
        }
    }
}
