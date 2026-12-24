package com.example.cardfolio_beta.data.catalog

import com.example.cardfolio_beta.data.model.PokemonCard

/** Shared TSV columns: ID, expansion name, card name, category, element, rarity. */
fun parseExpansionCard(line: String): PokemonCard {
    val fields = line.split('\t')
    require(fields.size == 6)
    val id = fields[0]
    val set = id.substringBefore('-')
    val printed = id.substringAfter('-')
    val gallery = printed.startsWith("TG")
    return PokemonCard(
        id = id,
        name = fields[2],
        expansionCode = if (gallery) "$set-TG" else set,
        expansionName = fields[1],
        cardNumber = printed.removePrefix("TG").toInt(),
        category = fields[3],
        types = listOfNotNull(fields[4].takeIf { it.isNotBlank() }),
        rarity = fields[5],
        imageUrl = "https://limitlesstcg.nyc3.cdn.digitaloceanspaces.com/tpci/$set/${set}_${printed}_R_EN.png"
    )
}
