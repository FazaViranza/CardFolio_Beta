package com.example.cardfolio

import android.net.Uri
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.cardfolio.data.catalog.ANY_FILTER
import com.example.cardfolio.ui.theme.*
import com.example.cardfolio.ui.theme.CardFolioTheme
import com.example.cardfolio.view.components.*
import com.example.cardfolio.view.screens.auth.AuthScreen
import com.example.cardfolio.view.screens.catalog.CardDetailScreen
import com.example.cardfolio.view.screens.catalog.CatalogScreen
import com.example.cardfolio.view.screens.collection.CollectionScreen
import com.example.cardfolio.view.screens.profile.ProfileScreen
import com.example.cardfolio.view.screens.wishlist.WishlistScreen
import com.example.cardfolio.viewmodel.AuthViewModel
import com.example.cardfolio.viewmodel.CardfolioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = getSharedPreferences("appearance", MODE_PRIVATE)
        val transparent = getColor(R.color.transparent)
        fun configureBars(dark: Boolean) {
            val style =
                if (dark) SystemBarStyle.dark(transparent)
                else SystemBarStyle.light(transparent, transparent)
            enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        }
        val initialDark = preferences.getBoolean("dark", true)
        configureBars(initialDark)
        setContent {
            var dark by remember { mutableStateOf(initialDark) }
            CardFolioTheme(dark) {
                Sky {
                    CardfolioApp(dark) { enabled ->
                        preferences.edit().putBoolean("dark", enabled).apply()
                        configureBars(enabled)
                        dark = enabled
                    }
                }
            }
        }
    }
}

private const val HOME = "home"
private const val CATALOG = "catalog?set={set}"
private const val COLLECTION = "collection"
private const val WISHLIST = "wishlist"
private const val PROFILE = "profile"
private const val DETAIL = "card/{id}"
private val tabRoutes = listOf(HOME, CATALOG, COLLECTION, WISHLIST, PROFILE)

@Composable
fun CardfolioApp(dark: Boolean, onThemeChange: (Boolean) -> Unit) {
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.state.collectAsState()
    val cardfolioViewModel: CardfolioViewModel = viewModel()
    val binder by cardfolioViewModel.state.collectAsState()
    val userId = authState.user?.id
    var accountReady by remember(userId) { mutableStateOf(false) }
    LaunchedEffect(userId) {
        if (userId != null) cardfolioViewModel.open(userId) else cardfolioViewModel.close()
        accountReady = true
    }
    if (authState.initializing || !accountReady || (binder.busy && binder.cards.isEmpty())) {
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

    // Signed-out users cannot restore a previous collector's navigation stack.
    key(userId) {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val route = entry?.destination?.route
        val openCard: (String) -> Unit = { id ->
            nav.navigate("card/${Uri.encode(id)}") { launchSingleTop = true }
        }
        fun switchTab(destination: String, expansion: String? = null) {
            if (nav.currentDestination?.route == destination && expansion == null) return
            val target =
                if (destination == CATALOG) {
                    if (expansion != null) nav.clearBackStack(CATALOG)
                    "catalog?set=${Uri.encode(expansion ?: ANY_FILTER)}"
                } else destination
            nav.navigate(target) {
                popUpTo(HOME) { saveState = true }
                launchSingleTop = true
                restoreState = expansion == null
            }
        }
        val explore: (String) -> Unit = { switchTab(CATALOG, it) }
        Scaffold(
            containerColor = colorResource(R.color.transparent),
            topBar = {
                Column(Modifier.fillMaxWidth().statusBarsPadding()) {
                    if (route != DETAIL) {
                        Row(
                            Modifier.fillMaxWidth()
                                .padding(
                                    horizontal = dimensionResource(R.dimen.screen_margin),
                                    vertical = dimensionResource(R.dimen.space_8),
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Wordmark()
                            Spacer(Modifier.weight(1f))
                            if (userId == 0L) Tag(stringResource(R.string.demo))
                            Spacer(Modifier.width(dimensionResource(R.dimen.space_10)))
                            Avatar(
                                authState.user?.name.orEmpty(),
                                Modifier.size(dimensionResource(R.dimen.avatar_toolbar))
                                    .clip(CircleShape)
                                    .clickable { switchTab(PROFILE) },
                            )
                        }
                    }
                    Box(
                        Modifier.fillMaxWidth()
                            .height(dimensionResource(R.dimen.space_2))
                            .background(Prism)
                    )
                    if (binder.busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Tide)
                    binder.error?.let { message ->
                        Row(
                            Modifier.padding(horizontal = dimensionResource(R.dimen.screen_margin)),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                stringResource(message),
                                color = Berry,
                                fontSize = textDimension(R.dimen.text_secondary),
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = cardfolioViewModel::sync) {
                                Text(stringResource(R.string.sync), color = Tide)
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (route != DETAIL)
                    NavigationBar(
                        containerColor = Frost,
                        contentColor = Ink,
                        tonalElevation = dimensionResource(R.dimen.zero),
                    ) {
                        val tabs =
                            listOf(
                                stringResource(R.string.home),
                                stringResource(R.string.catalog),
                                stringResource(R.string.collection),
                                stringResource(R.string.wishlist),
                                stringResource(R.string.profile),
                            )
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
                                selected = route == tabRoutes[index],
                                onClick = { switchTab(tabRoutes[index]) },
                                icon = {
                                    Icon(
                                        androidx.compose.ui.res.painterResource(icons[index]),
                                        contentDescription = null,
                                    )
                                },
                                label = {
                                    Text(
                                        title,
                                        fontSize = textDimension(R.dimen.text_nav),
                                        maxLines = 1,
                                    )
                                },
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
            NavHost(
                navController = nav,
                startDestination = HOME,
                modifier = Modifier.padding(padding),
            ) {
                composable(HOME) {
                    DashboardScreen(
                        authState.user?.name.orEmpty(),
                        binder,
                        openCard,
                        explore,
                        { switchTab(tabRoutes[it]) },
                        Modifier,
                    )
                }
                composable(
                    CATALOG,
                    arguments =
                        listOf(
                            navArgument("set") {
                                type = NavType.StringType
                                defaultValue = ANY_FILTER
                            }
                        ),
                ) { destination ->
                    CatalogScreen(
                        binder,
                        destination.arguments?.getString("set") ?: ANY_FILTER,
                        openCard,
                        Modifier,
                    )
                }
                composable(COLLECTION) {
                    CollectionScreen(binder, openCard, { explore(ANY_FILTER) }, Modifier)
                }
                composable(WISHLIST) {
                    WishlistScreen(binder, openCard, { explore(ANY_FILTER) }, Modifier)
                }
                composable(PROFILE) {
                    ProfileScreen(
                        refresh = cardfolioViewModel::sync,
                        state = authState,
                        binder = binder,
                        explore = explore,
                        onSave = authViewModel::updateName,
                        onLogout = {
                            cardfolioViewModel.close()
                            authViewModel.logout()
                        },
                        modifier = Modifier,
                        dark = dark,
                        onThemeChange = onThemeChange,
                    )
                }
                composable(
                    DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { destination ->
                    val id = destination.arguments?.getString("id")
                    val card =
                        remember(binder.cards, id) { binder.cards.firstOrNull { it.id == id } }
                    val back: () -> Unit = {
                        if (nav.currentDestination?.route == DETAIL) nav.popBackStack()
                    }
                    if (card == null) {
                        if (binder.busy) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else MissingCard(back)
                    } else {
                        val owned = card.id in binder.owned
                        val wanted = card.id in binder.wanted
                        CardDetailScreen(
                            busy = binder.busy,
                            card = card,
                            onBack = back,
                            isInCollection = owned,
                            isInWishlist = wanted,
                            note = binder.notes[card.id].orEmpty(),
                            onSaveNote = { cardfolioViewModel.updateNote(card.id, it) },
                            onCollectionClick = {
                                if (owned) cardfolioViewModel.removeFromCollection(card.id)
                                else cardfolioViewModel.addToCollection(card.id)
                            },
                            onWishlistClick = {
                                if (wanted) cardfolioViewModel.removeFromWishlist(card.id)
                                else cardfolioViewModel.addToWishlist(card.id)
                            },
                            modifier = Modifier,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MissingCard(onBack: () -> Unit) {
    Box(
        Modifier.fillMaxSize().padding(dimensionResource(R.dimen.screen_margin)),
        contentAlignment = Alignment.Center,
    ) {
        Pearl(Modifier.fillMaxWidth()) {
            Text(
                stringResource(R.string.missing_card_title),
                color = Ink,
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_8)))
            Text(stringResource(R.string.missing_card_body), color = Slate)
            Spacer(Modifier.height(dimensionResource(R.dimen.space_16)))
            Action(stringResource(R.string.back), onBack)
        }
    }
}
