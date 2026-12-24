package com.example.cardfolio_beta.view.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.example.cardfolio_beta.R
import com.example.cardfolio_beta.data.catalog.matchingCards
import com.example.cardfolio_beta.data.model.*
import com.example.cardfolio_beta.ui.theme.*
import com.example.cardfolio_beta.viewmodel.BinderState

enum class Shelf {
    Catalog,
    Collection,
    Wishlist,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedCardList(
    shelf: Shelf,
    state: BinderState,
    open: (String) -> Unit,
    explore: () -> Unit,
    modifier: Modifier,
    initialSet: String = "All",
) {
    val catalog = shelf == Shelf.Catalog
    val collection = shelf == Shelf.Collection
    val ids = if (collection) state.owned else state.wanted
    val cards =
        remember(state.cards, ids, shelf) {
            if (catalog) state.cards
            else {
                val index = state.cards.associateBy { it.id }
                ids.mapNotNull { index[it] }
            }
        }
    var search by rememberSaveable { mutableStateOf("") }
    var set by rememberSaveable { mutableStateOf(initialSet) }
    var type by rememberSaveable { mutableStateOf("All") }
    var rarity by rememberSaveable { mutableStateOf("All") }
    var status by rememberSaveable { mutableStateOf("All") }
    var sort by rememberSaveable { mutableStateOf("Default") }
    var filters by remember { mutableStateOf(false) }
    val active =
        listOf(set, type, rarity, status).count { it != "All" } + if (sort == "Default") 0 else 1
    val reset = {
        set = "All"
        type = "All"
        rarity = "All"
        status = "All"
        sort = "Default"
        search = ""
    }
    val visible =
        remember(cards, search, set, type, rarity, status, sort, state.owned, state.wanted) {
            val results =
                cards.matchingCards(search, set, type, rarity).filter {
                    when (status) {
                        "Collected" -> it.id in state.owned
                        "Missing" -> it.id !in state.owned
                        "On wishlist" -> it.id in state.wanted
                        else -> true
                    }
                }
            when (sort) {
                "Name" -> results.sortedBy { it.name }
                "Set number" ->
                    results.sortedWith(
                        compareBy({ it.expansionName }, { it.expansionCode }, { it.cardNumber })
                    )
                else -> results
            }
        }
    // A new query starts at the top. Coming back from detail restores the same row.
    val grid =
        rememberSaveable(search, set, type, rarity, status, sort, saver = LazyGridState.Saver) {
            LazyGridState()
        }
    val cols = if (collection) 5 else 3
    Column(modifier.fillMaxSize().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                shelf.name,
                Modifier.weight(1f),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Tag("${visible.size} cards")
            TextButton(onClick = { filters = true }) {
                Text(if (active == 0) "Filters" else "Filters ($active)")
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            shape = CircleShape,
            leadingIcon = { Icon(painterResource(R.drawable.nav_catalog), null) },
            placeholder = { Text("Name, set or card number", fontSize = 14.sp) },
            trailingIcon = {
                if (search.isNotEmpty()) TextButton(onClick = { search = "" }) { Text("Clear") }
            },
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Frost,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color.White,
                ),
        )
        if (active > 0)
            Row(
                Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    listOf(set, type, rarity, status, sort)
                        .filter { it != "All" && it != "Default" }
                        .joinToString(" · "),
                    Modifier.weight(1f),
                    fontSize = 13.sp,
                    color = Tide,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                TextButton(onClick = reset) { Text("Reset") }
            }
        if (visible.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (cards.isEmpty()) "Your ${shelf.name.lowercase()} is empty"
                    else "No matching cards",
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    fontSize = 18.sp,
                )
                Spacer(Modifier.height(14.dp))
                if (cards.isEmpty() && !catalog) Action("Explore catalog", explore)
                else Action("Clear search and filters", reset)
            }
        } else
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                state = grid,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (collection) 8.dp else 14.dp),
                horizontalArrangement = Arrangement.spacedBy(if (collection) 5.dp else 9.dp),
            ) {
                items(visible, key = { it.id }) { card ->
                    Column(
                        Modifier.clickable { open(card.id) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box {
                            Mini(card, Modifier.fillMaxWidth())
                            if (!collection && card.id in state.owned)
                                Text(
                                    "✓",
                                    Modifier.align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .background(Tide, CircleShape)
                                        .padding(horizontal = 6.dp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            if (shelf != Shelf.Wishlist && card.id in state.wanted)
                                Icon(
                                    painterResource(R.drawable.nav_wishlist),
                                    "On wishlist",
                                    Modifier.align(Alignment.TopStart)
                                        .padding(3.dp)
                                        .background(Color.White, CircleShape)
                                        .padding(3.dp)
                                        .size(14.dp),
                                    tint = Berry,
                                )
                        }
                        if (!collection)
                            Text(
                                card.name,
                                Modifier.padding(top = 6.dp),
                                color = Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        Text(
                            card.codeLabel,
                            color = Slate,
                            fontSize = if (collection) 9.sp else 11.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
    }
    if (filters)
        ModalBottomSheet(
            onDismissRequest = { filters = false },
            containerColor = Color.White,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Filter & sort",
                        Modifier.weight(1f),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = reset) { Text("Reset all") }
                }
                val sets =
                    remember(state.cards) {
                        state.cards.map { it.expansionName }.distinct().sorted()
                    }
                val types =
                    remember(state.cards) {
                        state.cards.flatMap { it.types + it.category }.distinct().sorted()
                    }
                val rarities =
                    remember(state.cards) { state.cards.map { it.rarity }.distinct().sorted() }
                Choice("Expansion", set, listOf("All") + sets) { set = it }
                Choice("Type", type, listOf("All") + types) { type = it }
                Choice("Rarity", rarity, listOf("All") + rarities) { rarity = it }
                Choice(
                    "Status",
                    status,
                    listOf("All") +
                        (if (collection) emptyList() else listOf("Collected", "Missing")) +
                        (if (shelf == Shelf.Wishlist) emptyList() else listOf("On wishlist")),
                ) {
                    status = it
                }
                Choice("Sort by", sort, listOf("Default", "Name", "Set number")) { sort = it }
                Action("Show ${visible.size} cards", { filters = false })
                Spacer(Modifier.height(16.dp))
            }
        }
}

@Composable
private fun Choice(title: String, value: String, options: List<String>, choose: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Ice)
                .clickable { expanded = true }
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, color = Slate, fontSize = 13.sp)
            Spacer(Modifier.width(12.dp))
            Text(
                value,
                Modifier.weight(1f),
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
            Text("  ▾", color = Tide)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 330.dp),
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item, color = if (item == value) Tide else Ink) },
                    onClick = {
                        choose(item)
                        expanded = false
                    },
                )
            }
        }
    }
}
