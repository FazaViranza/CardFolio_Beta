package com.example.cardfolio_beta.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardfolio_beta.data.remote.ApiClient
import com.example.cardfolio_beta.data.remote.TokenStore
import com.example.cardfolio_beta.data.model.PokemonCard
import com.example.cardfolio_beta.data.catalog.deltaReignCards
import com.example.cardfolio_beta.data.repository.CardListRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DashboardUiState(
    val isAvailable: Boolean = false,
    val collectionCount: Int = 0,
    val wishlistCount: Int = 0,
    val expansionCount: Int = 0,
    val recentCards: List<PokemonCard> = emptyList()
)

class CardfolioViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CardListRepository(application)
    private val api = ApiClient.create(TokenStore(application))

    private val _dashboard = MutableStateFlow(DashboardUiState())
    val dashboard: StateFlow<DashboardUiState> = _dashboard.asStateFlow()

    private val _catalogCards = MutableStateFlow(deltaReignCards)
    val catalogCards: StateFlow<List<PokemonCard>> = _catalogCards.asStateFlow()

    private val _collectionIds = MutableStateFlow<Set<String>>(emptySet())
    val collectionIds: StateFlow<Set<String>> = _collectionIds.asStateFlow()

    private val _wishlistIds = MutableStateFlow<Set<String>>(emptySet())
    val wishlistIds: StateFlow<Set<String>> = _wishlistIds.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                repository.loadCollection() to repository.loadWishlist()
            }
            _collectionIds.value = saved.first
            _wishlistIds.value = saved.second
        }
    }

    fun syncDashboard() {
        viewModelScope.launch {
            try {
                val result = api.dashboard()
                _dashboard.value = DashboardUiState(
                    isAvailable = true,
                    collectionCount = result.collectionCount,
                    wishlistCount = result.wishlistCount,
                    expansionCount = result.expansionCount,
                    recentCards = result.recentCards.map { card ->
                        PokemonCard(card.id, card.name, card.expansionCode, card.expansionName, card.cardNumber, card.category, card.types, card.rarity, card.imageUrl)
                    }
                )
            } catch (_: Exception) {
                // Dashboard uses local counts when the API cannot be reached.
            }
        }
    }

    fun syncCatalog() {
        viewModelScope.launch {
            try {
                _catalogCards.value = api.cards().cards.map { card ->
                    PokemonCard(
                        id = card.id,
                        name = card.name,
                        expansionCode = card.expansionCode,
                        expansionName = card.expansionName,
                        cardNumber = card.cardNumber,
                        category = card.category,
                        types = card.types,
                        rarity = card.rarity,
                        imageUrl = card.imageUrl
                    )
                }
            } catch (_: Exception) {
                // Keep bundled catalog available offline.
            }
        }
    }

    fun syncFromServer() {
        viewModelScope.launch {
            try {
                val collection = api.collection().cards.map { it.id }.toSet()
                val wishlist = api.wishlist().cards.map { it.id }.toSet()
                withContext(Dispatchers.IO) {
                    collection.forEach { repository.addToCollection(it) }
                    repository.loadCollection().filterNot { it in collection }.forEach { repository.removeFromCollection(it) }
                    wishlist.forEach { repository.addToWishlist(it) }
                    repository.loadWishlist().filterNot { it in wishlist }.forEach { repository.removeFromWishlist(it) }
                }
                _collectionIds.value = collection
                _wishlistIds.value = wishlist
            } catch (_: Exception) {
                // Keep the last locally cached state when the API is temporarily unavailable.
            }
        }
    }

    fun addToCollection(cardId: String) = updateCollection(cardId, true)
    fun removeFromCollection(cardId: String) = updateCollection(cardId, false)
    fun addToWishlist(cardId: String) = updateWishlist(cardId, true)
    fun removeFromWishlist(cardId: String) = updateWishlist(cardId, false)

    private fun updateCollection(cardId: String, add: Boolean) {
        viewModelScope.launch {
            try {
                if (add) api.addToCollection(cardId) else api.removeFromCollection(cardId)
            } catch (_: Exception) { }
            val updated = withContext(Dispatchers.IO) {
                if (add) repository.addToCollection(cardId)
                else repository.removeFromCollection(cardId)
            }
            _collectionIds.value = updated
            syncDashboard()
        }
    }

    private fun updateWishlist(cardId: String, add: Boolean) {
        viewModelScope.launch {
            try {
                if (add) api.addToWishlist(cardId) else api.removeFromWishlist(cardId)
            } catch (_: Exception) { }
            val updated = withContext(Dispatchers.IO) {
                if (add) repository.addToWishlist(cardId)
                else repository.removeFromWishlist(cardId)
            }
            _wishlistIds.value = updated
            syncDashboard()
        }
    }
}
