package com.example.cardfolio.view.screens.profile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.cardfolio.R
import com.example.cardfolio.ui.theme.*
import com.example.cardfolio.view.components.*
import com.example.cardfolio.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    refresh: () -> Unit,
    state: AuthUiState,
    binder: BinderState,
    explore: (String) -> Unit,
    onSave: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier,
    dark: Boolean,
    onThemeChange: (Boolean) -> Unit,
) {
    val user = state.user ?: return
    var editing by rememberSaveable(user.id, user.name) { mutableStateOf(false) }
    var name by rememberSaveable(user.name) { mutableStateOf(user.name) }
    var confirm by remember { mutableStateOf(false) }
    var showAll by rememberSaveable { mutableStateOf(false) }
    val progress =
        remember(binder.cards, binder.owned) {
            binder.cards
                .groupBy { it.expansionName }
                .map { (title, cards) ->
                    Triple(title, cards.count { it.id in binder.owned }, cards.size)
                }
                .sortedByDescending { it.second.toFloat() / it.third }
        }
    Column(
        modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = dimensionResource(R.dimen.screen_margin),
                vertical = dimensionResource(R.dimen.space_18),
            ),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_16)),
    ) {
        Pearl(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(user.name, Modifier.size(dimensionResource(R.dimen.avatar_profile)))
                Spacer(Modifier.height(dimensionResource(R.dimen.space_8)))
                Text(
                    user.name,
                    fontSize = textDimension(R.dimen.text_detail),
                    fontWeight = FontWeight.ExtraBold,
                    color = Ink,
                )
                Text(user.email, color = Slate, fontSize = textDimension(R.dimen.text_body))
                Spacer(Modifier.height(dimensionResource(R.dimen.space_8)))
                Tag(
                    if (user.id == 0L) stringResource(R.string.demo_profile)
                    else user.role.uppercase()
                )
                user.createdAt?.let {
                    Text(
                        stringResource(R.string.member_since, it.take(10)),
                        color = Slate,
                        fontSize = textDimension(R.dimen.text_caption),
                    )
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.space_12)))
                OutlinedButton(
                    onClick = {
                        name = user.name
                        editing = true
                    },
                    enabled = !state.loading,
                ) {
                    Text(stringResource(R.string.edit_profile))
                }
                state.message?.let {
                    Text(
                        stringResource(it),
                        color = Tide,
                        fontSize = textDimension(R.dimen.text_caption),
                    )
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.space_16)))
            Box(
                Modifier.fillMaxWidth().height(dimensionResource(R.dimen.space_2)).background(Prism)
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_14)))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf(
                        stringResource(R.string.cards) to binder.owned.size,
                        stringResource(R.string.sets) to progress.count { it.second > 0 },
                        stringResource(R.string.wishlist) to binder.wanted.size,
                    )
                    .forEach { (label, value) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                stringResource(R.string.count, value),
                                fontWeight = FontWeight.Bold,
                                color = Ink,
                                fontSize = textDimension(R.dimen.text_stat),
                            )
                            Text(
                                label,
                                color = Slate,
                                fontSize = textDimension(R.dimen.text_secondary),
                            )
                        }
                    }
            }
        }
        Pearl(Modifier.fillMaxWidth()) {
            Text(
                stringResource(R.string.appearance),
                fontSize = textDimension(R.dimen.text_section),
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Row(
                Modifier.fillMaxWidth()
                    .toggleable(value = dark, role = Role.Switch, onValueChange = onThemeChange)
                    .padding(vertical = dimensionResource(R.dimen.space_8)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.dark_mode),
                        color = Ink,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(if (dark) R.string.dark_palette else R.string.light_palette),
                        color = Slate,
                        fontSize = textDimension(R.dimen.text_secondary),
                    )
                }
                Switch(checked = dark, onCheckedChange = null)
            }
        }
        Pearl(Modifier.fillMaxWidth()) {
            Text(
                stringResource(R.string.set_progress),
                fontSize = textDimension(R.dimen.text_section),
                color = Ink,
                fontWeight = FontWeight.Bold,
            )
            for ((title, n, total) in if (showAll) progress else progress.take(3)) {
                Column(
                    Modifier.fillMaxWidth()
                        .clickable { explore(title) }
                        .padding(vertical = dimensionResource(R.dimen.space_10))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            title,
                            Modifier.weight(1f),
                            color = Ink,
                            fontSize = textDimension(R.dimen.text_body),
                        )
                        Text(
                            stringResource(R.string.set_count, n, total),
                            color = Tide,
                            fontSize = textDimension(R.dimen.text_secondary),
                        )
                    }
                    Spacer(Modifier.height(dimensionResource(R.dimen.space_6)))
                    LinearProgressIndicator(
                        progress = { n.toFloat() / total },
                        modifier = Modifier.fillMaxWidth(),
                        color = Lagoon,
                        trackColor = Ice,
                    )
                }
            }
            if (progress.size > 3)
                TextButton(onClick = { showAll = !showAll }) {
                    Text(
                        if (showAll) stringResource(R.string.show_less)
                        else pluralStringResource(R.plurals.show_sets, progress.size, progress.size)
                    )
                }
        }
        if (user.id != 0L) {
            OutlinedButton(onClick = refresh, enabled = !binder.busy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.sync))
            }
        }
        if (user.id != 0L && user.role == "admin") {
            Administration(user.id, binder, refresh)
        }
        TextButton(
            onClick = { confirm = true },
            enabled = !state.loading,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(stringResource(R.string.sign_out), color = Berry)
        }
    }
    if (editing) {
        val trimmed = name.trim()
        val valid = trimmed.length in 2..60
        ModalBottomSheet(
            onDismissRequest = { if (!state.loading) editing = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimensionResource(R.dimen.screen_margin)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_16)),
            ) {
                Text(
                    stringResource(R.string.edit_name),
                    fontSize = textDimension(R.dimen.text_section),
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                )
                Avatar(
                    trimmed.ifEmpty { user.name },
                    Modifier.size(dimensionResource(R.dimen.avatar_profile)),
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.loading,
                    label = { Text(stringResource(R.string.display_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_16)),
                    isError = !valid,
                    supportingText = {
                        Row(Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.name_hint), Modifier.weight(1f))
                            Text(stringResource(R.string.name_counter, trimmed.length))
                        }
                    },
                    trailingIcon = {
                        if (name.isNotEmpty()) {
                            TextButton(onClick = { name = "" }, enabled = !state.loading) {
                                Text(stringResource(R.string.clear))
                            }
                        }
                    },
                )
                state.error?.let {
                    Text(
                        stringResource(it),
                        color = Berry,
                        fontSize = textDimension(R.dimen.text_secondary),
                    )
                }
                Action(
                    if (state.loading) stringResource(R.string.saving)
                    else stringResource(R.string.save_changes),
                    { onSave(trimmed) },
                    !state.loading && valid && trimmed != user.name,
                )
                TextButton(onClick = { editing = false }, enabled = !state.loading) {
                    Text(stringResource(R.string.cancel))
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.space_8)))
            }
        }
    }
    if (confirm)
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.confirm_logout)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm = false
                        onLogout()
                    }
                ) {
                    Text(stringResource(R.string.sign_out), color = Berry)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
}
