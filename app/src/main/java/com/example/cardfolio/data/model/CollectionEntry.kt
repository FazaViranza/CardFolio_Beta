package com.example.cardfolio.data.model

data class CollectionEntry(
    val id: Long? = null,
    val userId: Long,
    val cardId: String,
    val createdAt: String? = null
)
