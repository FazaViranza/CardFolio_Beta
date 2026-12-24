package com.example.cardfolio_beta

import com.example.cardfolio_beta.data.model.printedNumber
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.example.cardfolio_beta.view.screens.catalog.CardDetailScreen
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cardfolio_beta.data.model.PokemonCard
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.cardfolio_beta.ui.theme.CardFolio_BetaTheme
import com.example.cardfolio_beta.view.screens.auth.AuthScreen
import com.example.cardfolio_beta.view.screens.catalog.CatalogScreen
import com.example.cardfolio_beta.view.screens.collection.CollectionScreen
import com.example.cardfolio_beta.view.screens.profile.ProfileScreen
import com.example.cardfolio_beta.view.screens.wishlist.WishlistScreen
import com.example.cardfolio_beta.viewmodel.AuthViewModel
import com.example.cardfolio_beta.viewmodel.CardfolioViewModel

private val Navy = Color(0xFF101827)
private val CardBackground = Color(0xFF1C293B)
private val Gold = Color(0xFFFFC857)
private val MutedText = Color(0xFF9CA8B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CardFolio_BetaTheme {
                CardfolioApp()
            }
        }
    }
}

@Composable
fun CardfolioApp() {
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.state.collectAsState()
    val cardfolioViewModel: CardfolioViewModel = viewModel()
    val binder by cardfolioViewModel.state.collectAsState()
    val collectionIds = binder.owned
    val wishlistIds = binder.wanted
    val catalogCards = binder.cards
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val userId = authState.user?.id
    LaunchedEffect(userId) {
        if (userId != null) cardfolioViewModel.open(userId)
        else cardfolioViewModel.close()
    }
    androidx.activity.compose.BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }
    if (authState.initializing || (binder.busy && catalogCards.isEmpty())) {
        Box(Modifier.fillMaxSize().background(Navy), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Gold)
        }
        return
    }

    if (!authState.authenticated) {
        AuthScreen(
            state = authState,
            onDemo = authViewModel::enterDemo,
            onLogin = authViewModel::login,
            onRegister = authViewModel::register
        )
        return
    }

    var detailId by rememberSaveable(userId) { mutableStateOf<String?>(null) }
    val openCard: (String) -> Unit = { detailId = it }
    val screenState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    val detail = detailId?.let { id -> catalogCards.firstOrNull { it.id == id } }
    androidx.activity.compose.BackHandler(enabled = detail != null) { detailId = null }
    Scaffold(
        containerColor = Navy,
        topBar = {
            Column(Modifier.fillMaxWidth().statusBarsPadding()) {
                if (userId == 0L) Text("DEMO   /   Saved on this device", color = Gold,
                    fontSize = 11.sp, modifier = Modifier.padding(start = 20.dp, top = 6.dp))
                if (binder.busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold)
                binder.error?.let { message ->
                    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(message, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = cardfolioViewModel::sync) { Text("Sync", color = Gold) }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = CardBackground, contentColor = Gold) {
                val tabs = listOf("Home", "Catalog", "Collection", "Wishlist", "Profile")
                val icons = listOf(R.drawable.nav_home, R.drawable.nav_catalog, R.drawable.nav_collection, R.drawable.nav_wishlist, R.drawable.nav_profile)
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { detailId = null; selectedTab = index },
                        icon = { Icon(androidx.compose.ui.res.painterResource(icons[index]), contentDescription = null) },
                        label = { Text(title, fontSize = 10.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Gold,
                            selectedTextColor = Gold,
                            unselectedIconColor = MutedText,
                            unselectedTextColor = MutedText,
                            indicatorColor = Navy
                        )
                    )
                }
            }
        }
    ) { padding ->
        if (detail != null) {
            val id = detail.id
            CardDetailScreen(
                busy = binder.busy,
                card = detail,
                onBack = { detailId = null },
                isInCollection = id in collectionIds,
                isInWishlist = id in wishlistIds,
                onCollectionClick = {
                    if (id in collectionIds) cardfolioViewModel.removeFromCollection(id)
                    else cardfolioViewModel.addToCollection(id)
                },
                onWishlistClick = {
                    if (id in wishlistIds) cardfolioViewModel.removeFromWishlist(id)
                    else cardfolioViewModel.addToWishlist(id)
                },
                modifier = Modifier.padding(padding)
            )
        } else screenState.SaveableStateProvider(selectedTab) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    userName = authState.user?.name.orEmpty(),
                    collectionIds = collectionIds,
                    wishlistIds = wishlistIds,
                    cards = catalogCards,
                    onOpen = openCard,
                    explore = { selectedTab = 1 },
                    modifier = Modifier.padding(padding)
                )
                1 -> CatalogScreen(Modifier.padding(padding), catalogCards, openCard)
                2 -> CollectionScreen(collectionIds, catalogCards, openCard, Modifier.padding(padding))
                3 -> WishlistScreen(wishlistIds, cardfolioViewModel::removeFromWishlist, Modifier.padding(padding), openCard, binder.busy, catalogCards)
                4 -> ProfileScreen(
                    state = authState,
                    owned = collectionIds.size, wanted = wishlistIds.size,
                    onSave = authViewModel::updateName,
                    onLogout = {
                        cardfolioViewModel.close()
                        authViewModel.logout()
                        selectedTab = 0
                    },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(
    userName: String,
    collectionIds: Set<String>,
    wishlistIds: Set<String>,
    cards: List<PokemonCard>,
    onOpen: (String) -> Unit,
    explore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val byId = remember(cards) { cards.associateBy { it.id } }
    val collectionCards = collectionIds.mapNotNull { byId[it] }
    val expansionCount = collectionCards.map { it.expansionName }.distinct().size
    val collectionCount = collectionIds.size
    val wishlistCount = wishlistIds.size
    val recentCards = collectionCards.take(5)
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Text("CARDFOLIO", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Spacer(Modifier.height(8.dp))
                Text("Your Collection,", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Your Story.", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Welcome back, ${userName.ifBlank { "Collector" }}!", color = MutedText, fontSize = 14.sp)
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("YOUR COLLECTION", color = MutedText, fontSize = 12.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("$collectionCount Cards", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    val total = cards.size
                    LinearProgressIndicator(
                        progress = { (collectionCards.size.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        color = Gold, trackColor = Navy, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("${collectionCards.size} of $total catalog cards collected", color = MutedText, fontSize = 13.sp)
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = explore, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy)) {
                        Text("Explore catalog  →")
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Wishlist", wishlistCount.toString(), Modifier.weight(1f))
                StatCard("Expansion Sets", expansionCount.toString(), Modifier.weight(1f))
            }
        }
        item {
            Text("Recently Added", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        if (recentCards.isEmpty()) {
            item {
                Text("Your collection is waiting for its first card. Explore the catalog to get started.", color = MutedText, fontSize = 13.sp)
            }
        } else {
            items(recentCards, key = { it.id }) { card ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(card.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        com.example.cardfolio_beta.view.components.CardArt(card.imageUrl, card.name, Modifier.size(50.dp, 70.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(card.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("${card.expansionCode.substringBefore('-')} #${card.printedNumber}", color = MutedText, fontSize = 12.sp)
                            Text(card.rarity, color = Gold, fontSize = 11.sp)
                        }
                        Text("IN COLLECTION", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Text("CARDFOLIO • PERSONAL COLLECTION MANAGER", color = MutedText, fontSize = 10.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBackground)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = MutedText, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
    }
}
