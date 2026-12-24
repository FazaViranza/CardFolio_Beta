package com.example.cardfolio_beta.view.screens.profile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.cardfolio_beta.ui.theme.*
import com.example.cardfolio_beta.view.components.*
import com.example.cardfolio_beta.viewmodel.*

@Composable
fun ProfileScreen(
    state: AuthUiState,
    binder: BinderState,
    explore: (String) -> Unit,
    onSave: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier,
) {
    val user = state.user ?: return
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
        modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Pearl(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(user.name, Modifier.size(74.dp))
                Spacer(Modifier.height(8.dp))
                Text(user.name, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text(user.email, color = Slate, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Tag(if (user.id == 0L) "Demo · Saved on device" else user.role.uppercase())
                user.createdAt?.let {
                    Text("Member since ${it.take(10)}", color = Slate, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(2.dp).background(Prism))
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf(
                        "Cards" to binder.owned.size,
                        "Sets" to progress.count { it.second > 0 },
                        "Wishlist" to binder.wanted.size,
                    )
                    .forEach { (label, value) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$value",
                                fontWeight = FontWeight.Bold,
                                color = Ink,
                                fontSize = 20.sp,
                            )
                            Text(label, color = Slate, fontSize = 13.sp)
                        }
                    }
            }
        }
        Pearl(Modifier.fillMaxWidth()) {
            Text("Set progress", fontSize = 18.sp, color = Ink, fontWeight = FontWeight.Bold)
            for ((title, n, total) in if (showAll) progress else progress.take(3)) {
                Column(
                    Modifier.fillMaxWidth().clickable { explore(title) }.padding(vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(title, Modifier.weight(1f), color = Ink, fontSize = 14.sp)
                        Text("$n / $total  ›", color = Tide, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(6.dp))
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
                    Text(if (showAll) "Show less" else "View all ${progress.size} sets")
                }
        }
        Pearl(Modifier.fillMaxWidth()) {
            Text("Edit profile", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                name,
                { name = it },
                Modifier.fillMaxWidth(),
                label = { Text("Display name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                isError = name.trim().length !in 2..60,
            )
            state.message?.let { Text(it, color = Tide, fontSize = 13.sp) }
            state.error?.let { Text(it, color = Berry, fontSize = 13.sp) }
            Spacer(Modifier.height(12.dp))
            Action(
                if (state.loading) "Saving…" else "Save changes",
                { onSave(name.trim()) },
                !state.loading && name.trim().length in 2..60 && name.trim() != user.name,
            )
        }
        TextButton(
            onClick = { confirm = true },
            enabled = !state.loading,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text("Sign out", color = Berry)
        }
    }
    if (confirm)
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Sign out of CardFolio?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm = false
                        onLogout()
                    }
                ) {
                    Text("Sign out", color = Berry)
                }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } },
        )
}
