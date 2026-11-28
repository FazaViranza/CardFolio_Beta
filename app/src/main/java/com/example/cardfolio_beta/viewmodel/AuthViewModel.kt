package com.example.cardfolio_beta.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardfolio_beta.data.remote.ApiClient
import com.example.cardfolio_beta.data.remote.ApiUser
import com.example.cardfolio_beta.data.remote.TokenStore
import com.example.cardfolio_beta.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = true,
    val authenticated: Boolean = false,
    val user: ApiUser? = null,
    val error: String? = null,
    val message: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStore = TokenStore(application)
    private val api = ApiClient.create(tokenStore)
    private val authRepository = AuthRepository(api, tokenStore)

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init { restoreSession() }

    private fun restoreSession() {
        viewModelScope.launch {
            if (!authRepository.isLoggedIn()) {
                _state.value = AuthUiState(loading = false)
                return@launch
            }
            try {
                val me = api.me().user
                _state.value = AuthUiState(loading = false, authenticated = true, user = me)
            } catch (_: Exception) {
                if (authRepository.refreshSession()) {
                    try {
                        val me = api.me().user
                        _state.value = AuthUiState(loading = false, authenticated = true, user = me)
                    } catch (_: Exception) {
                        tokenStore.clear()
                        _state.value = AuthUiState(loading = false)
                    }
                } else _state.value = AuthUiState(loading = false)
            }
        }
    }

    fun login(email: String, password: String) = authenticate {
        authRepository.login(email.trim(), password)
    }

    fun register(name: String, email: String, password: String) = authenticate {
        authRepository.register(name.trim(), email.trim(), password)
    }

    private fun authenticate(action: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, message = null)
            try {
                action()
                val user = api.me().user
                _state.value = AuthUiState(loading = false, authenticated = true, user = user)
            } catch (error: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = error.message ?: "Unable to connect. Check the API server."
                )
            }
        }
    }

    fun updateName(name: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, message = null)
            try {
                val user = api.updateProfile(com.example.cardfolio_beta.data.remote.UpdateProfileRequest(name.trim())).user
                _state.value = _state.value.copy(loading = false, user = user, message = "Profile updated")
            } catch (error: Exception) {
                _state.value = _state.value.copy(loading = false, error = error.message ?: "Could not update profile")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try { authRepository.logout() } catch (_: Exception) { tokenStore.clear() }
            _state.value = AuthUiState(loading = false, authenticated = false)
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, message = null)
    }
}
