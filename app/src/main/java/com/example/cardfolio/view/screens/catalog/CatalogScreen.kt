package com.example.cardfolio.view.screens.catalog

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.cardfolio.R
import com.example.cardfolio.data.model.PokemonCard
import com.example.cardfolio.data.model.thumbnailUrl
import com.example.cardfolio.ui.theme.*
import com.example.cardfolio.view.components.*
import com.example.cardfolio.viewmodel.BinderState

@Composable
fun CatalogScreen(
    state: BinderState,
    initialSet: String,
    onOpen: (String) -> Unit,
    modifier: Modifier,
) {
    SavedCardList(Shelf.Catalog, state, onOpen, {}, modifier, initialSet)
}

@Composable
fun CardDetailScreen(
    busy: Boolean,
    card: PokemonCard,
    onBack: () -> Unit,
    isInCollection: Boolean,
    isInWishlist: Boolean,
    note: String,
    onSaveNote: (String) -> Unit,
    onCollectionClick: () -> Unit,
    onWishlistClick: () -> Unit,
    modifier: Modifier,
) {
    val image = rememberCardImage(card.imageUrl, card.thumbnailUrl)
    var enlarged by remember(card.id) { mutableStateOf(false) }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = dimensionResource(R.dimen.screen_margin),
                vertical = dimensionResource(R.dimen.space_10),
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Spacer(Modifier.weight(1f))
            Tag(card.codeLabel)
        }
        TiltCard(
            card,
            image,
            Modifier.widthIn(max = dimensionResource(R.dimen.detail_art_width))
                .fillMaxWidth()
                .aspectRatio(layoutFraction(R.fraction.card_ratio))
                .clickable { enlarged = true },
        )
        TextButton(onClick = { enlarged = true }) { Text(stringResource(R.string.view_full_card)) }
        Pearl(Modifier.fillMaxWidth()) {
            Text(
                card.name,
                color = Ink,
                fontSize = textDimension(R.dimen.text_detail),
                fontWeight = FontWeight.ExtraBold,
            )
            Text(card.expansionName, color = Slate, fontSize = textDimension(R.dimen.text_action))
            Spacer(Modifier.height(dimensionResource(R.dimen.space_12)))
            Text(
                (listOf(card.category) + card.types + card.rarity).joinToString(
                    stringResource(R.string.detail_separator)
                ),
                color = Tide,
                fontSize = textDimension(R.dimen.text_secondary),
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_18)))
            Action(
                if (isInCollection) stringResource(R.string.remove_collection)
                else stringResource(R.string.add_collection),
                onCollectionClick,
                !busy,
            )
            if (isInCollection || isInWishlist) {
                val title = stringResource(if (isInCollection) R.string.collection_note else R.string.wishlist_note)
                var editing by remember(card.id, isInCollection) { mutableStateOf(false) }
                var draft by remember(card.id) { mutableStateOf("") }
                if (note.isNotEmpty()) {
                    Spacer(Modifier.height(dimensionResource(R.dimen.space_8)))
                    Text(note, color = Ink)
                }
                TextButton(enabled = !busy, onClick = { draft = note; editing = true }) {
                    Text(title)
                }
                if (editing) {
                    AlertDialog(
                        onDismissRequest = { editing = false },
                        title = { Text(title) },
                        text = {
                            OutlinedTextField(
                                value = draft,
                                onValueChange = { if (it.length <= 200) draft = it },
                                label = { Text(stringResource(R.string.private_note)) },
                                supportingText = { Text(stringResource(R.string.note_count, draft.length, 200)) },
                                maxLines = 4,
                            )
                        },
                        confirmButton = {
                            TextButton(
                                enabled = !busy && draft.trim() != note,
                                onClick = { onSaveNote(draft); editing = false },
                            ) { Text(stringResource(R.string.save_changes)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) }
                        },
                    )
                }
            }
            if (!isInCollection) {
                Spacer(Modifier.height(dimensionResource(R.dimen.space_8)))
                OutlinedButton(
                    onClick = onWishlistClick,
                    enabled = !busy,
                    modifier =
                        Modifier.fillMaxWidth()
                            .heightIn(min = dimensionResource(R.dimen.action_min_height)),
                ) {
                    Text(
                        if (isInWishlist) stringResource(R.string.remove_wishlist)
                        else stringResource(R.string.add_wishlist),
                        color = Berry,
                    )
                }
            }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.space_18)))
    }
    if (enlarged)
        Dialog(
            onDismissRequest = { enlarged = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                Modifier.fillMaxSize()
                    .background(colorResource(R.color.viewer_scrim))
                    .clickable { enlarged = false }
                    .safeDrawingPadding()
            ) {
                TiltCard(
                    card,
                    image,
                    Modifier.align(Alignment.Center)
                        .padding(
                            horizontal = dimensionResource(R.dimen.screen_margin),
                            vertical = dimensionResource(R.dimen.action_min_height),
                        )
                        .aspectRatio(layoutFraction(R.fraction.card_ratio)),
                )
                Text(
                    stringResource(R.string.close_hint),
                    Modifier.fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(dimensionResource(R.dimen.space_12)),
                    color = colorResource(R.color.white),
                    textAlign = TextAlign.Center,
                )
            }
        }
}
