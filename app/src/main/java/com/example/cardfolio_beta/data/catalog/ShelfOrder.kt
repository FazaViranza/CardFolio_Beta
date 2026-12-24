package com.example.cardfolio_beta.data.catalog

import com.example.cardfolio_beta.data.model.PokemonCard

internal enum class Grouping {
    Rarity,
    Expansion,
    Category,
    None,
}

internal fun List<PokemonCard>.groupedBy(mode: Grouping): Map<String, List<PokemonCard>> =
    groupBy {
            when (mode) {
                Grouping.Rarity -> it.rarity
                Grouping.Expansion -> it.expansionName
                Grouping.Category -> it.category
                Grouping.None -> ""
            }
        }
        .toSortedMap()

internal fun List<PokemonCard>.byCardNumber(descending: Boolean = false): List<PokemonCard> {
    val number = compareBy<PokemonCard> { it.cardNumber }
    return sortedWith(
        (if (descending) number.reversed() else number)
            .thenBy { it.expansionName }
            .thenBy { it.expansionCode }
            .thenBy { it.id }
    )
}
