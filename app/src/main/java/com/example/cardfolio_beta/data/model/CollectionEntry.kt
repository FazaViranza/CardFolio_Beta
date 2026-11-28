package com.example.cardfolio_beta.data.model

data class CollectionEntry(
    val id: Long? = null,
    val userId: Long,
    val cardId: String,
    val createdAt: String? = null
)
