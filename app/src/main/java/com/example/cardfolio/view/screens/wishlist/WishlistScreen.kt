package com.example.cardfolio.view.screens.wishlist

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.cardfolio.view.components.*
import com.example.cardfolio.viewmodel.BinderState

@Composable
fun WishlistScreen(
    state: BinderState,
    onOpen: (String) -> Unit,
    explore: () -> Unit,
    modifier: Modifier,
) {
    SavedCardList(Shelf.Wishlist, state, onOpen, explore, modifier)
}
