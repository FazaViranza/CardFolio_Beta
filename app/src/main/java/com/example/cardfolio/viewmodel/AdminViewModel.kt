package com.example.cardfolio.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardfolio.R
import com.example.cardfolio.data.remote.*
import kotlinx.coroutines.*
import retrofit2.HttpException

class AdminViewModel(app: Application) : AndroidViewModel(app) {
    private val api by lazy { ApiClient.create(TokenStore(getApplication<Application>())) }
    var sets by mutableStateOf(emptyList<Expansion>())
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableIntStateOf(0)
    fun load() = execute { sets = api.expansions() }

    fun submit(cards: Boolean, existing: String?, delete: Boolean, fields: Map<String,String>,
        done: () -> Unit) = execute {
        val route = if (cards) "cards" else "expansions"
        if (delete) api.deleteRecord(route, requireNotNull(existing))
        else {
            val body = fields.mapValues<String,String,Any> { it.value.trim() }.toMutableMap()
            if (cards) {
                body["cardNumber"] = fields.getValue("cardNumber").toIntOrNull() ?: -1
                body["types"] = fields.getValue("types").split(",").map { it.trim() }.filter { it.isNotEmpty() }
            }
            if (existing == null) api.createRecord(route, body) else api.editRecord(route, existing, body)
        }
        done()
        sets = api.expansions()
    }

    private fun execute(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = 0
        viewModelScope.launch {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                error = when ((e as? HttpException)?.code()) {
                    409 -> R.string.manage_conflict
                    400, 404 -> R.string.manage_invalid
                    401 -> R.string.session_expired
                    else -> R.string.manage_failed
                }
            } finally { busy = false }
        }
    }
}
