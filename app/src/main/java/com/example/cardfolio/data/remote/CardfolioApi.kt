package com.example.cardfolio.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

data class EntryNote(val note: String)

data class Expansion(val code: String, val name: String, val total: Int = 0)

interface CardfolioApi {
    @GET("api/admin/expansions")
    suspend fun expansions(): List<Expansion>

    @POST("api/admin/{kind}")
    suspend fun createRecord(@Path("kind") kind: String, @Body fields: Map<String, @JvmSuppressWildcards Any>): ApiMessage

    @retrofit2.http.PUT("api/admin/{kind}/{id}")
    suspend fun editRecord(@Path("kind") kind: String, @Path("id") id: String,
        @Body fields: Map<String, @JvmSuppressWildcards Any>): ApiMessage

    @DELETE("api/admin/{kind}/{id}")
    suspend fun deleteRecord(@Path("kind") kind: String, @Path("id") id: String): ApiMessage

    @PATCH("api/{list}/{cardId}")
    suspend fun updateNote(
        @Path("list") list: String,
        @Path("cardId") cardId: String,
        @Body request: EntryNote
    ): EntryNote

    @POST("api/auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse

    @POST("api/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): AuthResponse

    @POST("api/auth/logout")
    suspend fun logout(@Body request: LogoutRequest): ApiMessage

    @GET("api/auth/me")
    suspend fun me(): UserResponse

    @GET("api/dashboard")
    suspend fun dashboard(): DashboardResponse

    @GET("api/cards")
    suspend fun cards(
        @Query("search") search: String? = null,
        @Query("expansion") expansion: String? = null,
        @Query("rarity") rarity: String? = null,
        @Query("category") category: String? = null
    ): CardsResponse

    @GET("api/collection")
    suspend fun collection(): CardsResponse

    @POST("api/collection/{cardId}")
    suspend fun addToCollection(@Path("cardId") cardId: String): ApiMessage

    @DELETE("api/collection/{cardId}")
    suspend fun removeFromCollection(@Path("cardId") cardId: String): ApiMessage

    @GET("api/wishlist")
    suspend fun wishlist(): CardsResponse

    @POST("api/wishlist/{cardId}")
    suspend fun addToWishlist(@Path("cardId") cardId: String): ApiMessage

    @DELETE("api/wishlist/{cardId}")
    suspend fun removeFromWishlist(@Path("cardId") cardId: String): ApiMessage

    @GET("api/profile")
    suspend fun profile(): UserResponse

    @PATCH("api/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): UserResponse
}
