package com.example.cardfolio_beta.data.model

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val role: String = "user",
    val createdAt: String? = null
)
