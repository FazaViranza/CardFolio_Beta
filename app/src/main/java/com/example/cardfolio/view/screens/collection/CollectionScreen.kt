package com.example.cardfolio.view.screens.collection

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.cardfolio.view.components.*
import com.example.cardfolio.viewmodel.BinderState

@Composable
fun CollectionScreen(
    state: BinderState,
    onOpen: (String) -> Unit,
    explore: () -> Unit,
    modifier: Modifier,
) {
    SavedCardList(Shelf.Collection, state, onOpen, explore, modifier)
}
