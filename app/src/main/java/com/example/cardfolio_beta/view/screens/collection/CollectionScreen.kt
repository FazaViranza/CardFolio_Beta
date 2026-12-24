package com.example.cardfolio_beta.view.screens.collection

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardfolio_beta.data.catalog.matchingCards
import com.example.cardfolio_beta.data.model.PokemonCard
import com.example.cardfolio_beta.data.model.printedNumber
import com.example.cardfolio_beta.view.components.CardArt

private val Gold = Color(0xFFFFC857)
private val Navy = Color(0xFF101827)
private val Muted = Color(0xFFB8C5D8)

@Composable
fun CollectionScreen(
    cardIds: Set<String>,
    catalog: List<PokemonCard>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var expansion by rememberSaveable { mutableStateOf("All") }
    val owned = remember(cardIds, catalog) {
        val index = catalog.associateBy { it.id }
        cardIds.mapNotNull { index[it] }
    }
    val sets = remember(catalog) { listOf("All") + catalog.map { it.expansionName }.distinct() }
    val shown = remember(owned, query, expansion) {
        owned.matchingCards(query, expansion).let { cards ->
            if (expansion == "All") cards
            else cards.sortedWith(compareBy({ it.expansionCode }, { it.cardNumber }))
        }
    }
    val grid = rememberLazyGridState()
    LaunchedEffect(query, expansion) { if (grid.firstVisibleItemIndex > 0) grid.scrollToItem(0) }
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        state = grid,
        modifier = modifier.fillMaxSize().background(Navy).imePadding(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("MY COLLECTION", color = Gold, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Spacer(Modifier.height(6.dp))
                Text("${owned.size} cards", color = Color.White, fontSize = 28.sp,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    placeholder = { Text("Search name, set or number", color = Muted) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Gold, unfocusedBorderColor = Color(0xFF43526A),
                        cursorColor = Gold
                    )
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowItems(sets, key = { it }) { set ->
                        val selected = expansion == set
                        FilterChip(
                            selected = selected, onClick = { expansion = set },
                            label = { Text(set, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = Muted, selectedLabelColor = Navy,
                                selectedContainerColor = Gold
                            )
                        )
                    }
                }
                if (shown.isNotEmpty()) {
                    Text("${shown.size} shown  ·  Tap a card for details", color = Muted, fontSize = 12.sp)
                }
            }
        }
        if (shown.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (owned.isEmpty()) Text("Add your first card from Catalog.", color = Muted)
                    else {
                        Text("No matching cards in your collection.", color = Muted)
                        TextButton(onClick = { query = ""; expansion = "All" }) { Text("Clear filters", color = Gold) }
                    }
                }
            }
        }
        items(shown, key = { it.id }) { card ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp))
                .clickable { onOpen(card.id) }, horizontalAlignment = Alignment.CenterHorizontally) {
                CardArt(card.imageUrl?.replace("_R_EN.png", "_R_EN_SM.png"), card.name,
                    Modifier.fillMaxWidth().aspectRatio(736f / 1024f)
                        .background(Color(0xFF1C293B), RoundedCornerShape(4.dp)))
                Text("${card.expansionCode.removeSuffix("-TG")} ${card.printedNumber}",
                    color = Muted, fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}
