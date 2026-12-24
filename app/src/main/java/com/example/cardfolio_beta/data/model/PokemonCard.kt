package com.example.cardfolio_beta.data.model

data class PokemonCard(
    val id: String,
    val name: String,
    val expansionCode: String,
    val expansionName: String,
    val cardNumber: Int,
    val category: String,
    val types: List<String> = emptyList(),
    val rarity: String,
    val imageUrl: String? = null,
)

val PokemonCard.printedNumber: String
    get() {
        val prefix = expansionCode.substringAfter('-', "")
        return if (prefix.isNotEmpty() && cardNumber == 0) prefix else "$prefix$cardNumber"
    }

val PokemonCard.thumbnailUrl: String?
    get() = imageUrl?.replace("_R_EN.png", "_R_EN_SM.png")
