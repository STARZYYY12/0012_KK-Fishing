package com.kkfishing.app.presentation.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.User
import com.kkfishing.app.data.repository.ProfileRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Profil untuk semua role: lihat, ubah nama, logout.
class ProfilViewModel(
    private val repository: ProfileRepository = ServiceLocator.profileRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<User>>(UiState.Loading)
    val state: StateFlow<UiState<User>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private val _logoutSelesai = MutableStateFlow(false)
    val logoutSelesai: StateFlow<Boolean> = _logoutSelesai.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                _state.value = UiState.Success(repository.getProfil())
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun ubahNama(nama: String) {
        val bersih = nama.trim()
        if (bersih.length < 3) {
            _pesan.value = "Nama minimal 3 karakter"
            return
        }
        viewModelScope.launch {
            try {
                _state.value = UiState.Success(repository.ubahNama(bersih))
                _pesan.value = "Profil berhasil diperbarui"
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            runCatching {
                ServiceLocator.authRepository(com.kkfishing.app.core.AppContextHolder.require()).logout()
            }
            _logoutSelesai.value = true
        }
    }

    fun bersihkanPesan() {
        _pesan.value = null
    }
}
