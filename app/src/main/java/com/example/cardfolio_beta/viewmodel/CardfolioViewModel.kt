package com.example.cardfolio_beta.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardfolio_beta.R
import com.example.cardfolio_beta.data.catalog.deltaReignCards
import com.example.cardfolio_beta.data.catalog.parseExpansionCard
import com.example.cardfolio_beta.data.model.PokemonCard
import com.example.cardfolio_beta.data.remote.*
import com.example.cardfolio_beta.data.repository.CardListRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class BinderState(
    val cards: List<PokemonCard> = deltaReignCards,
    val owned: Set<String> = emptySet(),
    val wanted: Set<String> = emptySet(),
    val busy: Boolean = false,
    @StringRes val error: Int? = null,
)

private fun ApiCard.model() =
    PokemonCard(
        id,
        name,
        expansionCode,
        expansionName,
        cardNumber,
        category,
        types,
        rarity,
        imageUrl,
    )

class CardfolioViewModel(application: Application) : AndroidViewModel(application) {
    private val api = ApiClient.create(TokenStore(application))
    private val bundled =
        viewModelScope.async(Dispatchers.IO) {
            deltaReignCards +
                application.assets.open("expansions.tsv").bufferedReader().useLines { rows ->
                    rows.filter { it.isNotBlank() }.map(::parseExpansionCard).toList()
                }
        }
    private val current = MutableStateFlow(BinderState(cards = emptyList()))
    val state = current.asStateFlow()
    private var task: Job? = null
    private var account: Long? = null
    private lateinit var cache: CardListRepository

    fun open(id: Long) {
        if (account == id) return
        close()
        account = id
        cache = CardListRepository(getApplication<Application>(), id)
        current.value = BinderState(cards = emptyList(), busy = true)
        task =
            viewModelScope.launch {
                val cards = bundled.await()
                ensureActive()
                val owned = cache.collection()
                current.value = BinderState(cards, owned, cache.wishlist() - owned)
                if (id != 0L) sync()
            }
    }

    fun close() {
        task?.cancel()
        account = null
        current.value = BinderState(cards = emptyList())
    }

    fun sync() {
        runOperation(R.string.sync_failed) {
            val cards = withContext(Dispatchers.Default) { api.cards().cards.map { it.model() } }
            val owned = api.collection().cards.map { it.id }.toSet()
            val wanted = api.wishlist().cards.map { it.id }.toSet()
            BinderState(cards, owned, wanted - owned)
        }
    }

    private fun runOperation(@StringRes message: Int, action: suspend () -> BinderState) {
        if (account == null || current.value.busy) return
        current.value = current.value.copy(busy = true, error = null)
        task =
            viewModelScope.launch {
                try {
                    val result = action()
                    ensureActive()
                    cache.save(result.owned, result.wanted)
                    current.value = result.copy(busy = false)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    ensureActive()
                    val expired = (e as? retrofit2.HttpException)?.code() == 401
                    current.value =
                        current.value.copy(
                            busy = false,
                            error = if (expired) R.string.session_expired else message,
                        )
                }
            }
    }

    private fun change(id: String, owned: Boolean, add: Boolean) {
        if (!owned && add && id in current.value.owned) return
        runOperation(R.string.change_failed) {
            if (account != 0L) {
                if (owned) {
                    if (add) api.addToCollection(id) else api.removeFromCollection(id)
                } else {
                    if (add) api.addToWishlist(id) else api.removeFromWishlist(id)
                }
            }
            val before = current.value
            val ids = if (owned) before.owned else before.wanted
            val after = if (add) setOf(id) + ids else ids - id
            if (owned) before.copy(owned = after, wanted = before.wanted - id)
            else before.copy(wanted = after)
        }
    }

    fun addToCollection(id: String) = change(id, true, true)

    fun removeFromCollection(id: String) = change(id, true, false)

    fun addToWishlist(id: String) = change(id, false, true)

    fun removeFromWishlist(id: String) = change(id, false, false)
}
