package com.example.cardfolio_beta.data.repository

import com.example.cardfolio_beta.data.remote.ApiClient
import com.example.cardfolio_beta.data.remote.AuthRequest
import com.example.cardfolio_beta.data.remote.CardfolioApi
import com.example.cardfolio_beta.data.remote.LogoutRequest
import com.example.cardfolio_beta.data.remote.RefreshRequest
import com.example.cardfolio_beta.data.remote.TokenStore

class AuthRepository(
    private val api: CardfolioApi,
    private val tokenStore: TokenStore
) {
    suspend fun login(email: String, password: String) {
        val result = api.login(AuthRequest(email = email, password = password))
        tokenStore.save(result.accessToken, result.refreshToken)
    }

    suspend fun register(name: String, email: String, password: String) {
        val result = api.register(AuthRequest(name = name, email = email, password = password))
        tokenStore.save(result.accessToken, result.refreshToken)
    }

    suspend fun refreshSession(): Boolean {
        val refresh = tokenStore.refreshToken() ?: return false
        return try {
            val result = api.refresh(RefreshRequest(refresh))
            tokenStore.save(result.accessToken, result.refreshToken)
            true
        } catch (_: Exception) {
            tokenStore.clear()
            false
        }
    }

    suspend fun logout() {
        val refresh = tokenStore.refreshToken()
        try {
            if (!refresh.isNullOrBlank()) api.logout(LogoutRequest(refresh))
        } finally {
            tokenStore.clear()
        }
    }

    fun isLoggedIn(): Boolean = !tokenStore.accessToken().isNullOrBlank()
}
