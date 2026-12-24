package com.example.cardfolio_beta.data.catalog

import com.example.cardfolio_beta.data.model.printedNumber
import com.example.cardfolio_beta.data.model.PokemonCard

fun List<PokemonCard>.matchingCards(
    search: String = "",
    expansion: String = "All",
    type: String = "All",
    rarity: String = "All"
): List<PokemonCard> {
    val q = search.trim()
    val printed = q.removePrefix("#")
    val prefix = printed.takeWhile { it.isLetter() }.uppercase()
    val digits = printed.drop(prefix.length).toIntOrNull()
    val exact = when {
        digits != null && prefix in setOf("", "TG", "GG", "CC") -> "$prefix$digits"
        q.startsWith("#") && prefix == printed.uppercase() -> prefix
        else -> null
    }
    return filter { card ->
        val matches = if (exact != null) card.printedNumber == exact
            else card.name.contains(q, true) || card.id.contains(q, true) ||
                card.expansionName.contains(q, true)
        matches && (expansion == "All" || expansion == card.expansionName) &&
            (type == "All" || type == card.category || type in card.types) &&
            (rarity == "All" || rarity == card.rarity)
    }
}
