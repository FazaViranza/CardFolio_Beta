package com.example.cardfolio_beta.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardfolio_beta.R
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
    val initializing: Boolean = false,
    val authenticated: Boolean = false,
    val user: ApiUser? = null,
    @StringRes val error: Int? = null,
    @StringRes val message: Int? = null,
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStore = TokenStore(application)
    private val api = ApiClient.create(tokenStore)
    private val authRepository = AuthRepository(api, tokenStore)

    private val _state = MutableStateFlow(AuthUiState(initializing = true))
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        restoreSession()
    }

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
                _state.value = AuthUiState(loading = false, error = R.string.restore_failed)
            }
        }
    }

    private val demo = application.getSharedPreferences("demo_profile", 0)

    fun enterDemo() {
        if (_state.value.loading) return
        val app = getApplication<Application>()
        val defaultName = app.getString(R.string.demo_name)
        val user =
            ApiUser(
                0L,
                demo.getString("name", defaultName) ?: defaultName,
                app.getString(R.string.demo_email),
                app.getString(R.string.demo_role),
            )
        _state.value = AuthUiState(loading = false, authenticated = true, user = user)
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
                _state.value =
                    _state.value.copy(
                        loading = false,
                        error =
                            when ((error as? retrofit2.HttpException)?.code()) {
                                401 -> R.string.invalid_login
                                409 -> R.string.email_taken
                                400 -> R.string.invalid_signup
                                else -> R.string.connection_failed
                            },
                    )
            }
        }
    }

    fun updateName(name: String) {
        if (name.trim().length !in 2..60) return
        val user = _state.value.user ?: return
        if (user.id == 0L) {
            demo.edit().putString("name", name.trim()).apply()
            _state.value =
                _state.value.copy(
                    user = user.copy(name = name.trim()),
                    message = R.string.saved_local,
                )
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, message = null)
            try {
                val updated =
                    api.updateProfile(
                            com.example.cardfolio_beta.data.remote.UpdateProfileRequest(name.trim())
                        )
                        .user
                _state.value =
                    _state.value.copy(
                        loading = false,
                        user = updated,
                        message = R.string.profile_updated,
                    )
            } catch (error: Exception) {
                _state.value = _state.value.copy(loading = false, error = R.string.update_failed)
            }
        }
    }

    fun logout() {
        if (_state.value.user?.id == 0L) {
            _state.value = AuthUiState(loading = false)
            return
        }
        _state.value = AuthUiState(initializing = true)
        viewModelScope.launch {
            try {
                authRepository.logout()
            } catch (_: Exception) {
                tokenStore.clear()
            }
            _state.value = AuthUiState(loading = false, authenticated = false)
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, message = null)
    }
}
