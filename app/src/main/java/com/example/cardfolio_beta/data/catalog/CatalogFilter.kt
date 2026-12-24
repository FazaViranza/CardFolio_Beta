package com.example.cardfolio_beta.data.catalog

import com.example.cardfolio_beta.data.model.PokemonCard
import com.example.cardfolio_beta.data.model.printedNumber

// Stable query sentinel. The translated label is resolved only by the UI.
const val ANY_FILTER = "All"

fun List<PokemonCard>.matchingCards(
    search: String = "",
    expansion: String = ANY_FILTER,
    type: String = ANY_FILTER,
    rarity: String = ANY_FILTER,
): List<PokemonCard> {
    val q = search.trim()
    val printed = q.removePrefix("#")
    val prefix = printed.takeWhile { it.isLetter() }.uppercase()
    val digits = printed.drop(prefix.length).toIntOrNull()
    val exact =
        when {
            digits != null && prefix in setOf("", "TG", "GG", "CC") -> "$prefix$digits"
            q.startsWith("#") && prefix == printed.uppercase() -> prefix
            else -> null
        }
    return filter { card ->
        val matches =
            if (exact != null) card.printedNumber == exact
            else
                card.name.contains(q, true) ||
                    card.id.contains(q, true) ||
                    card.expansionName.contains(q, true)
        matches &&
            (expansion == ANY_FILTER || expansion == card.expansionName) &&
            (type == ANY_FILTER || type == card.category || type in card.types) &&
            (rarity == ANY_FILTER || rarity == card.rarity)
    }
}
