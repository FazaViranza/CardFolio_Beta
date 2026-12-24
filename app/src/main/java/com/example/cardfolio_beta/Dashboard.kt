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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.example.cardfolio_beta.data.catalog.ANY_FILTER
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
    val featuredExpansion = stringResource(R.string.featured_expansion)
    val terms = stringArrayResource(R.array.featured_rarity_terms).toList()
    val sets =
        remember(state.cards, featuredExpansion) {
            state.cards
                .groupBy { it.expansionName }
                .entries
                .sortedBy { if (it.key == featuredExpansion) 0 else 1 }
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
        contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.space_16)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_14)),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.screen_margin)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.greeting, name.substringBefore(' ')),
                    Modifier.weight(1f),
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = textDimension(R.dimen.text_title),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                TextButton(onClick = { explore(ANY_FILTER) }) {
                    Text(stringResource(R.string.all_cards))
                }
            }
        }
        if (sets.isNotEmpty())
            item {
                HorizontalPager(
                    state = pager,
                    contentPadding =
                        PaddingValues(horizontal = dimensionResource(R.dimen.screen_margin)),
                    pageSpacing = dimensionResource(R.dimen.space_12),
                    key = { sets[it].key },
                ) { page ->
                    val (title, cards) = sets[page]
                    val count = cards.count { it.id in state.owned }
                    val picks =
                        remember(cards, terms) {
                            val special =
                                cards.filter { card -> terms.any { card.rarity.contains(it) } }
                            (special + cards.asReversed()).distinctBy { it.id }.take(3)
                        }
                    val glow =
                        listOf(
                            colorResource(R.color.peach),
                            colorResource(R.color.lavender),
                            colorResource(R.color.seafoam),
                        )[page % 3]
                    Column(
                        Modifier.fillMaxWidth()
                            .shadow(
                                dimensionResource(R.dimen.elevation_6),
                                RoundedCornerShape(dimensionResource(R.dimen.radius_28)),
                                spotColor = Slate,
                            )
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        colorResource(R.color.panel),
                                        glow,
                                        colorResource(R.color.sky_glow),
                                        colorResource(R.color.panel),
                                    )
                                )
                            )
                            .border(
                                dimensionResource(R.dimen.space_1),
                                colorResource(R.color.panel_edge),
                                RoundedCornerShape(dimensionResource(R.dimen.radius_28)),
                            )
                            .padding(dimensionResource(R.dimen.space_16)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            stringResource(R.string.expansion_position, page + 1, sets.size),
                            color = Slate,
                            fontWeight = FontWeight.Bold,
                            fontSize = textDimension(R.dimen.text_badge),
                            letterSpacing = textDimension(R.dimen.expansion_tracking),
                        )
                        Box(contentAlignment = Alignment.Center) {
                            Showcase(
                                picks,
                                Modifier.height(dimensionResource(R.dimen.featured_showcase_height))
                                    .clickable { explore(title) },
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                for (step in listOf(-1, 1)) {
                                    val arrowLabel =
                                        stringResource(
                                            if (step < 0) R.string.previous_expansion
                                            else R.string.next_expansion
                                        )
                                    FilledTonalIconButton(
                                        modifier =
                                            Modifier.semantics { contentDescription = arrowLabel },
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
                                            if (step < 0) stringResource(R.string.chevron_left)
                                            else stringResource(R.string.chevron_right),
                                            fontSize = textDimension(R.dimen.text_title),
                                            color = Ink,
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            title,
                            color = Ink,
                            fontSize = textDimension(R.dimen.text_expansion),
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            stringResource(R.string.owned_progress, count, cards.size),
                            color = Slate,
                            fontSize = textDimension(R.dimen.text_secondary),
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.space_10)))
                        LinearProgressIndicator(
                            progress = { count.toFloat() / cards.size },
                            color = Lagoon,
                            trackColor = colorResource(R.color.panel_edge),
                            modifier =
                                Modifier.fillMaxWidth().height(dimensionResource(R.dimen.space_6)),
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.space_14)))
                        Action(stringResource(R.string.explore_set), { explore(title) })
                    }
                }
            }
        item {
            Row(
                Modifier.padding(horizontal = dimensionResource(R.dimen.screen_margin)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
            ) {
                QuickLink(
                    stringResource(R.string.collection),
                    state.owned.size,
                    R.drawable.nav_collection,
                    Tide,
                    Mint,
                    Modifier.weight(1f),
                ) {
                    switch(2)
                }
                QuickLink(
                    stringResource(R.string.wishlist),
                    state.wanted.size,
                    R.drawable.nav_wishlist,
                    Berry,
                    colorResource(R.color.pink),
                    Modifier.weight(1f),
                ) {
                    switch(3)
                }
            }
        }
        item {
            Row(
                Modifier.padding(horizontal = dimensionResource(R.dimen.screen_margin)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.recently_added),
                    Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    fontSize = textDimension(R.dimen.text_section),
                )
                TextButton(onClick = { switch(2) }) { Text(stringResource(R.string.view_all)) }
            }
            if (recent.isEmpty())
                Text(
                    stringResource(R.string.collection_hint),
                    Modifier.padding(horizontal = dimensionResource(R.dimen.screen_margin)),
                    color = Slate,
                )
            else
                LazyRow(
                    contentPadding =
                        PaddingValues(
                            horizontal = dimensionResource(R.dimen.screen_margin),
                            vertical = dimensionResource(R.dimen.space_5),
                        ),
                    horizontalArrangement =
                        Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                ) {
                    items(recent, key = { it.id }) { card ->
                        Mini(
                            card,
                            Modifier.width(dimensionResource(R.dimen.recent_card_width)).clickable {
                                open(card.id)
                            },
                        )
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
                Modifier.background(fill, CircleShape)
                    .padding(dimensionResource(R.dimen.space_7))
                    .size(dimensionResource(R.dimen.space_20)),
                tint = tint,
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.space_8)))
            Text(
                stringResource(R.string.count, count),
                color = Ink,
                fontSize = textDimension(R.dimen.text_brand),
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.space_6)))
        Text(
            label,
            color = Slate,
            fontWeight = FontWeight.Medium,
            fontSize = textDimension(R.dimen.text_body),
        )
    }
}
