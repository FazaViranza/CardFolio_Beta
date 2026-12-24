package com.example.cardfolio_beta.view.screens.catalog

import com.example.cardfolio_beta.data.model.printedNumber
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardfolio_beta.view.components.CardArt
import com.example.cardfolio_beta.data.catalog.deltaReignCards
import com.example.cardfolio_beta.data.catalog.matchingCards
import com.example.cardfolio_beta.data.model.PokemonCard

private val Navy = Color(0xFF101827)
private val CardBackground = Color(0xFF1C293B)
private val Gold = Color(0xFFFFC857)
private val MutedText = Color(0xFF9CA8B8)

private val catalogCards = deltaReignCards

@Composable
fun CatalogScreen(
    modifier: Modifier = Modifier,
    cards: List<PokemonCard> = catalogCards,
    onOpen: (String) -> Unit
) {
    var searchQuery by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var selectedExpansion by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("All") }
    var selectedType by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("All") }
    var selectedRarity by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("All") }
    val expansionOptions = remember(cards) { listOf("All") + cards.map { it.expansionName }.distinct().sorted() }
    val typeOptions = remember(cards) { listOf("All") + cards.flatMap { it.types }.distinct().sorted() + cards.map { it.category }.distinct() }
    val rarityOptions = remember(cards) { listOf("All") + cards.map { it.rarity }.distinct().sorted() }
    val filteredCards = remember(cards, searchQuery, selectedExpansion, selectedType, selectedRarity) {
        cards.matchingCards(searchQuery, selectedExpansion, selectedType, selectedRarity)
    }

    Column(
        modifier = modifier.fillMaxSize().background(Navy).padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text("CARD CATALOG", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Spacer(Modifier.height(8.dp))
        Text("Explore Cards", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Find your next favorite card.", color = MutedText, fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search Pokémon or card...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Gold,
                unfocusedBorderColor = MutedText,
                focusedPlaceholderColor = MutedText,
                unfocusedPlaceholderColor = MutedText,
                cursorColor = Gold
            )
        )

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CatalogFilter("Expansion", expansionOptions, selectedExpansion, { selectedExpansion = it }, Modifier.weight(1f))
            CatalogFilter("Type", typeOptions, selectedType, { selectedType = it }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        CatalogFilter("Rarity", rarityOptions, selectedRarity, { selectedRarity = it }, Modifier.fillMaxWidth())

        Spacer(Modifier.height(20.dp))
        Text("${filteredCards.size} cards found", color = MutedText, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))

        if (filteredCards.isEmpty()) {
            TextButton(onClick = {
                searchQuery = ""
                selectedExpansion = "All"
                selectedType = "All"
                selectedRarity = "All"
            }) { Text("No matches · Clear all filters", color = Gold) }
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filteredCards, key = { it.id }) { card ->
                CatalogCardItem(card = card, onClick = { onOpen(card.id) })
            }
        }
    }
}

@Composable
internal fun CatalogFilter(
    label: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Text(if (selected == "All") "$label: All" else selected, color = Gold, fontSize = 12.sp, maxLines = 1)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CatalogCardItem(card: PokemonCard, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardArt(
                model = card.imageUrl?.replace("_R_EN.png", "_R_EN_SM.png"),
                contentDescription = card.name,
                modifier = Modifier.size(width = 76.dp, height = 106.dp).background(Navy, RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(card.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(5.dp))
                Text("${card.expansionCode.substringBefore('-')} #${card.printedNumber}", color = MutedText, fontSize = 12.sp)
                Text(card.category, color = MutedText, fontSize = 12.sp)
                Text(card.rarity, color = Gold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun CardDetailScreen(
    busy: Boolean,
    card: PokemonCard,
    onBack: () -> Unit,
    isInCollection: Boolean,
    isInWishlist: Boolean,
    onCollectionClick: () -> Unit,
    onWishlistClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().background(Navy).verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Back", color = Gold) }
        }
        Spacer(Modifier.height(12.dp))
        CardArt(
            model = card.imageUrl,
            contentDescription = card.name,
            modifier = Modifier.fillMaxWidth().height(310.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(16.dp))
        Text(card.name, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("${card.expansionName} • ${card.expansionCode.substringBefore('-')} #${card.printedNumber}", color = MutedText)
        Spacer(Modifier.height(8.dp))
        Text(card.category, color = MutedText)
        if (card.types.isNotEmpty()) Text(card.types.joinToString(), color = Gold)
        Text(card.rarity, color = Gold, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(20.dp))
        Button(enabled = !busy, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy), onClick = onCollectionClick, modifier = Modifier.fillMaxWidth()) {
            Text(if (isInCollection) "Remove from Collection" else "Add to Collection")
        }
        OutlinedButton(enabled = !busy, colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold), onClick = onWishlistClick, modifier = Modifier.fillMaxWidth()) {
            Text(if (isInWishlist) "Remove from Wishlist" else "Add to Wishlist")
        }
        Spacer(Modifier.height(24.dp))
    }
}
