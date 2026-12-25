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

@Composable
internal fun SavedFilters(account: Long, query: String, expansion: String, type: String,
    rarity: String, status: String, sort: String, apply: (Preset) -> Unit) {
    val model: FilterViewModel = viewModel(key = "filters-$account")
    var open by remember { mutableStateOf(false) }
    FilterChip(selected = open, onClick = { model.open(account); open = true },
        label = { Text(stringResource(R.string.saved_filters)) })
    if (!open) return
    var search by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Preset?>(null) }
    var deleting by remember { mutableStateOf(false) }
    val current = remember { Preset("", query, expansion, type, rarity, status, sort) }
    val item = editing
    var name by remember(item) { mutableStateOf(item?.name.orEmpty()) }
    var replace by remember(item) { mutableStateOf(false) }
    val close = {
        if (!model.busy) {
            if (item == null) open = false else editing = null
            model.error = 0
            deleting = false
        }
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.saved_filters)) },
        text = {
            Column {
                if (model.busy) LinearProgressIndicator()
                if (model.error != 0) Text(stringResource(model.error), color = MaterialTheme.colorScheme.error)
                if (item == null) {
                    if (model.error != 0) {
                        TextButton(onClick = { model.open(account) }) { Text(stringResource(R.string.manage_retry)) }
                    } else {
                        OutlinedTextField(search, { search = it }, singleLine = true,
                            label = { Text(stringResource(R.string.manage_search)) })
                        TextButton(enabled = !model.busy, onClick = { editing = current }) {
                            Text(stringResource(R.string.save_filter))
                        }
                        val matches = model.rows.filter { it.name.contains(search.trim(), true) }
                        if (matches.isEmpty() && !model.busy) Text(stringResource(R.string.manage_empty))
                        LazyColumn(Modifier.weight(1f, fill = false)) {
                            items(matches, key = { it.id }) { row ->
                                Text(row.name, style = MaterialTheme.typography.titleMedium)
                                Text(listOf(row.query, row.expansion, row.type, row.rarity, row.status, row.sort)
                                    .filter { it.isNotBlank() }.joinToString(" · "))
                                Row(Modifier.horizontalScroll(rememberScrollState())) {
                                    TextButton(onClick = { apply(row); open = false }) { Text(stringResource(R.string.manage_apply)) }
                                    TextButton(onClick = { editing = row }) { Text(stringResource(R.string.manage_edit)) }
                                    TextButton(onClick = { deleting = true; editing = row }) { Text(stringResource(R.string.manage_delete)) }
                                }
                                HorizontalDivider()
                            }
                        }
                    }
                } else if (deleting) Text(stringResource(R.string.manage_confirm, item.name))
                else {
                    OutlinedTextField(name, { if (it.length <= 60) name = it }, singleLine = true,
                        label = { Text(stringResource(R.string.filter_title)) })
                    if (item != current) Row {
                        Checkbox(checked = replace, onCheckedChange = { replace = it })
                        Text(stringResource(R.string.replace_filter))
                    }
                    val shown = if (replace) current else item
                    Text(listOf(shown.query, shown.expansion, shown.type, shown.rarity, shown.status, shown.sort)
                        .filter { it.isNotBlank() }.joinToString(" · "))
                }
            }
        },
        confirmButton = {
            if (item != null) TextButton(enabled = !model.busy && name.isNotBlank(), onClick = {
                val row = (if (replace) current else item).copy(name = name.trim(), id = item.id)
                model.change(row, deleting) { editing = null; deleting = false }
            }) { Text(stringResource(if (deleting) R.string.manage_delete else R.string.save_changes)) }
        },
        dismissButton = {
            TextButton(enabled = !model.busy, onClick = close) {
                Text(stringResource(if (item == null) R.string.manage_close else R.string.cancel))
            }
        },
    )
}
