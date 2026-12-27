package com.kkfishing.app.presentation.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.repository.AuthRepository
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Splash: pulihkan sesi dari DataStore (token + profil) lalu tentukan tujuan layar.
class SplashViewModel(private val repository: AuthRepository) : ViewModel() {

    enum class Tujuan { HOME, LOGIN }

    private val _tujuan = MutableStateFlow<Tujuan?>(null)
    val tujuan: StateFlow<Tujuan?> = _tujuan.asStateFlow()

    init {
        viewModelScope.launch {
            delay(1200)
            val user = try {
                repository.pulihkanSesi()
            } catch (_: Exception) {
                null
            }
            _tujuan.value = if (user != null) Tujuan.HOME else Tujuan.LOGIN
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer { SplashViewModel(ServiceLocator.authRepository(context)) }
        }
    }
}
