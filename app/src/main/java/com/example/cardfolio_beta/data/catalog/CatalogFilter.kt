package com.example.cardfolio_beta.data.catalog

import com.example.cardfolio_beta.data.model.PokemonCard

fun List<PokemonCard>.matchingCards(
    search: String = "",
    expansion: String = "All",
    type: String = "All",
    rarity: String = "All"
): List<PokemonCard> {
    val q = search.trim()
    val number = q.removePrefix("#").toIntOrNull()
    return filter { card ->
        val matches = if (number != null) card.cardNumber == number
            else card.name.contains(q, true) || card.id.contains(q, true)
        matches && (expansion == "All" || expansion == card.expansionName) &&
            (type == "All" || type == card.category || type in card.types) &&
            (rarity == "All" || rarity == card.rarity)
    }
}
