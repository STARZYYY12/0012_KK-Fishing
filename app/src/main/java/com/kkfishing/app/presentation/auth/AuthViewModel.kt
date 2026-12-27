package com.kkfishing.app.presentation.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.local.Session
import com.kkfishing.app.data.model.User
import com.kkfishing.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// State layar auth: loading = Loading, user != null = Success,
// error != null = Error, semua kosong = Empty (form siap diisi).
data class AuthUiState(
    val loading: Boolean = false,
    val user: User? = null,
    val error: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        _state.value = AuthUiState(loading = true)
        viewModelScope.launch {
            try {
                val hasil = repository.login(email, password)
                _state.value = if (hasil.success && hasil.user != null) {
                    Session.currentUser = hasil.user
                    AuthUiState(user = hasil.user)
                } else {
                    AuthUiState(error = hasil.message)
                }
            } catch (e: Exception) {
                _state.value = AuthUiState(error = "Terjadi kesalahan: ${e.message ?: "unknown"}")
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        _state.value = AuthUiState(loading = true)
        viewModelScope.launch {
            try {
                val hasil = repository.register(name, email, password)
                _state.value = if (hasil.success && hasil.user != null) {
                    Session.currentUser = hasil.user
                    AuthUiState(user = hasil.user)
                } else {
                    AuthUiState(error = hasil.message)
                }
            } catch (e: Exception) {
                _state.value = AuthUiState(error = "Terjadi kesalahan: ${e.message ?: "unknown"}")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { repository.logout() }
        }
        Session.currentUser = null
        _state.value = AuthUiState()
    }

    fun resetError() {
        _state.value = _state.value.copy(error = null)
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer { AuthViewModel(ServiceLocator.authRepository(context)) }
        }
    }
}
