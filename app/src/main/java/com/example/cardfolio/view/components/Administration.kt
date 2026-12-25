package com.example.cardfolio.view.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cardfolio.R
import com.example.cardfolio.viewmodel.*

private val cardLabels = linkedMapOf(
    "id" to R.string.manage_id, "name" to R.string.manage_name,
    "expansionCode" to R.string.manage_code, "cardNumber" to R.string.manage_number,
    "category" to R.string.group_category, "types" to R.string.manage_types,
    "rarity" to R.string.rarity, "imageUrl" to R.string.manage_url,
)
private val setLabels = linkedMapOf("code" to R.string.manage_code, "name" to R.string.manage_name)

@Composable
fun Administration(account: Long, binder: BinderState, refresh: () -> Unit) {
    val model: AdminViewModel = viewModel(key = "admin-$account")
    var mode by remember { mutableStateOf<Boolean?>(null) }
    for (cards in listOf(true, false)) {
        OutlinedButton(enabled = !binder.busy && !model.busy, modifier = Modifier.fillMaxWidth(),
            onClick = { mode = cards; model.load() }) {
            Text(stringResource(if (cards) R.string.manage_cards else R.string.manage_sets))
        }
    }
    val cards = mode ?: return
    val labels = if (cards) cardLabels else setLabels
    var search by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf<Map<String,String>?>(null) }
    var original by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf(false) }
    val fields = draft
    val cancel = {
        if (!model.busy) {
            model.error = 0
            if (fields == null) mode = null
            draft = null
            original = null
            deleting = false
        }
    }
    val title = if (cards) R.string.manage_cards else R.string.manage_sets
    AlertDialog(
        onDismissRequest = cancel,
        title = { Text(stringResource(title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6))) {
                if (model.busy || binder.busy) LinearProgressIndicator()
                if (model.error != 0) Text(stringResource(model.error), color = MaterialTheme.colorScheme.error)
                if (fields == null) {
                    OutlinedTextField(search, { search = it }, singleLine = true,
                        label = { Text(stringResource(R.string.manage_search)) })
                    val q = search.trim()
                    val matches = remember(q, binder.cards, model.sets, cards) {
                        if (cards) binder.cards.filter { it.name.contains(q,true) || it.id.contains(q,true) }
                            .map { it.id to it.name }
                        else model.sets.filter { it.name.contains(q,true) || it.code.contains(q,true) }
                            .map { it.code to it.name }
                    }
                    if (matches.isEmpty() && !model.busy) Text(stringResource(R.string.manage_empty))
                    LazyColumn(Modifier.weight(1f, fill = false)) {
                        items(matches, key = { it.first }) { (id,name) ->
                            fun select(remove: Boolean) {
                                original = id
                                deleting = remove
                                draft = if (!cards) mapOf("code" to id, "name" to name)
                                else binder.cards.first { it.id == id }.let {
                                    mapOf("id" to id, "name" to name, "expansionCode" to it.expansionCode,
                                        "cardNumber" to it.cardNumber.toString(), "category" to it.category,
                                        "types" to it.types.joinToString(", "), "rarity" to it.rarity,
                                        "imageUrl" to it.imageUrl.orEmpty())
                                }
                            }
                            Text(name, style = MaterialTheme.typography.titleMedium)
                            Text(id)
                            val count = model.sets.find { it.code == id }?.total ?: 0
                            if (!cards) Text(stringResource(R.string.manage_count, count))
                            Row {
                                TextButton(enabled = !model.busy && !binder.busy, onClick = { select(false) }) {
                                    Text(stringResource(R.string.manage_edit))
                                }
                                TextButton(enabled = !model.busy && !binder.busy && (cards || count == 0),
                                    onClick = { select(true) }) { Text(stringResource(R.string.manage_delete)) }
                            }
                            HorizontalDivider()
                        }
                    }
                } else if (deleting) Text(stringResource(R.string.manage_confirm, fields.getValue("name")))
                else Column(Modifier.verticalScroll(rememberScrollState())) {
                    labels.forEach { (key, label) ->
                        if (key == "expansionCode") {
                            var show by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(onClick = { show = true }) {
                                    Text(fields.getValue(key).ifBlank { stringResource(R.string.manage_choose) })
                                }
                                DropdownMenu(expanded = show, onDismissRequest = { show = false }) {
                                    model.sets.forEach { set ->
                                        DropdownMenuItem(text = { Text(set.code + " · " + set.name) },
                                            onClick = { draft = fields + (key to set.code); show = false })
                                    }
                                }
                            }
                        } else OutlinedTextField(fields.getValue(key), { draft = fields + (key to it) },
                            singleLine = true, label = { Text(stringResource(label)) },
                            enabled = !model.busy && (original == null || key !in listOf("id","code")))
                    }
                }
            }
        },
        confirmButton = {
            if (fields == null) TextButton(enabled = !model.busy && !binder.busy, onClick = {
                if (model.error != 0) model.load() else draft = labels.keys.associateWith { "" }
            }) { Text(stringResource(if (model.error == 0) R.string.manage_add else R.string.manage_retry)) }
            else TextButton(enabled = !model.busy && !binder.busy && (deleting || fields.all { (key,v) ->
                key in listOf("types","imageUrl") || v.isNotBlank()
            }), onClick = {
                model.submit(cards, original, deleting, fields) {
                    draft = null
                    original = null
                    deleting = false
                    refresh()
                }
            }) { Text(stringResource(if (deleting) R.string.manage_delete else R.string.save_changes)) }
        },
        dismissButton = {
            TextButton(onClick = cancel, enabled = !model.busy) {
                Text(stringResource(if (fields == null) R.string.manage_close else R.string.cancel))
            }
        },
    )
}
