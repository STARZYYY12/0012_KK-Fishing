package com.kkfishing.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.AppContextHolder
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.local.Session
import com.kkfishing.app.data.model.User
import com.kkfishing.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Home: user aktif + logout. Tidak ada akses Retrofit/repository dari UI.
class HomeViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository(AppContextHolder.require())
) : ViewModel() {

    private val _user = MutableStateFlow(Session.currentUser)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _logoutSelesai = MutableStateFlow(false)
    val logoutSelesai: StateFlow<Boolean> = _logoutSelesai.asStateFlow()

    fun segarkan() {
        _user.value = Session.currentUser
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { authRepository.logout() }
            Session.currentUser = null
            _user.value = null
            _logoutSelesai.value = true
        }
    }
}
