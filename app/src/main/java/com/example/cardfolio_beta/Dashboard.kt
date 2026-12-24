package com.example.cardfolio_beta

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.example.cardfolio_beta.ui.theme.*
import com.example.cardfolio_beta.view.components.*
import com.example.cardfolio_beta.viewmodel.BinderState
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    name: String,
    state: BinderState,
    open: (String) -> Unit,
    explore: (String) -> Unit,
    switch: (Int) -> Unit,
    modifier: Modifier,
) {
    val sets =
        remember(state.cards) {
            state.cards
                .groupBy { it.expansionName }
                .entries
                .sortedBy { if (it.key == "Pokémon 151") 0 else 1 }
        }
    val recent =
        remember(state.cards, state.owned) {
            val index = state.cards.associateBy { it.id }
            state.owned.take(10).mapNotNull { index[it] }
        }
    val pager = rememberPagerState { sets.size }
    val scope = rememberCoroutineScope()
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Hi, ${name.substringBefore(' ')}!",
                    Modifier.weight(1f),
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                TextButton(onClick = { explore("All") }) { Text("All cards  ›") }
            }
        }
        if (sets.isNotEmpty())
            item {
                HorizontalPager(
                    state = pager,
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    pageSpacing = 12.dp,
                    key = { sets[it].key },
                ) { page ->
                    val (title, cards) = sets[page]
                    val count = cards.count { it.id in state.owned }
                    val picks =
                        remember(cards) {
                            val special =
                                cards.filter {
                                    it.rarity.contains("Special Illustration") ||
                                        it.rarity.contains("Secret") ||
                                        it.rarity.contains("Character Super")
                                }
                            (special + cards.asReversed()).distinctBy { it.id }.take(3)
                        }
                    val glow =
                        listOf(Color(0xFFFFE2D0), Color(0xFFE7DBFF), Color(0xFFD0FBF2))[page % 3]
                    Column(
                        Modifier.fillMaxWidth()
                            .shadow(6.dp, RoundedCornerShape(28.dp), spotColor = Slate)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color.White, glow, Color(0xFFDFF7FF), Color.White)
                                )
                            )
                            .border(1.dp, Color.White, RoundedCornerShape(28.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            "EXPANSION   ${page+1}  /  ${sets.size}",
                            color = Slate,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.8.sp,
                        )
                        Box(contentAlignment = Alignment.Center) {
                            Showcase(picks, Modifier.height(176.dp).clickable { explore(title) })
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                for (step in listOf(-1, 1)) {
                                    FilledTonalIconButton(
                                        modifier =
                                            Modifier.semantics {
                                                contentDescription =
                                                    if (step < 0) "Previous expansion"
                                                    else "Next expansion"
                                            },
                                        onClick = {
                                            scope.launch {
                                                pager.animateScrollToPage(
                                                    (page + step + sets.size) % sets.size
                                                )
                                            }
                                        },
                                        colors =
                                            IconButtonDefaults.filledTonalIconButtonColors(
                                                containerColor = Frost
                                            ),
                                    ) {
                                        Text(
                                            if (step < 0) "‹" else "›",
                                            fontSize = 24.sp,
                                            color = Ink,
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            title,
                            color = Ink,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text("$count of ${cards.size} collected", color = Slate, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { count.toFloat() / cards.size },
                            color = Lagoon,
                            trackColor = Color.White,
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                        )
                        Spacer(Modifier.height(14.dp))
                        Action("Explore set", { explore(title) })
                    }
                }
            }
        item {
            Row(
                Modifier.padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QuickLink(
                    "Collection",
                    state.owned.size,
                    R.drawable.nav_collection,
                    Tide,
                    Mint,
                    Modifier.weight(1f),
                ) {
                    switch(2)
                }
                QuickLink(
                    "Wishlist",
                    state.wanted.size,
                    R.drawable.nav_wishlist,
                    Berry,
                    Color(0xFFFFE2EF),
                    Modifier.weight(1f),
                ) {
                    switch(3)
                }
            }
        }
        item {
            Row(
                Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Recently added",
                    Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    fontSize = 18.sp,
                )
                TextButton(onClick = { switch(2) }) { Text("View all  ›") }
            }
            if (recent.isEmpty())
                Text(
                    "Pick a card in Catalog to start your collection.",
                    Modifier.padding(horizontal = 20.dp),
                    color = Slate,
                )
            else
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(recent, key = { it.id }) { card ->
                        Mini(card, Modifier.width(88.dp).clickable { open(card.id) })
                    }
                }
        }
    }
}

@Composable
private fun QuickLink(
    label: String,
    count: Int,
    icon: Int,
    tint: Color,
    fill: Color,
    modifier: Modifier,
    click: () -> Unit,
) {
    Pearl(modifier.clickable(onClick = click)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(icon),
                null,
                Modifier.background(fill, CircleShape).padding(7.dp).size(20.dp),
                tint = tint,
            )
            Spacer(Modifier.width(8.dp))
            Text("$count", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Slate, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}
