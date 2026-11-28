package com.example.cardfolio_beta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import com.example.cardfolio_beta.data.catalog.deltaReignCards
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
    val collectionIds by cardfolioViewModel.collectionIds.collectAsState()
    val wishlistIds by cardfolioViewModel.wishlistIds.collectAsState()
    val catalogCards by cardfolioViewModel.catalogCards.collectAsState()
    val dashboard by cardfolioViewModel.dashboard.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    LaunchedEffect(authState.authenticated) {
        if (authState.authenticated) {
            cardfolioViewModel.syncFromServer()
            cardfolioViewModel.syncCatalog()
            cardfolioViewModel.syncDashboard()
        }
    }

    if (authState.loading && !authState.authenticated && authState.user == null) {
        Box(Modifier.fillMaxSize().background(Navy), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Gold)
        }
        return
    }

    if (!authState.authenticated) {
        AuthScreen(
            state = authState,
            onLogin = authViewModel::login,
            onRegister = authViewModel::register
        )
        return
    }

    Scaffold(
        containerColor = Navy,
        bottomBar = {
            NavigationBar(containerColor = CardBackground, contentColor = Gold) {
                val tabs = listOf("Home", "Catalog", "Collection", "Wishlist", "Profile")
                val icons = listOf("⌂", "⌕", "▣", "♡", "●")
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Text(icons[index], fontSize = 20.sp) },
                        label = { Text(title) },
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
        when (selectedTab) {
            0 -> DashboardScreen(
                userName = authState.user?.name.orEmpty(),
                collectionIds = collectionIds,
                wishlistIds = wishlistIds,
                dashboard = dashboard,
                modifier = Modifier.padding(padding)
            )
            1 -> CatalogScreen(
                modifier = Modifier.padding(padding),
                cards = catalogCards,
                collectionIds = collectionIds,
                wishlistIds = wishlistIds,
                onAddToCollection = cardfolioViewModel::addToCollection,
                onRemoveFromCollection = cardfolioViewModel::removeFromCollection,
                onAddToWishlist = cardfolioViewModel::addToWishlist,
                onRemoveFromWishlist = cardfolioViewModel::removeFromWishlist
            )
            2 -> CollectionScreen(collectionIds, cardfolioViewModel::removeFromCollection, Modifier.padding(padding))
            3 -> WishlistScreen(wishlistIds, cardfolioViewModel::removeFromWishlist, Modifier.padding(padding))
            4 -> ProfileScreen(
                state = authState,
                onSave = authViewModel::updateName,
                onLogout = {
                    authViewModel.logout()
                    selectedTab = 0
                },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
fun DashboardScreen(
    userName: String,
    collectionIds: Set<String>,
    wishlistIds: Set<String>,
    dashboard: com.example.cardfolio_beta.viewmodel.DashboardUiState,
    modifier: Modifier = Modifier
) {
    val collectionCards = deltaReignCards.filter { it.id in collectionIds }
    val expansionCount = if (dashboard.isAvailable) dashboard.expansionCount else collectionCards.map { it.expansionCode }.distinct().size
    val collectionCount = if (dashboard.isAvailable) dashboard.collectionCount else collectionIds.size
    val wishlistCount = if (dashboard.isAvailable) dashboard.wishlistCount else wishlistIds.size
    val recentCards = if (dashboard.isAvailable) dashboard.recentCards else collectionCards.takeLast(5).reversed()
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
                    Text("Every card has a story. Keep yours organized.", color = MutedText, fontSize = 13.sp)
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
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(card.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("${card.expansionCode} #${card.cardNumber}", color = MutedText, fontSize = 12.sp)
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
