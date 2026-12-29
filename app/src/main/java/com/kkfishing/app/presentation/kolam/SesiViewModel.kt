package com.kkfishing.app.presentation.kolam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.Kolam
import com.kkfishing.app.data.model.SesiKolam
import com.kkfishing.app.data.repository.KolamRepository
import com.kkfishing.app.data.repository.SesiRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SesiUi(
    val kolam: Kolam? = null,
    val sesi: List<SesiKolam> = emptyList()
)

// Jadwal sesi mancing satu kolam (ADMIN yang menentukan jamnya).
class SesiViewModel(
    private val sesiRepository: SesiRepository = ServiceLocator.sesiRepository,
    private val kolamRepository: KolamRepository = ServiceLocator.kolamRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<SesiUi>>(UiState.Loading)
    val state: StateFlow<UiState<SesiUi>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private var kolamId: Int = 0

    fun mulai(idKolam: Int) {
        if (kolamId == idKolam && _state.value is UiState.Success) return
        kolamId = idKolam
        muat()
    }

    fun muat() {
        if (kolamId <= 0) return
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val kolam = kolamRepository.getKolam().firstOrNull { it.id == kolamId }
                val sesi = sesiRepository.getSesi(kolamId)
                _state.value = UiState.Success(SesiUi(kolam, sesi))
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun simpan(id: Int?, nama: String, jamMulai: String, jamSelesai: String, isAktif: Boolean, kuota: Int? = null) {
        val mulai = jamMulai.trim()
        val selesai = jamSelesai.trim()
        if (nama.isBlank()) {
            _pesan.value = "Nama sesi wajib diisi"
            return
        }
        val pola = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
        if (!pola.matches(mulai) || !pola.matches(selesai)) {
            _pesan.value = "Jam harus format HH:MM, contoh 14:00"
            return
        }
        if (selesai <= mulai) {
            _pesan.value = "Jam selesai harus lebih besar dari jam mulai"
            return
        }
        if (kuota != null && kuota < 1) {
            _pesan.value = "Kuota harus lebih dari 0"
            return
        }
        viewModelScope.launch {
            try {
                if (id == null) {
                    sesiRepository.createSesi(kolamId, nama.trim(), mulai, selesai, isAktif, kuota)
                    _pesan.value = "Sesi dibuat ($mulai-$selesai)"
                } else {
                    sesiRepository.updateSesi(kolamId, id, nama.trim(), mulai, selesai, isAktif, kuota)
                    _pesan.value = "Sesi diperbarui"
                }
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun ubahAktif(sesi: SesiKolam, aktif: Boolean) {
        viewModelScope.launch {
            try {
                sesiRepository.updateSesi(
                    kolamId, sesi.id, sesi.nama, sesi.jamMulai.take(5), sesi.jamSelesai.take(5), aktif, sesi.kuota
                )
                _pesan.value = if (aktif) "Sesi diaktifkan" else "Sesi dinonaktifkan"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            try {
                sesiRepository.deleteSesi(kolamId, id)
                _pesan.value = "Sesi dihapus"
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
