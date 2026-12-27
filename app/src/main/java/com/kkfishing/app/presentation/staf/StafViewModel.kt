package com.kkfishing.app.presentation.staf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.StafAkun
import com.kkfishing.app.data.repository.StafRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Manajemen akun staf (ADMIN/KASIR) — CRUDS + nonaktifkan + cari (khusus ADMIN).
class StafViewModel(
    private val repository: StafRepository = ServiceLocator.stafRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<StafAkun>>>(UiState.Loading)
    val state: StateFlow<UiState<List<StafAkun>>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private var filterRole: String? = null
    private var filterCari: String? = null

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val data = repository.getStaf(role = filterRole, cari = filterCari)
                _state.value = if (data.isEmpty()) UiState.Empty else UiState.Success(data)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun cari(role: String?, cari: String?) {
        filterRole = role
        filterCari = cari?.takeIf { it.isNotBlank() }
        muat()
    }

    fun simpan(id: Int?, nama: String, email: String, role: String, password: String?) {
        if (nama.isBlank() || email.isBlank()) {
            _pesan.value = "Nama dan email wajib diisi"
            return
        }
        if (id == null && password.isNullOrBlank()) {
            _pesan.value = "Password wajib diisi untuk akun baru (minimal 8 karakter)"
            return
        }
        if (role != "ADMIN" && role != "KASIR") {
            _pesan.value = "Role harus ADMIN atau KASIR"
            return
        }
        viewModelScope.launch {
            try {
                if (id == null) {
                    repository.createStaf(nama, email, role, password ?: "")
                    _pesan.value = "Akun $role dibuat"
                } else {
                    repository.updateStaf(id, nama, email, role, password?.takeIf { it.isNotBlank() })
                    _pesan.value = "Akun diperbarui"
                }
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun ubahAktif(id: Int, aktif: Boolean) {
        viewModelScope.launch {
            try {
                if (aktif) repository.aktifkan(id) else repository.nonaktifkan(id)
                _pesan.value = if (aktif) "Akun diaktifkan" else "Akun dinonaktifkan"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun bersihkanPesan() {
        _pesan.value = null
    }
}
