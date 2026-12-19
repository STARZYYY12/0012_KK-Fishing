package com.kkfishing.app.presentation.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kkfishing.app.data.local.TokenStore
import com.kkfishing.app.data.model.User
import com.kkfishing.app.data.remote.AuthApi
import com.kkfishing.app.data.remote.ApiClient
import com.kkfishing.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    fun login(email: String, password: String, onSuccess: (User) -> Unit) {
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val result = repository.login(email, password)
                _loading.value = false
                if (result.success && result.user != null) {
                    _user.value = result.user
                    onSuccess(result.user)
                } else {
                    _error.value = result.message
                }
            } catch (e: Exception) {
                _loading.value = false
                _error.value = "Terjadi kesalahan: ${e.message ?: "unknown"}"
            }
        }
    }

    fun register(name: String, email: String, password: String, onSuccess: (User) -> Unit) {
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val result = repository.register(name, email, password)
                _loading.value = false
                if (result.success && result.user != null) {
                    _user.value = result.user
                    onSuccess(result.user)
                } else {
                    _error.value = result.message
                }
            } catch (e: Exception) {
                _loading.value = false
                _error.value = "Terjadi kesalahan: ${e.message ?: "unknown"}"
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try { repository.logout() } catch (_: Exception) { }
        }
        _user.value = null
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val tokenStore = TokenStore(context.applicationContext)
                val authApi = ApiClient.retrofit.create(AuthApi::class.java)
                val repository = AuthRepository(authApi, tokenStore)
                AuthViewModel(repository)
            }
        }
    }
}
