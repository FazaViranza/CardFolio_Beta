package com.example.cardfolio_beta.data.catalog

import com.example.cardfolio_beta.data.model.PokemonCard

/** Shared TSV columns: ID, expansion name, card name, category, element, rarity. */
fun parseExpansionCard(line: String): PokemonCard {
    val fields = line.split('\t')
    require(fields.size == 6)
    val id = fields[0]
    val set = id.substringBefore('-')
    val printed = id.substringAfter('-')
    val prefix = printed.takeWhile { it.isLetter() }
    return PokemonCard(
        id = id,
        name = fields[2],
        expansionCode = if (prefix.isEmpty()) set else "$set-$prefix",
        expansionName = fields[1],
        cardNumber = printed.removePrefix(prefix).ifEmpty { "0" }.toInt(),
        category = fields[3],
        types = fields[4].split(",").filter { it.isNotBlank() },
        rarity = fields[5],
        imageUrl = "https://limitlesstcg.nyc3.cdn.digitaloceanspaces.com/tpci/$set/${set}_${printed}_R_EN.png"
    )
}
