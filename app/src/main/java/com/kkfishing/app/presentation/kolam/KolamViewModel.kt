package com.kkfishing.app.presentation.kolam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.Kolam
import com.kkfishing.app.data.repository.KolamRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Kelola kolam + tarif per jam (ADMIN). Tanpa harga > 0, customer tidak bisa booking.
class KolamViewModel(
    private val repository: KolamRepository = ServiceLocator.kolamRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Kolam>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Kolam>>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val data = repository.getKolam()
                _state.value = if (data.isEmpty()) UiState.Empty else UiState.Success(data)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun simpan(
        id: Int?,
        nama: String,
        kode: String?,
        jenisIkan: String?,
        kapasitas: Int,
        harga: Double,
        durasiJam: Int,
        sistem: String,
        status: String?
    ) {
        if (nama.isBlank()) {
            _pesan.value = "Nama kolam wajib diisi"
            return
        }
        if (kapasitas < 0) {
            _pesan.value = "Jumlah lapak tidak boleh negatif"
            return
        }
        if (harga <= 0) {
            _pesan.value = "Tarif per jam wajib lebih dari 0 supaya customer bisa booking"
            return
        }
        if (durasiJam !in 1..24) {
            _pesan.value = "Durasi per sesi harus 1-24 jam"
            return
        }
        if (sistem != "SESI" && sistem != "KILOAN") {
            _pesan.value = "Sistem kolam harus SESI atau KILOAN"
            return
        }
        viewModelScope.launch {
            try {
                if (id == null) {
                    repository.createKolam(nama, kode, jenisIkan, kapasitas, harga, durasiJam, sistem, status)
                    _pesan.value = "Kolam ditambahkan ($sistem, Rp $harga, $durasiJam jam/sesi)"
                } else {
                    repository.updateKolam(id, nama, kode, jenisIkan, kapasitas, harga, durasiJam, sistem, status)
                    _pesan.value = "Detail kolam diperbarui"
                }
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteKolam(id)
                _pesan.value = "Kolam dihapus"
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
