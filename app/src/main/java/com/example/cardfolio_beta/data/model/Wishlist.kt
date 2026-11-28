package com.example.cardfolio_beta.data.model

data class Wishlist(
    val id: Long? = null,
    val userId: Long,
    val cardId: String,
    val createdAt: String? = null
)
