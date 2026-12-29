package com.kkfishing.app.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.local.Session
import com.kkfishing.app.data.model.Booking
import com.kkfishing.app.data.model.Kolam
import com.kkfishing.app.data.model.Ketersediaan
import com.kkfishing.app.data.repository.BookingRepository
import com.kkfishing.app.data.repository.KetersediaanRepository
import com.kkfishing.app.data.repository.KolamRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BookingUi(
    val bookings: List<Booking>,
    val kolam: List<Kolam>,
    val admin: Boolean
)

class BookingViewModel(
    private val bookingRepository: BookingRepository = ServiceLocator.bookingRepository,
    private val kolamRepository: KolamRepository = ServiceLocator.kolamRepository,
    private val ketersediaanRepository: KetersediaanRepository = ServiceLocator.ketersediaanRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<BookingUi>>(UiState.Loading)
    val state: StateFlow<UiState<BookingUi>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    // Daftar kolam dipisah dari daftar booking: customer baru (belum punya booking)
    // tetap harus bisa melihat & memilih kolam di form Booking Baru.
    private val _kolam = MutableStateFlow<List<Kolam>>(emptyList())
    val kolam: StateFlow<List<Kolam>> = _kolam.asStateFlow()

    // Ketersediaan kolam pada tanggal tertentu (jam sesi / jam buka-tutup + sisa kuota).
    private val _ketersediaan = MutableStateFlow<Ketersediaan?>(null)
    val ketersediaan: StateFlow<Ketersediaan?> = _ketersediaan.asStateFlow()

    // Kata kunci pencarian daftar booking (kode / nama kolam / nama customer untuk admin).
    private val _kataKunci = MutableStateFlow("")
    val kataKunci: StateFlow<String> = _kataKunci.asStateFlow()

    private val polajam = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val daftarKolam = runCatching { kolamRepository.getKolam() }.getOrDefault(emptyList())
                _kolam.value = daftarKolam
                val bookings = bookingRepository.getBookings(
                    search = _kataKunci.value.trim().ifBlank { null }
                )
                val admin = Session.currentUser?.role == "ADMIN"
                _state.value = if (bookings.isEmpty()) {
                    UiState.Empty
                } else {
                    UiState.Success(BookingUi(bookings, daftarKolam, admin))
                }
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    // Pencarian daftar booking (kode booking / nama kolam / nama customer untuk admin).
    fun cari(kata: String) {
        _kataKunci.value = kata
        muat()
    }

    // Muat ketersediaan kolam untuk tanggal terpilih (dipakai form booking).
    fun muatKetersediaan(kolamId: Int, tanggal: String) {
        _ketersediaan.value = null
        if (kolamId <= 0 || tanggal.isBlank()) return
        viewModelScope.launch {
            runCatching { ketersediaanRepository.getKetersediaan(kolamId, tanggal) }
                .onSuccess { data -> _ketersediaan.value = data }
        }
    }

    // Validasi format jam dilakukan di sini juga (server menolak selain HH:MM).
    // sesiId != null -> jam diambil dari sesi (admin yang menentukan).
    // sesiId == null -> jam manual (kolam lama / kolam kiloan cukup jam mulai).
    fun buatBooking(kolamId: Int, tanggal: String, sesiId: Int?, jamMulai: String, jamSelesai: String) {
        if (kolamId <= 0) {
            _pesan.value = "Pilih kolam terlebih dahulu"
            return
        }
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tanggal)) {
            _pesan.value = "Tanggal harus format YYYY-MM-DD"
            return
        }
        if (sesiId == null) {
            if (jamMulai.isBlank()) {
                _pesan.value = "Isi jam mulai (atau pilih sesi bila kolam punya jadwal)"
                return
            }
            if (!polajam.matches(jamMulai)) {
                _pesan.value = "Jam harus format HH:MM, contoh 10:00"
                return
            }
            if (jamSelesai.isNotBlank()) {
                if (!polajam.matches(jamSelesai)) {
                    _pesan.value = "Jam harus format HH:MM, contoh 10:00"
                    return
                }
                if (jamSelesai <= jamMulai) {
                    _pesan.value = "Jam selesai harus lebih besar dari jam mulai"
                    return
                }
            }
        }
        viewModelScope.launch {
            try {
                val hasil = bookingRepository.createBooking(
                    kolamId = kolamId,
                    tanggal = tanggal,
                    sesiId = sesiId,
                    jamMulai = jamMulai.ifBlank { null },
                    jamSelesai = jamSelesai.ifBlank { null }
                )
                val infoTotal = if (hasil.totalHarga > 0) {
                    "total ${com.kkfishing.app.ui.Rupiah.format(hasil.totalHarga)}"
                } else {
                    "tanpa biaya sewa, bayar per kg di kasir"
                }
                _pesan.value = "Booking dibuat ($infoTotal). Tunggu persetujuan admin."
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    // Hanya ADMIN (backend 403 untuk role lain).
    fun ubahStatus(id: Int, status: String) {
        viewModelScope.launch {
            try {
                bookingRepository.updateStatus(id, status)
                _pesan.value = "Booking diubah ke $status"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun batalkan(id: Int) {
        viewModelScope.launch {
            try {
                bookingRepository.cancel(id)
                _pesan.value = "Booking dibatalkan"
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
