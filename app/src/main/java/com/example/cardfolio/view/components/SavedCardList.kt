package com.example.cardfolio.view.components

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
import com.example.cardfolio.R
import com.example.cardfolio.data.catalog.ANY_FILTER
import com.example.cardfolio.data.catalog.Grouping
import com.example.cardfolio.data.catalog.byCardNumber
import com.example.cardfolio.data.catalog.groupedBy
import com.example.cardfolio.data.catalog.matchingCards
import com.example.cardfolio.data.model.*
import com.example.cardfolio.ui.theme.*
import com.example.cardfolio.viewmodel.BinderState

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
    Descending(R.string.sort_reverse),
    Name(R.string.sort_name),
    Number(R.string.sort_number),
}

@Composable
private fun optionLabel(item: Any): String =
    when (item) {
        is Option -> stringResource(item.label)
        Grouping.Rarity -> stringResource(R.string.rarity)
        Grouping.Expansion -> stringResource(R.string.expansion)
        Grouping.Category -> stringResource(R.string.group_category)
        Grouping.None -> stringResource(R.string.ungrouped)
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
    var sort by rememberSaveable { mutableStateOf(Option.Number) }
    var grouping by rememberSaveable {
        mutableStateOf(if (collection) Grouping.Rarity else Grouping.None)
    }
    var filters by remember { mutableStateOf(false) }
    val active =
        listOf(set, type, rarity).count { it != ANY_FILTER } + (if (status == Option.All) 0 else 1)
    val reset = {
        set = ANY_FILTER
        type = ANY_FILTER
        rarity = ANY_FILTER
        status = Option.All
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
                else -> results.byCardNumber(descending = sort == Option.Descending)
            }
        }
    val sections = remember(visible, grouping) { visible.groupedBy(grouping) }
    var expanded by
        rememberSaveable(grouping, search, set, type, rarity) { mutableStateOf<String?>(null) }
    // A new query starts at the top. Coming back from detail restores the same row.
    val grid =
        rememberSaveable(
            search,
            set,
            type,
            rarity,
            status,
            sort,
            grouping,
            saver = LazyGridState.Saver,
        ) {
            LazyGridState()
        }
    val cols =
        integerResource(if (collection) R.integer.collection_columns else R.integer.browse_columns)
    val margin = dimensionResource(R.dimen.screen_margin)
    Column(modifier.fillMaxSize().imePadding().padding(horizontal = margin)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.space_12)),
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
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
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
                    focusedContainerColor = colorResource(R.color.panel),
                    unfocusedBorderColor = colorResource(R.color.panel_edge),
                ),
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = active > 0,
                onClick = { filters = true },
                label = {
                    Text(
                        if (active == 0) stringResource(R.string.filters)
                        else stringResource(R.string.filter_count, active)
                    )
                },
            )
            if (catalog) {
                SavedFilters(state.ownerId, search, set, type, rarity, status.name, sort.name) { row ->
                    search = row.query
                    set = row.expansion
                    type = row.type
                    rarity = row.rarity
                    status = Option.entries.find { it.name == row.status } ?: Option.All
                    sort = Option.entries.find { it.name == row.sort } ?: Option.Number
                }
            }
            Picker(
                stringResource(R.string.sort_by),
                stringResource(R.string.sort),
                sort,
                listOf(Option.Number, Option.Descending, Option.Name),
            ) {
                sort = it
            }
            if (collection) {
                Picker(
                    stringResource(R.string.group_by),
                    optionLabel(grouping),
                    grouping,
                    Grouping.entries,
                ) {
                    grouping = it
                }
            }
        }
        if (active > 0)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    listOfNotNull(
                            set.takeUnless { it == ANY_FILTER },
                            type.takeUnless { it == ANY_FILTER },
                            rarity.takeUnless { it == ANY_FILTER },
                            if (status != Option.All) optionLabel(status) else null,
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
                else
                    Action(
                        stringResource(R.string.clear_filters),
                        {
                            reset()
                            search = ""
                        },
                    )
            }
        } else
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                state = grid,
                contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.space_14)),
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
                sections.forEach { (title, cardsInGroup) ->
                    val grouped = grouping != Grouping.None
                    val showAll = !grouped || expanded == title
                    if (grouped) {
                        item(key = title, span = { GridItemSpan(maxLineSpan) }) {
                            Row(
                                Modifier.fillMaxWidth()
                                    .heightIn(min = dimensionResource(R.dimen.action_min_height)),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    stringResource(R.string.group_count, title, cardsInGroup.size),
                                    Modifier.weight(1f),
                                    color = Ink,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = textDimension(R.dimen.text_action),
                                )
                                if (cardsInGroup.size > cols) {
                                    TextButton(
                                        onClick = { expanded = if (showAll) null else title }
                                    ) {
                                        Text(
                                            stringResource(
                                                if (showAll) R.string.show_less
                                                else R.string.view_all
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val row = if (showAll) cardsInGroup else cardsInGroup.take(cols)
                    items(row, key = { it.id }) { card ->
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
                                            .padding(
                                                horizontal = dimensionResource(R.dimen.space_6)
                                            ),
                                        color = colorResource(R.color.on_accent),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = textDimension(R.dimen.text_secondary),
                                    )
                                if (shelf != Shelf.Wishlist && card.id in state.wanted)
                                    Icon(
                                        painterResource(R.drawable.nav_wishlist),
                                        stringResource(R.string.on_wishlist),
                                        Modifier.align(Alignment.TopStart)
                                            .padding(dimensionResource(R.dimen.space_3))
                                            .background(colorResource(R.color.panel), CircleShape)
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
                            if (catalog) {
                                Text(
                                    card.expansionName,
                                    color = Slate,
                                    fontSize = textDimension(R.dimen.text_badge),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    stringResource(
                                        R.string.catalog_summary,
                                        card.category,
                                        card.rarity,
                                    ),
                                    color = Tide,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = textDimension(R.dimen.text_badge),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
    }
    if (filters)
        ModalBottomSheet(
            onDismissRequest = { filters = false },
            containerColor = colorResource(R.color.panel),
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = margin, vertical = dimensionResource(R.dimen.space_8)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.filters),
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
                if (catalog) {
                    Choice(
                        stringResource(R.string.status),
                        status,
                        listOf(Option.All, Option.Collected, Option.Missing, Option.Wanted),
                    ) {
                        status = it
                    }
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

@Composable
private fun <T : Any> Picker(
    title: String,
    label: String,
    selected: T,
    options: List<T>,
    choose: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        AssistChip(
            onClick = { open = true },
            label = { Text(label + stringResource(R.string.dropdown_indicator)) },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Text(
                title,
                Modifier.padding(dimensionResource(R.dimen.space_16)),
                color = Slate,
                fontSize = textDimension(R.dimen.text_secondary),
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(optionLabel(option), color = if (option == selected) Tide else Ink)
                    },
                    trailingIcon = {
                        if (option == selected)
                            Text(stringResource(R.string.checkmark), color = Tide)
                    },
                    onClick = {
                        choose(option)
                        open = false
                    },
                )
            }
        }
    }
}
