package com.example.cardfolio.data.remote

import com.google.gson.annotations.SerializedName

data class AuthRequest(val name: String? = null, val email: String, val password: String)
data class RefreshRequest(val refreshToken: String)
data class LogoutRequest(val refreshToken: String)
data class UpdateProfileRequest(val name: String)
data class AuthResponse(
    val user: ApiUser,
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer"
)
data class ApiUser(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
    @SerializedName("created_at") val createdAt: String? = null
)
data class UserResponse(val user: ApiUser)
data class CardsResponse(val cards: List<ApiCard>)
data class CardResponse(val card: ApiCard)
data class ApiCard(
    val id: String,
    val name: String,
    @SerializedName("expansion_code") val expansionCode: String,
    @SerializedName("expansion_name") val expansionName: String,
    @SerializedName("card_number") val cardNumber: Int,
    val category: String,
    val types: List<String> = emptyList(),
    val rarity: String,
    val note: String? = null,
    @SerializedName("image_url") val imageUrl: String?
)
data class ApiMessage(val message: String)

data class DashboardResponse(
    val collectionCount: Int,
    val wishlistCount: Int,
    val expansionCount: Int,
    val recentCards: List<ApiCard>
)
