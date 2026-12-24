package com.example.cardfolio_beta.view.components

import androidx.annotation.StringRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.example.cardfolio_beta.R
import com.example.cardfolio_beta.data.catalog.ANY_FILTER
import com.example.cardfolio_beta.data.catalog.matchingCards
import com.example.cardfolio_beta.data.model.*
import com.example.cardfolio_beta.ui.theme.*
import com.example.cardfolio_beta.viewmodel.BinderState

enum class Shelf(@StringRes val title: Int, @StringRes val empty: Int) {
    Catalog(R.string.catalog, R.string.empty_catalog),
    Collection(R.string.collection, R.string.empty_collection),
    Wishlist(R.string.wishlist, R.string.empty_wishlist),
}

private enum class Option(@StringRes val label: Int) {
    All(R.string.filter_all),
    Collected(R.string.collected),
    Missing(R.string.missing),
    Wanted(R.string.on_wishlist),
    Default(R.string.sort_default),
    Name(R.string.sort_name),
    Number(R.string.sort_number),
}

@Composable
private fun optionLabel(item: Any): String =
    when (item) {
        is Option -> stringResource(item.label)
        ANY_FILTER -> stringResource(R.string.filter_all)
        else -> item.toString()
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedCardList(
    shelf: Shelf,
    state: BinderState,
    open: (String) -> Unit,
    explore: () -> Unit,
    modifier: Modifier,
    initialSet: String = ANY_FILTER,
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
    var type by rememberSaveable { mutableStateOf(ANY_FILTER) }
    var rarity by rememberSaveable { mutableStateOf(ANY_FILTER) }
    var status by rememberSaveable { mutableStateOf(Option.All) }
    var sort by rememberSaveable { mutableStateOf(Option.Default) }
    var filters by remember { mutableStateOf(false) }
    val active =
        listOf(set, type, rarity).count { it != ANY_FILTER } +
            (if (status == Option.All) 0 else 1) +
            if (sort == Option.Default) 0 else 1
    val reset = {
        set = ANY_FILTER
        type = ANY_FILTER
        rarity = ANY_FILTER
        status = Option.All
        sort = Option.Default
        search = ""
    }
    val visible =
        remember(cards, search, set, type, rarity, status, sort, state.owned, state.wanted) {
            val results =
                cards.matchingCards(search, set, type, rarity).filter {
                    when (status) {
                        Option.Collected -> it.id in state.owned
                        Option.Missing -> it.id !in state.owned
                        Option.Wanted -> it.id in state.wanted
                        else -> true
                    }
                }
            when (sort) {
                Option.Name -> results.sortedBy { it.name }
                Option.Number ->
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
    val cols =
        integerResource(if (collection) R.integer.collection_columns else R.integer.browse_columns)
    Column(modifier.fillMaxSize().imePadding()) {
        Row(
            Modifier.fillMaxWidth()
                .padding(
                    start = dimensionResource(R.dimen.space_16),
                    end = dimensionResource(R.dimen.space_12),
                    top = dimensionResource(R.dimen.space_12),
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(shelf.title),
                Modifier.weight(1f),
                fontSize = textDimension(R.dimen.text_title),
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Tag(pluralStringResource(R.plurals.card_count, visible.size, visible.size))
            TextButton(onClick = { filters = true }) {
                Text(
                    if (active == 0) stringResource(R.string.filters)
                    else stringResource(R.string.filter_count, active)
                )
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            singleLine = true,
            modifier =
                Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.space_12)),
            shape = CircleShape,
            leadingIcon = { Icon(painterResource(R.drawable.nav_catalog), null) },
            placeholder = {
                Text(
                    stringResource(R.string.search_hint),
                    fontSize = textDimension(R.dimen.text_body),
                )
            },
            trailingIcon = {
                if (search.isNotEmpty())
                    TextButton(onClick = { search = "" }) { Text(stringResource(R.string.clear)) }
            },
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Frost,
                    focusedContainerColor = colorResource(R.color.white),
                    unfocusedBorderColor = colorResource(R.color.white),
                ),
        )
        if (active > 0)
            Row(
                Modifier.padding(horizontal = dimensionResource(R.dimen.space_16)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    listOfNotNull(
                            set.takeUnless { it == ANY_FILTER },
                            type.takeUnless { it == ANY_FILTER },
                            rarity.takeUnless { it == ANY_FILTER },
                            if (status != Option.All) optionLabel(status) else null,
                            if (sort != Option.Default) optionLabel(sort) else null,
                        )
                        .joinToString(stringResource(R.string.separator)),
                    Modifier.weight(1f),
                    fontSize = textDimension(R.dimen.text_secondary),
                    color = Tide,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                TextButton(onClick = reset) { Text(stringResource(R.string.reset)) }
            }
        if (visible.isEmpty()) {
            Column(
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.space_26)),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (cards.isEmpty()) stringResource(shelf.empty)
                    else stringResource(R.string.no_matches),
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    fontSize = textDimension(R.dimen.text_section),
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.space_14)))
                if (cards.isEmpty() && !catalog)
                    Action(stringResource(R.string.explore_catalog), explore)
                else Action(stringResource(R.string.clear_filters), reset)
            }
        } else
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                state = grid,
                contentPadding =
                    PaddingValues(
                        horizontal = dimensionResource(R.dimen.space_10),
                        vertical = dimensionResource(R.dimen.space_14),
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        if (collection) dimensionResource(R.dimen.space_8)
                        else dimensionResource(R.dimen.space_14)
                    ),
                horizontalArrangement =
                    Arrangement.spacedBy(
                        if (collection) dimensionResource(R.dimen.space_5)
                        else dimensionResource(R.dimen.space_9)
                    ),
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
                                    stringResource(R.string.checkmark),
                                    Modifier.align(Alignment.TopEnd)
                                        .padding(dimensionResource(R.dimen.space_4))
                                        .background(Tide, CircleShape)
                                        .padding(horizontal = dimensionResource(R.dimen.space_6)),
                                    color = colorResource(R.color.white),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = textDimension(R.dimen.text_secondary),
                                )
                            if (shelf != Shelf.Wishlist && card.id in state.wanted)
                                Icon(
                                    painterResource(R.drawable.nav_wishlist),
                                    stringResource(R.string.on_wishlist),
                                    Modifier.align(Alignment.TopStart)
                                        .padding(dimensionResource(R.dimen.space_3))
                                        .background(colorResource(R.color.white), CircleShape)
                                        .padding(dimensionResource(R.dimen.space_3))
                                        .size(dimensionResource(R.dimen.space_14)),
                                    tint = Berry,
                                )
                        }
                        if (!collection)
                            Text(
                                card.name,
                                Modifier.padding(top = dimensionResource(R.dimen.space_6)),
                                color = Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = textDimension(R.dimen.text_secondary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        Text(
                            card.codeLabel,
                            color = Slate,
                            fontSize =
                                if (collection) textDimension(R.dimen.text_card_index)
                                else textDimension(R.dimen.text_badge),
                            maxLines = 1,
                        )
                    }
                }
            }
    }
    if (filters)
        ModalBottomSheet(
            onDismissRequest = { filters = false },
            containerColor = colorResource(R.color.white),
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = dimensionResource(R.dimen.space_22),
                        vertical = dimensionResource(R.dimen.space_8),
                    ),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.filter_sort),
                        Modifier.weight(1f),
                        fontSize = textDimension(R.dimen.text_brand),
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = reset) { Text(stringResource(R.string.reset_all)) }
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
                Choice(stringResource(R.string.expansion), set, listOf(ANY_FILTER) + sets) {
                    set = it
                }
                Choice(stringResource(R.string.type), type, listOf(ANY_FILTER) + types) {
                    type = it
                }
                Choice(stringResource(R.string.rarity), rarity, listOf(ANY_FILTER) + rarities) {
                    rarity = it
                }
                Choice(
                    stringResource(R.string.status),
                    status,
                    listOf(Option.All) +
                        (if (collection) emptyList()
                        else listOf(Option.Collected, Option.Missing)) +
                        (if (shelf == Shelf.Wishlist) emptyList() else listOf(Option.Wanted)),
                ) {
                    status = it
                }
                Choice(
                    stringResource(R.string.sort_by),
                    sort,
                    listOf(Option.Default, Option.Name, Option.Number),
                ) {
                    sort = it
                }
                Action(
                    pluralStringResource(R.plurals.show_cards, visible.size, visible.size),
                    { filters = false },
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.space_16)))
            }
        }
}

@Composable
private fun <T : Any> Choice(title: String, value: T, options: List<T>, choose: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_16)))
                .background(Ice)
                .clickable { expanded = true }
                .padding(dimensionResource(R.dimen.space_15)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, color = Slate, fontSize = textDimension(R.dimen.text_secondary))
            Spacer(Modifier.width(dimensionResource(R.dimen.space_12)))
            Text(
                optionLabel(value),
                Modifier.weight(1f),
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = textDimension(R.dimen.text_body),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
            Text(stringResource(R.string.dropdown_indicator), color = Tide)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = dimensionResource(R.dimen.menu_max_height)),
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text(optionLabel(item), color = if (item == value) Tide else Ink) },
                    onClick = {
                        choose(item)
                        expanded = false
                    },
                )
            }
        }
    }
}
