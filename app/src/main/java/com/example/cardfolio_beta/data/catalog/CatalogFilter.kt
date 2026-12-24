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
    val number = printed.toIntOrNull()
    return filter { card ->
        val matches = when {
            number != null -> card.printedNumber == number.toString()
            printed.startsWith("TG", true) && printed.drop(2).toIntOrNull() != null ->
                card.printedNumber.equals("TG${printed.drop(2).toInt()}", true)
            else -> card.name.contains(q, true) || card.id.contains(q, true) ||
                card.expansionName.contains(q, true)
        }
        matches && (expansion == "All" || expansion == card.expansionName) &&
            (type == "All" || type == card.category || type in card.types) &&
            (rarity == "All" || rarity == card.rarity)
    }
}
