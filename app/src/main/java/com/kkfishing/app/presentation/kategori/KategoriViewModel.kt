package com.kkfishing.app.presentation.kategori

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.Kategori
import com.kkfishing.app.data.repository.KategoriRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Kategori kantin (data master, ADMIN saja — kasir & customer 403 di server).
class KategoriViewModel(
    private val repository: KategoriRepository = ServiceLocator.kategoriRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Kategori>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Kategori>>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val data = repository.getKategori()
                _state.value = if (data.isEmpty()) UiState.Empty else UiState.Success(data)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    // id null = tambah baru; id terisi = ubah.
    fun simpan(id: Int?, nama: String) {
        val bersih = nama.trim()
        if (bersih.isEmpty()) {
            _pesan.value = "Nama kategori wajib diisi"
            return
        }
        viewModelScope.launch {
            try {
                if (id == null) repository.createKategori(bersih) else repository.updateKategori(id, bersih)
                _pesan.value = if (id == null) "Kategori ditambahkan" else "Kategori diperbarui"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteKategori(id)
                _pesan.value = "Kategori dihapus"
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
