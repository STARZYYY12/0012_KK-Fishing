package com.kkfishing.app.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.Booking
import com.kkfishing.app.data.repository.BookingRepository
import com.kkfishing.app.ui.Rupiah
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Booking untuk KASIR (setujui/mulai/selesai/batal + terima pembayaran) dan
// ADMIN (baca saja). Semua data lewat repository; UI tidak menyentuh Retrofit.
class BookingKelolaViewModel(
    private val repository: BookingRepository = ServiceLocator.bookingRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Booking>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Booking>>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    // Id booking yang sedang diproses (tombol dinonaktifkan selama request).
    private val _memproses = MutableStateFlow<Int?>(null)
    val memproses: StateFlow<Int?> = _memproses.asStateFlow()

    var pencarian: String = ""
        private set
    var statusFilter: String? = null
        private set

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val data = repository.getBookings(
                    search = pencarian.trim().ifBlank { null },
                    status = statusFilter
                )
                _state.value = if (data.isEmpty()) UiState.Empty else UiState.Success(data)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun cari(teks: String) {
        pencarian = teks
        muat()
    }

    fun saringStatus(status: String?) {
        statusFilter = status
        muat()
    }

    fun setujui(id: Int) = jalankan(id, "Booking disetujui") {
        repository.updateStatus(id, "DISETUJUI")
    }

    // Mulai booking: untuk kolam SESI kasir menerima pembayaran di muka
    // (TUNAI/TRANSFER); metode null = "bayar nanti".
    fun mulai(id: Int, metodeBayar: String?) = jalankan(id, "Booking dimulai") {
        repository.updateStatus(id, "BERLANGSUNG", metodeBayar = metodeBayar)
    }

    // Selesai booking: kolam KILOAN wajib berat timbangan (server menghitung total).
    fun selesai(id: Int, beratKg: Double?, metodeBayar: String?) = jalankan(id, "Booking selesai") {
        repository.updateStatus(id, "SELESAI", metodeBayar = metodeBayar, beratKg = beratKg)
    }

    fun batalkan(id: Int) = jalankan(id, "Booking dibatalkan") {
        repository.cancel(id)
    }

    private fun jalankan(id: Int, sukses: String, blok: suspend () -> Booking) {
        if (_memproses.value != null) return
        _memproses.value = id
        viewModelScope.launch {
            try {
                val b = blok()
                val nominal = if (b.totalHarga > 0) " · ${Rupiah.format(b.totalHarga)}" else ""
                _pesan.value = "$sukses${nominal}"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            } finally {
                _memproses.value = null
            }
        }
    }

    fun bersihkanPesan() {
        _pesan.value = null
    }
}
