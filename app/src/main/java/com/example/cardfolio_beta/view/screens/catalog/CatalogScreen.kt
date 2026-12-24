package com.example.cardfolio_beta.view.screens.catalog

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.cardfolio_beta.data.model.PokemonCard
import com.example.cardfolio_beta.ui.theme.*
import com.example.cardfolio_beta.view.components.*
import com.example.cardfolio_beta.viewmodel.BinderState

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
    onCollectionClick: () -> Unit,
    onWishlistClick: () -> Unit,
    modifier: Modifier,
) {
    var enlarged by remember(card.id) { mutableStateOf(false) }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹  Back") }
            Spacer(Modifier.weight(1f))
            Tag(card.codeLabel)
        }
        CardArt(
            card.imageUrl,
            card.name,
            Modifier.widthIn(max = 258.dp)
                .fillMaxWidth()
                .aspectRatio(736f / 1024f)
                .shadow(12.dp, RoundedCornerShape(14.dp))
                .clickable { enlarged = true },
        )
        TextButton(onClick = { enlarged = true }) { Text("View full card") }
        Pearl(Modifier.fillMaxWidth()) {
            Text(card.name, color = Ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            Text(card.expansionName, color = Slate, fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                (listOf(card.category) + card.types + card.rarity).joinToString("  ·  "),
                color = Tide,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(18.dp))
            Action(
                if (isInCollection) "✓  Collected  ·  Remove" else "+  Add to collection",
                onCollectionClick,
                !busy,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onWishlistClick,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(
                    if (isInWishlist) "Remove from wishlist" else "♡  Add to wishlist",
                    color = Berry,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
    }
    if (enlarged)
        Dialog(
            onDismissRequest = { enlarged = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                Modifier.fillMaxSize()
                    .background(Ink.copy(alpha = .97f))
                    .clickable { enlarged = false }
                    .safeDrawingPadding()
            ) {
                CardArt(
                    card.imageUrl,
                    card.name,
                    Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 48.dp),
                )
                Text(
                    "Tap to close",
                    Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(12.dp),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
        }
}
