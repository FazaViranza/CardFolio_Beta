package com.example.cardfolio_beta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cardfolio_beta.ui.theme.*
import com.example.cardfolio_beta.ui.theme.CardFolio_BetaTheme
import com.example.cardfolio_beta.view.components.*
import com.example.cardfolio_beta.view.screens.auth.AuthScreen
import com.example.cardfolio_beta.view.screens.catalog.CardDetailScreen
import com.example.cardfolio_beta.view.screens.catalog.CatalogScreen
import com.example.cardfolio_beta.view.screens.collection.CollectionScreen
import com.example.cardfolio_beta.view.screens.profile.ProfileScreen
import com.example.cardfolio_beta.view.screens.wishlist.WishlistScreen
import com.example.cardfolio_beta.viewmodel.AuthViewModel
import com.example.cardfolio_beta.viewmodel.CardfolioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(0, 0),
            navigationBarStyle = SystemBarStyle.light(0, 0),
        )
        setContent { CardFolio_BetaTheme { Sky { CardfolioApp() } } }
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
        if (userId != null) cardfolioViewModel.open(userId) else cardfolioViewModel.close()
    }
    androidx.activity.compose.BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }
    if (authState.initializing || (binder.busy && catalogCards.isEmpty())) {
        Box(Modifier.fillMaxSize().background(Ice), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Tide)
        }
        return
    }

    if (!authState.authenticated) {
        AuthScreen(
            state = authState,
            onDemo = authViewModel::enterDemo,
            onLogin = authViewModel::login,
            onRegister = authViewModel::register,
        )
        return
    }

    var detailId by rememberSaveable(userId) { mutableStateOf<String?>(null) }
    val openCard: (String) -> Unit = { detailId = it }
    val screenState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    val detail = detailId?.let { id -> catalogCards.firstOrNull { it.id == id } }
    androidx.activity.compose.BackHandler(enabled = detail != null) { detailId = null }
    var targetSet by rememberSaveable { mutableStateOf("All") }
    val explore: (String) -> Unit = { set ->
        targetSet = set
        screenState.removeState(1)
        selectedTab = 1
    }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Column(Modifier.fillMaxWidth().statusBarsPadding()) {
                if (detail == null) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Wordmark()
                        Spacer(Modifier.weight(1f))
                        if (userId == 0L) Tag("Demo")
                        Spacer(Modifier.width(10.dp))
                        Avatar(
                            authState.user?.name.orEmpty(),
                            Modifier.size(44.dp).clip(CircleShape).clickable { selectedTab = 4 },
                        )
                    }
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(Prism))
                if (binder.busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Tide)
                binder.error?.let { message ->
                    Row(
                        Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            message,
                            color = Berry,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = cardfolioViewModel::sync) {
                            Text("Sync", color = Tide)
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (detail == null)
                NavigationBar(containerColor = Frost, contentColor = Ink, tonalElevation = 0.dp) {
                    val tabs = listOf("Home", "Catalog", "Collection", "Wishlist", "Profile")
                    val icons =
                        listOf(
                            R.drawable.nav_home,
                            R.drawable.nav_catalog,
                            R.drawable.nav_collection,
                            R.drawable.nav_wishlist,
                            R.drawable.nav_profile,
                        )
                    tabs.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = {
                                detailId = null
                                selectedTab = index
                            },
                            icon = {
                                Icon(
                                    androidx.compose.ui.res.painterResource(icons[index]),
                                    contentDescription = null,
                                )
                            },
                            label = { Text(title, fontSize = 10.sp, maxLines = 1) },
                            colors =
                                NavigationBarItemDefaults.colors(
                                    selectedIconColor = Tide,
                                    selectedTextColor = Tide,
                                    unselectedIconColor = Slate,
                                    unselectedTextColor = Slate,
                                    indicatorColor = Mint,
                                ),
                        )
                    }
                }
        },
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
                modifier = Modifier.padding(padding),
            )
        } else
            screenState.SaveableStateProvider(selectedTab) {
                when (selectedTab) {
                    0 ->
                        DashboardScreen(
                            authState.user?.name.orEmpty(),
                            binder,
                            openCard,
                            explore,
                            { selectedTab = it },
                            Modifier.padding(padding),
                        )
                    1 -> CatalogScreen(binder, targetSet, openCard, Modifier.padding(padding))
                    2 ->
                        CollectionScreen(
                            binder,
                            openCard,
                            { explore("All") },
                            Modifier.padding(padding),
                        )
                    3 ->
                        WishlistScreen(
                            binder,
                            openCard,
                            { explore("All") },
                            Modifier.padding(padding),
                        )
                    4 ->
                        ProfileScreen(
                            state = authState,
                            binder = binder,
                            explore = explore,
                            onSave = authViewModel::updateName,
                            onLogout = {
                                cardfolioViewModel.close()
                                authViewModel.logout()
                                selectedTab = 0
                            },
                            modifier = Modifier.padding(padding),
                        )
                }
            }
    }
}
